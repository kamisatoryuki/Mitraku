package com.example.data.repository

import com.example.data.model.FavoriteDto
import com.example.data.model.FavoriteInsertDto
import com.example.data.model.NlSearchQueryPlan
import com.example.data.model.OfferSearchCriteria
import com.example.data.model.OfferWithProvider
import com.example.data.model.PartnerOfferDto
import com.example.data.model.PartnerOfferInsertDto
import com.example.data.model.PartnerOfferUpdateDto
import com.example.data.model.PostgrestSearchSanitizer
import com.example.data.model.PricingType
import com.example.data.supabase.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class OfferRepository(
  private val client: SupabaseClient = SupabaseProvider.client,
  private val profileRepository: ProfileRepository = ProfileRepository(client),
) {
  suspend fun getActiveOffersWithProviders(currentUserId: String?): Result<List<OfferWithProvider>> =
    runCatching {
      val offers =
        client
          .from("partner_offers")
          .select {
            filter {
              PartnerOfferDto::isActive eq true
            }
            order(column = "created_at", order = Order.DESCENDING)
          }
          .decodeList<PartnerOfferDto>()

      enrichOffers(offers, currentUserId)
    }

  suspend fun searchOffersByCategoryOrIndustry(
    criteria: OfferSearchCriteria,
    currentUserId: String?,
  ): Result<List<OfferWithProvider>> = runCatching {
    val industryTerms = criteria.effectiveIndustryTerms()
    val safeKeyword = PostgrestSearchSanitizer.sanitizeTerm(criteria.keywordQuery)
    val safeLocation = PostgrestSearchSanitizer.sanitizeTerm(criteria.cityOrProvince)

    val offers =
      client
        .from("partner_offers")
        .select {
          filter {
            and {
              eq("is_active", true)
              criteria.category?.let { eq("category", it.dbValue) }
              criteria.serviceMode?.let { eq("service_mode", it.dbValue) }
              criteria.pricingType?.let { eq("pricing_type", it.dbValue) }
              if (safeLocation.isNotEmpty()) {
                or {
                  ilike("city", "%$safeLocation%")
                  ilike("province", "%$safeLocation%")
                  ilike("service_area", "%$safeLocation%")
                }
              }
              if (industryTerms.isNotEmpty()) {
                or {
                  industryTerms.forEach { term ->
                    ilike("title", "%$term%")
                    ilike("description", "%$term%")
                    ilike("service_area", "%$term%")
                  }
                }
              }
              if (safeKeyword.isNotEmpty()) {
                or {
                  ilike("title", "%$safeKeyword%")
                  ilike("description", "%$safeKeyword%")
                  ilike("service_area", "%$safeKeyword%")
                }
              }
            }
          }
          order(column = "created_at", order = Order.DESCENDING)
        }
        .decodeList<PartnerOfferDto>()

    val enriched = enrichOffers(offers, currentUserId)
    if (criteria.onlyFavorites) enriched.filter { it.isFavorite } else enriched
  }

  suspend fun queryOffersWithNlPlan(
    plan: NlSearchQueryPlan,
    currentUserId: String?,
  ): Result<List<OfferWithProvider>> = runCatching {
    val offers =
      client
        .from("partner_offers")
        .select {
          filter {
            eq("is_active", true)
            plan.category?.let { eq("category", it.dbValue) }
            plan.serviceMode?.let { eq("service_mode", it.dbValue) }
            plan.pricingType?.let { eq("pricing_type", it.dbValue) }
            val loc = plan.cityOrProvince.trim()
            if (loc.isNotEmpty()) {
              or {
                ilike("city", "%$loc%")
                ilike("province", "%$loc%")
                ilike("service_area", "%$loc%")
              }
            }
            val kw = plan.keywords.trim()
            if (kw.isNotEmpty()) {
              or {
                ilike("title", "%$kw%")
                ilike("description", "%$kw%")
              }
            }
            val maxPrice = plan.maxPrice
            if (maxPrice != null && maxPrice > 0.0) {
              if (plan.pricingType == PricingType.FIXED) {
                lte("price", maxPrice)
              } else {
                or {
                  lte("price", maxPrice)
                  eq("pricing_type", PricingType.FREE.dbValue)
                }
              }
            }
          }
          order(column = "created_at", order = Order.DESCENDING)
        }
        .decodeList<PartnerOfferDto>()

    val enriched = enrichOffers(offers, currentUserId)
    if (plan.onlyFavorites) enriched.filter { it.isFavorite } else enriched
  }

  private suspend fun enrichOffers(
    offers: List<PartnerOfferDto>,
    currentUserId: String?,
  ): List<OfferWithProvider> {
    val ownerIds = offers.map { it.ownerId }.distinct()
    val profiles = profileRepository.getProfilesByIds(ownerIds).getOrDefault(emptyMap())
    val favoriteIds =
      if (currentUserId != null) {
        getFavoriteOfferIds(currentUserId).getOrDefault(emptySet())
      } else {
        emptySet()
      }

    return offers.map { offer ->
      OfferWithProvider(
        offer = offer,
        provider = profiles[offer.ownerId],
        isFavorite = offer.id in favoriteIds,
      )
    }
  }

  suspend fun getMyOffers(ownerId: String): Result<List<PartnerOfferDto>> = runCatching {
    client
      .from("partner_offers")
      .select {
        filter {
          PartnerOfferDto::ownerId eq ownerId
        }
        order(column = "created_at", order = Order.DESCENDING)
      }
      .decodeList<PartnerOfferDto>()
  }

  suspend fun getOffersByIds(ids: List<String>): Result<Map<String, PartnerOfferDto>> = runCatching {
    val uniqueIds = ids.filter { it.isNotBlank() }.distinct()
    if (uniqueIds.isEmpty()) return@runCatching emptyMap()
    client
      .from("partner_offers")
      .select {
        filter {
          isIn("id", uniqueIds)
        }
      }
      .decodeList<PartnerOfferDto>()
      .associateBy { it.id }
  }

  suspend fun getOfferDetail(offerId: String, currentUserId: String?): Result<OfferWithProvider?> =
    runCatching {
      val offer =
        client
          .from("partner_offers")
          .select {
            filter {
              PartnerOfferDto::id eq offerId
            }
          }
          .decodeList<PartnerOfferDto>()
          .firstOrNull()
          ?: return@runCatching null

      val provider = profileRepository.getProfile(offer.ownerId).getOrNull()
      val favoriteIds =
        if (currentUserId != null) {
          getFavoriteOfferIds(currentUserId).getOrDefault(emptySet())
        } else {
          emptySet()
        }

      OfferWithProvider(
        offer = offer,
        provider = provider,
        isFavorite = offer.id in favoriteIds,
      )
    }

  suspend fun createOffer(payload: PartnerOfferInsertDto): Result<PartnerOfferDto> = runCatching {
    client
      .from("partner_offers")
      .insert(payload) {
        select()
      }
      .decodeSingle<PartnerOfferDto>()
  }

  suspend fun updateOffer(offerId: String, payload: PartnerOfferUpdateDto): Result<PartnerOfferDto> =
    runCatching {
      client
        .from("partner_offers")
        .update(payload) {
          filter {
            PartnerOfferDto::id eq offerId
          }
          select()
        }
        .decodeSingle<PartnerOfferDto>()
    }

  suspend fun setOfferActive(offerId: String, isActive: Boolean): Result<PartnerOfferDto> =
    runCatching {
      client
        .from("partner_offers")
        .update(
          buildJsonObject {
            put("is_active", isActive)
          },
        ) {
          filter {
            PartnerOfferDto::id eq offerId
          }
          select()
        }
        .decodeSingle<PartnerOfferDto>()
    }

  suspend fun getFavoriteOfferIds(userId: String): Result<Set<String>> = runCatching {
    client
      .from("favorites")
      .select {
        filter {
          FavoriteDto::userId eq userId
        }
      }
      .decodeList<FavoriteDto>()
      .map { it.offerId }
      .toSet()
  }

  suspend fun toggleFavorite(userId: String, offerId: String, currentlyFavorite: Boolean): Result<Boolean> =
    runCatching {
      if (currentlyFavorite) {
        client.from("favorites").delete {
          filter {
            FavoriteDto::userId eq userId
            FavoriteDto::offerId eq offerId
          }
        }
        false
      } else {
        client.from("favorites").insert(
          FavoriteInsertDto(
            userId = userId,
            offerId = offerId,
          ),
        )
        true
      }
    }
}
