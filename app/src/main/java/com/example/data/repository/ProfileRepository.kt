package com.example.data.repository

import com.example.data.model.ProfileDto
import com.example.data.model.ProfileUpdateDto
import com.example.data.supabase.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class ProfileRepository(
  private val client: SupabaseClient = SupabaseProvider.client,
) {
  suspend fun getProfile(userId: String): Result<ProfileDto?> = runCatching {
    client
      .from("profiles")
      .select {
        filter {
          ProfileDto::id eq userId
        }
      }
      .decodeList<ProfileDto>()
      .firstOrNull()
  }

  suspend fun getAllProfiles(limit: Int = 60): Result<List<ProfileDto>> = runCatching {
    client
      .from("profiles")
      .select {
        order(column = "full_name", order = Order.ASCENDING)
        limit(limit.toLong())
      }
      .decodeList<ProfileDto>()
  }

  suspend fun getProfilesByIds(userIds: List<String>): Result<Map<String, ProfileDto>> = runCatching {
    val uniqueIds = userIds.filter { it.isNotBlank() }.distinct()
    if (uniqueIds.isEmpty()) return@runCatching emptyMap()
    client
      .from("profiles")
      .select {
        filter {
          isIn("id", uniqueIds)
        }
      }
      .decodeList<ProfileDto>()
      .associateBy { it.id }
  }

  suspend fun updateProfile(userId: String, update: ProfileUpdateDto): Result<ProfileDto> = runCatching {
    client
      .from("profiles")
      .update(update) {
        filter {
          ProfileDto::id eq userId
        }
        select()
      }
      .decodeSingle<ProfileDto>()
  }
}
