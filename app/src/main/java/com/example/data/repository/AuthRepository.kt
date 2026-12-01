package com.example.data.repository

import com.example.data.model.AccountType
import com.example.data.model.ProfileDto
import com.example.data.supabase.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

sealed interface SignUpResult {
  data object SignedIn : SignUpResult
  data class NeedsEmailConfirmation(val email: String) : SignUpResult
}

class AuthRepository(
  private val client: SupabaseClient = SupabaseProvider.client,
) {
  val isConfigured: Boolean
    get() = SupabaseProvider.isConfigured

  val sessionStatus: Flow<SessionStatus>
    get() = client.auth.sessionStatus

  suspend fun awaitInitialization() {
    if (!isConfigured) return
    runCatching { client.auth.awaitInitialization() }
  }

  fun currentUserId(): String? {
    if (!isConfigured) return null
    return client.auth.currentUserOrNull()?.id
  }

  fun currentUserEmail(): String? {
    if (!isConfigured) return null
    return client.auth.currentUserOrNull()?.email
  }

  suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
    require(isConfigured) { "SUPABASE_ANON_KEY belum dikonfigurasi." }
    client.auth.signInWith(Email) {
      this.email = email.trim()
      this.password = password
    }
  }

  suspend fun signUp(
    fullName: String,
    email: String,
    password: String,
    accountType: AccountType,
  ): Result<SignUpResult> = runCatching {
    require(isConfigured) { "SUPABASE_ANON_KEY belum dikonfigurasi." }
    val cleanName = fullName.trim()
    val cleanEmail = email.trim()

    client.auth.signUpWith(Email) {
      this.email = cleanEmail
      this.password = password
      data = buildJsonObject {
        put("full_name", cleanName)
        put("account_type", accountType.dbValue)
      }
    }

    val activeSession = client.auth.currentSessionOrNull()
    val userId = client.auth.currentUserOrNull()?.id
    if (activeSession != null && userId != null) {
      // Trigger creates the profiles row; update account_type and full_name if session is immediately active
      runCatching {
        client.from("profiles").update(
          buildJsonObject {
            put("full_name", cleanName)
            put("account_type", accountType.dbValue)
          },
        ) {
          filter {
            ProfileDto::id eq userId
          }
        }
      }
      SignUpResult.SignedIn
    } else {
      SignUpResult.NeedsEmailConfirmation(cleanEmail)
    }
  }

  suspend fun signOut(): Result<Unit> = runCatching {
    if (!isConfigured) return@runCatching
    client.auth.signOut()
  }
}
