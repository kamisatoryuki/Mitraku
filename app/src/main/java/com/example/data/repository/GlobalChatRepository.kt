package com.example.data.repository

import com.example.data.model.GlobalChatMessageDto
import com.example.data.model.GlobalChatMessageInsertDto
import com.example.data.model.GlobalChatMessageWithSender
import com.example.data.supabase.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.broadcastFlow
import io.github.jan.supabase.realtime.channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject

class GlobalChatRepository(
  private val client: SupabaseClient = SupabaseProvider.client,
  private val profileRepository: ProfileRepository = ProfileRepository(client),
) {
  companion object {
    const val TABLE_NAME = "global_chat_messages"
    private const val BROADCAST_CHANNEL = "sevent-global-chat"
    private const val BROADCAST_EVENT = "new_global_chat_message"
  }

  private val broadcastJson = Json { ignoreUnknownKeys = true }

  @Volatile
  private var activeBroadcastChannel: RealtimeChannel? = null

  suspend fun getRecentMessages(limit: Int = 80): Result<List<GlobalChatMessageWithSender>> =
    runCatching {
      val messages =
        client
          .from(TABLE_NAME)
          .select {
            order(column = "created_at", order = Order.DESCENDING)
            limit(limit.toLong())
          }
          .decodeList<GlobalChatMessageDto>()
          .reversed()

      enrichMessages(messages)
    }

  suspend fun sendMessage(payload: GlobalChatMessageInsertDto): Result<GlobalChatMessageWithSender> =
    runCatching {
      val inserted =
        client
          .from(TABLE_NAME)
          .insert(payload) {
            select()
          }
          .decodeSingle<GlobalChatMessageDto>()

      // Broadcast the inserted message so other active clients update in real time
      // without requiring postgres_changes replication to be enabled on the table.
      runCatching {
        val payloadJson = broadcastJson.encodeToJsonElement(inserted).jsonObject
        activeBroadcastChannel?.broadcast(
          event = BROADCAST_EVENT,
          message = payloadJson,
        )
      }

      val sender = profileRepository.getProfile(inserted.senderId).getOrNull()
      GlobalChatMessageWithSender(message = inserted, sender = sender)
    }

  suspend fun enrichMessage(message: GlobalChatMessageDto): GlobalChatMessageWithSender {
    val sender = profileRepository.getProfile(message.senderId).getOrNull()
    return GlobalChatMessageWithSender(message = message, sender = sender)
  }

  fun observeGlobalChatMessages(): Flow<GlobalChatMessageDto> = channelFlow {
    val channel = client.channel(BROADCAST_CHANNEL)
    activeBroadcastChannel = channel

    channel
      .broadcastFlow<GlobalChatMessageDto>(event = BROADCAST_EVENT)
      .onEach { message ->
        trySend(message)
      }
      .launchIn(this)

    launch {
      runCatching { channel.subscribe() }
    }

    awaitClose {
      if (activeBroadcastChannel === channel) {
        activeBroadcastChannel = null
      }
      launch {
        runCatching { channel.unsubscribe() }
      }
    }
  }

  private suspend fun enrichMessages(
    messages: List<GlobalChatMessageDto>,
  ): List<GlobalChatMessageWithSender> {
    if (messages.isEmpty()) return emptyList()
    val senderIds = messages.map { it.senderId }.distinct()
    val profiles = profileRepository.getProfilesByIds(senderIds).getOrDefault(emptyMap())
    return messages.map { msg ->
      GlobalChatMessageWithSender(
        message = msg,
        sender = profiles[msg.senderId],
      )
    }
  }
}
