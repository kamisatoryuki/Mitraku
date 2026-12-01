package com.example.data.repository

import com.example.data.model.BusinessDto
import com.example.data.model.BusinessInsertDto
import com.example.data.model.BusinessUpdateDto
import com.example.data.supabase.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class BusinessRepository(
  private val client: SupabaseClient = SupabaseProvider.client,
) {
  suspend fun getMyBusinesses(ownerId: String, activeOnly: Boolean = false): Result<List<BusinessDto>> =
    runCatching {
      client
        .from("businesses")
        .select {
          filter {
            BusinessDto::ownerId eq ownerId
            if (activeOnly) {
              BusinessDto::isActive eq true
            }
          }
          order(column = "created_at", order = Order.DESCENDING)
        }
        .decodeList<BusinessDto>()
    }

  suspend fun getBusinessById(businessId: String): Result<BusinessDto?> = runCatching {
    client
      .from("businesses")
      .select {
        filter {
          BusinessDto::id eq businessId
        }
      }
      .decodeList<BusinessDto>()
      .firstOrNull()
  }

  suspend fun getBusinessesByIds(ids: List<String>): Result<Map<String, BusinessDto>> = runCatching {
    val uniqueIds = ids.filter { it.isNotBlank() }.distinct()
    if (uniqueIds.isEmpty()) return@runCatching emptyMap()
    client
      .from("businesses")
      .select {
        filter {
          isIn("id", uniqueIds)
        }
      }
      .decodeList<BusinessDto>()
      .associateBy { it.id }
  }

  suspend fun createBusiness(payload: BusinessInsertDto): Result<BusinessDto> = runCatching {
    client
      .from("businesses")
      .insert(payload) {
        select()
      }
      .decodeSingle<BusinessDto>()
  }

  suspend fun updateBusiness(businessId: String, payload: BusinessUpdateDto): Result<BusinessDto> =
    runCatching {
      client
        .from("businesses")
        .update(payload) {
          filter {
            BusinessDto::id eq businessId
          }
          select()
        }
        .decodeSingle<BusinessDto>()
    }
}
