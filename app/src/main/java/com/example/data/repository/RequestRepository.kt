package com.example.data.repository

import com.example.data.model.PartnershipMessageDto
import com.example.data.model.PartnershipMessageInsertDto
import com.example.data.model.PartnershipRequestDto
import com.example.data.model.PartnershipRequestInsertDto
import com.example.data.model.PartnershipRequestStatusFilter
import com.example.data.model.PartnershipRequestStatusUpdateDto
import com.example.data.model.RequestStatus
import com.example.data.model.RequestWithDetails
import com.example.data.supabase.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class RequestRepository(
  private val client: SupabaseClient = SupabaseProvider.client,
  private val offerRepository: OfferRepository = OfferRepository(client),
  private val businessRepository: BusinessRepository = BusinessRepository(client),
  private val profileRepository: ProfileRepository = ProfileRepository(client),
) {
  suspend fun getSentRequests(requesterId: String): Result<List<RequestWithDetails>> = runCatching {
    val requests =
      client
        .from("partnership_requests")
        .select {
          filter {
            PartnershipRequestDto::requesterId eq requesterId
          }
          order(column = "created_at", order = Order.DESCENDING)
        }
        .decodeList<PartnershipRequestDto>()

    enrichRequests(requests)
  }

  suspend fun getReceivedRequests(ownerId: String): Result<List<RequestWithDetails>> = runCatching {
    // Follow DATABASE.md: query owner's offer IDs first, then filter requests by those offer IDs
    val myOffers = offerRepository.getMyOffers(ownerId).getOrThrow()
    val myOfferIds = myOffers.map { it.id }.distinct()
    if (myOfferIds.isEmpty()) return@runCatching emptyList()

    val requests =
      client
        .from("partnership_requests")
        .select {
          filter {
            isIn("offer_id", myOfferIds)
          }
          order(column = "created_at", order = Order.DESCENDING)
        }
        .decodeList<PartnershipRequestDto>()

    enrichRequests(requests)
  }

  suspend fun getRequestsByStatus(
    userId: String,
    isIncoming: Boolean,
    statusFilter: PartnershipRequestStatusFilter,
  ): Result<List<RequestWithDetails>> = runCatching {
    if (statusFilter == PartnershipRequestStatusFilter.ALL) {
      return@runCatching if (isIncoming) {
        getReceivedRequests(userId).getOrThrow()
      } else {
        getSentRequests(userId).getOrThrow()
      }
    }

    val myOfferIds =
      if (isIncoming) {
        val offers = offerRepository.getMyOffers(userId).getOrThrow()
        val ids = offers.map { it.id }.distinct()
        if (ids.isEmpty()) return@runCatching emptyList()
        ids
      } else {
        emptyList()
      }

    val requests =
      client
        .from("partnership_requests")
        .select {
          filter {
            and {
              if (isIncoming) {
                isIn("offer_id", myOfferIds)
              } else {
                PartnershipRequestDto::requesterId eq userId
              }
              when (statusFilter) {
                PartnershipRequestStatusFilter.PENDING -> eq("status", RequestStatus.PENDING.dbValue)
                PartnershipRequestStatusFilter.APPROVED -> {
                  or {
                    eq("status", RequestStatus.ACCEPTED.dbValue)
                    eq("status", "approved")
                  }
                }
                PartnershipRequestStatusFilter.REJECTED -> eq("status", RequestStatus.REJECTED.dbValue)
                PartnershipRequestStatusFilter.ALL -> Unit
              }
            }
          }
          order(column = "created_at", order = Order.DESCENDING)
        }
        .decodeList<PartnershipRequestDto>()

    enrichRequests(requests)
  }

  suspend fun getRequestDetail(requestId: String): Result<RequestWithDetails?> = runCatching {
    val request =
      client
        .from("partnership_requests")
        .select {
          filter {
            PartnershipRequestDto::id eq requestId
          }
        }
        .decodeList<PartnershipRequestDto>()
        .firstOrNull()
        ?: return@runCatching null

    enrichRequests(listOf(request)).firstOrNull()
  }

  suspend fun createRequest(
    businessId: String,
    offerId: String,
    requesterId: String,
    message: String,
  ): Result<PartnershipRequestDto> = runCatching {
    client
      .from("partnership_requests")
      .insert(
        PartnershipRequestInsertDto(
          businessId = businessId,
          offerId = offerId,
          requesterId = requesterId,
          message = message.trim(),
        ),
      ) {
        select()
      }
      .decodeSingle<PartnershipRequestDto>()
  }

  suspend fun updateRequestStatus(requestId: String, status: RequestStatus): Result<PartnershipRequestDto> =
    runCatching {
      client
        .from("partnership_requests")
        .update(PartnershipRequestStatusUpdateDto(status = status.dbValue)) {
          filter {
            PartnershipRequestDto::id eq requestId
          }
          select()
        }
        .decodeSingle<PartnershipRequestDto>()
    }

  suspend fun getMessages(requestId: String): Result<List<PartnershipMessageDto>> = runCatching {
    client
      .from("partnership_messages")
      .select {
        filter {
          PartnershipMessageDto::requestId eq requestId
        }
        order(column = "created_at", order = Order.ASCENDING)
      }
      .decodeList<PartnershipMessageDto>()
  }

  suspend fun sendMessage(
    requestId: String,
    senderId: String,
    content: String,
  ): Result<PartnershipMessageDto> = runCatching {
    client
      .from("partnership_messages")
      .insert(
        PartnershipMessageInsertDto(
          requestId = requestId,
          senderId = senderId,
          content = content.trim(),
        ),
      ) {
        select()
      }
      .decodeSingle<PartnershipMessageDto>()
  }

  fun observeRequestMessages(requestId: String): Flow<PartnershipMessageDto> = channelFlow {
    val channel = client.channel("messages-$requestId-${System.currentTimeMillis()}")
    val changes = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
      table = "partnership_messages"
      filter("request_id", FilterOperator.EQ, requestId)
    }
    changes
      .onEach { action ->
        runCatching { action.decodeRecord<PartnershipMessageDto>() }
          .onSuccess { trySend(it) }
      }
      .launchIn(this)

    launch {
      runCatching { channel.subscribe() }
    }

    awaitClose {
      launch {
        runCatching { channel.unsubscribe() }
      }
    }
  }

  fun observePartnershipRequestsChanges(channelKey: String): Flow<Unit> = channelFlow {
    val channel = client.channel("requests-$channelKey-${System.currentTimeMillis()}")
    val changes = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
      table = "partnership_requests"
    }
    changes
      .onEach { trySend(Unit) }
      .launchIn(this)

    launch {
      runCatching { channel.subscribe() }
    }

    awaitClose {
      launch {
        runCatching { channel.unsubscribe() }
      }
    }
  }

  private suspend fun enrichRequests(requests: List<PartnershipRequestDto>): List<RequestWithDetails> {
    if (requests.isEmpty()) return emptyList()
    val offerIds = requests.map { it.offerId }.distinct()
    val businessIds = requests.map { it.businessId }.distinct()
    val offers = offerRepository.getOffersByIds(offerIds).getOrDefault(emptyMap())
    val businesses = businessRepository.getBusinessesByIds(businessIds).getOrDefault(emptyMap())

    val profileIds =
      (requests.map { it.requesterId } + offers.values.map { it.ownerId }).distinct()
    val profiles = profileRepository.getProfilesByIds(profileIds).getOrDefault(emptyMap())

    return requests.map { req ->
      val offer = offers[req.offerId]
      val business = businesses[req.businessId]
      val requesterProfile = profiles[req.requesterId]
      val providerProfile = offer?.ownerId?.let { profiles[it] }
      RequestWithDetails(
        request = req,
        offer = offer,
        business = business,
        requesterProfile = requesterProfile,
        providerProfile = providerProfile,
      )
    }
  }
}
