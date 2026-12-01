package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.model.AccountType
import com.example.data.model.ProfileDto
import com.example.data.repository.AuthRepository
import com.example.data.repository.ProfileRepository
import com.example.data.repository.SignUpResult
import com.example.data.repository.SupabaseErrorMapper
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AuthSessionState {
  data object Initializing : AuthSessionState
  data object Unauthenticated : AuthSessionState
  data class Authenticated(val userId: String, val email: String?) : AuthSessionState
}

data class AuthUiState(
  val isSupabaseConfigured: Boolean = true,
  val sessionState: AuthSessionState = AuthSessionState.Initializing,
  val currentProfile: ProfileDto? = null,
  val isProfileLoading: Boolean = false,
  val profileError: String? = null,
  val isSubmitting: Boolean = false,
  val authError: String? = null,
  val infoMessage: String? = null,
)

class SessionViewModel(
  private val authRepository: AuthRepository = AppContainer.authRepository,
  private val profileRepository: ProfileRepository = AppContainer.profileRepository,
) : ViewModel() {

  private val _uiState =
    MutableStateFlow(AuthUiState(isSupabaseConfigured = authRepository.isConfigured))
  val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

  init {
    observeSession()
  }

  private fun observeSession() {
    if (!authRepository.isConfigured) {
      _uiState.update {
        it.copy(
          isSupabaseConfigured = false,
          sessionState = AuthSessionState.Unauthenticated,
        )
      }
      return
    }

    viewModelScope.launch {
      authRepository.awaitInitialization()
      authRepository.sessionStatus.collect { status ->
        when (status) {
          is SessionStatus.Initializing -> {
            _uiState.update { it.copy(sessionState = AuthSessionState.Initializing) }
          }
          is SessionStatus.Authenticated -> {
            val userId = status.session.user?.id ?: authRepository.currentUserId()
            val email = status.session.user?.email ?: authRepository.currentUserEmail()
            if (userId != null) {
              _uiState.update {
                it.copy(
                  sessionState = AuthSessionState.Authenticated(userId, email),
                  authError = null,
                )
              }
              loadCurrentProfile(userId)
            } else {
              _uiState.update {
                it.copy(
                  sessionState = AuthSessionState.Unauthenticated,
                  currentProfile = null,
                )
              }
            }
          }
          is SessionStatus.NotAuthenticated -> {
            _uiState.update {
              it.copy(
                sessionState = AuthSessionState.Unauthenticated,
                currentProfile = null,
                profileError = null,
              )
            }
          }
          is SessionStatus.RefreshFailure -> {
            _uiState.update {
              it.copy(
                sessionState = AuthSessionState.Unauthenticated,
                currentProfile = null,
              )
            }
          }
        }
      }
    }
  }

  fun refreshProfile() {
    val userId = (uiState.value.sessionState as? AuthSessionState.Authenticated)?.userId ?: return
    loadCurrentProfile(userId)
  }

  private fun loadCurrentProfile(userId: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isProfileLoading = true, profileError = null) }
      profileRepository
        .getProfile(userId)
        .onSuccess { profile ->
          _uiState.update {
            it.copy(
              currentProfile = profile,
              isProfileLoading = false,
              profileError =
                if (profile == null) {
                  "Profil belum tersedia. Silakan muat ulang sebentar lagi."
                } else {
                  null
                },
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isProfileLoading = false,
              profileError = SupabaseErrorMapper.toUserMessage(error, "Gagal memuat profil."),
            )
          }
        }
    }
  }

  fun signIn(email: String, password: String) {
    if (email.isBlank() || password.isBlank()) {
      _uiState.update { it.copy(authError = "Email dan kata sandi wajib diisi.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, authError = null, infoMessage = null) }
      authRepository
        .signIn(email, password)
        .onSuccess {
          _uiState.update { it.copy(isSubmitting = false, authError = null) }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              authError = SupabaseErrorMapper.toUserMessage(error, "Gagal masuk ke akun."),
            )
          }
        }
    }
  }

  fun signUp(
    fullName: String,
    email: String,
    password: String,
    accountType: AccountType,
    onNeedsEmailConfirmation: (String) -> Unit,
  ) {
    if (fullName.trim().length < 2) {
      _uiState.update { it.copy(authError = "Nama lengkap minimal 2 karakter.") }
      return
    }
    if (!email.contains("@") || !email.contains(".")) {
      _uiState.update { it.copy(authError = "Masukkan alamat email yang valid.") }
      return
    }
    if (password.length < 6) {
      _uiState.update { it.copy(authError = "Kata sandi minimal 6 karakter.") }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, authError = null, infoMessage = null) }
      authRepository
        .signUp(fullName, email, password, accountType)
        .onSuccess { result ->
          when (result) {
            SignUpResult.SignedIn -> {
              _uiState.update { it.copy(isSubmitting = false, authError = null) }
            }
            is SignUpResult.NeedsEmailConfirmation -> {
              _uiState.update {
                it.copy(
                  isSubmitting = false,
                  infoMessage =
                    "Akun dibuat. Cek email ${result.email} untuk konfirmasi lalu masuk.",
                )
              }
              onNeedsEmailConfirmation(result.email)
            }
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              authError = SupabaseErrorMapper.toUserMessage(error, "Gagal mendaftarkan akun."),
            )
          }
        }
    }
  }

  fun signOut() {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, authError = null) }
      authRepository
        .signOut()
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              sessionState = AuthSessionState.Unauthenticated,
              currentProfile = null,
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              authError = SupabaseErrorMapper.toUserMessage(error, "Gagal keluar dari akun."),
            )
          }
        }
    }
  }

  fun clearMessages() {
    _uiState.update { it.copy(authError = null, infoMessage = null) }
  }
}
