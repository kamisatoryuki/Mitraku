package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.model.BusinessDto
import com.example.data.model.PartnerOfferDto
import com.example.data.model.ProfileDto
import com.example.data.model.ProfileUpdateDto
import com.example.data.repository.AuthRepository
import com.example.data.repository.BusinessRepository
import com.example.data.repository.MediaRepository
import com.example.data.repository.OfferRepository
import com.example.data.repository.ProfileRepository
import com.example.data.repository.SupabaseErrorMapper
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
  val profile: ProfileDto? = null,
  val myBusinesses: List<BusinessDto> = emptyList(),
  val myOffers: List<PartnerOfferDto> = emptyList(),
  val isLoading: Boolean = false,
  val isSaving: Boolean = false,
  val isUploadingAvatar: Boolean = false,
  val errorMessage: String? = null,
  val actionMessage: String? = null,
)

class ProfileViewModel(
  private val authRepository: AuthRepository = AppContainer.authRepository,
  private val profileRepository: ProfileRepository = AppContainer.profileRepository,
  private val businessRepository: BusinessRepository = AppContainer.businessRepository,
  private val offerRepository: OfferRepository = AppContainer.offerRepository,
  private val mediaRepository: MediaRepository = AppContainer.mediaRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(ProfileUiState())
  val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

  fun loadAll() {
    val userId = authRepository.currentUserId() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      val profileDeferred = async { profileRepository.getProfile(userId) }
      val bizDeferred = async { businessRepository.getMyBusinesses(userId, activeOnly = false) }
      val offerDeferred = async { offerRepository.getMyOffers(userId) }

      val profileRes = profileDeferred.await()
      val bizRes = bizDeferred.await()
      val offerRes = offerDeferred.await()

      val firstError =
        profileRes.exceptionOrNull() ?: bizRes.exceptionOrNull() ?: offerRes.exceptionOrNull()

      _uiState.update {
        it.copy(
          profile = profileRes.getOrNull() ?: it.profile,
          myBusinesses = bizRes.getOrDefault(it.myBusinesses),
          myOffers = offerRes.getOrDefault(it.myOffers),
          isLoading = false,
          errorMessage =
            firstError?.let { err ->
              SupabaseErrorMapper.toUserMessage(err, "Gagal memuat data profil.")
            },
        )
      }
    }
  }

  fun uploadAvatar(context: Context, uri: Uri, onUploaded: (String) -> Unit) {
    val userId = authRepository.currentUserId() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isUploadingAvatar = true, errorMessage = null) }
      mediaRepository
        .uploadImageFromUri(context, uri, folder = "avatars", userId = userId)
        .onSuccess { publicUrl ->
          _uiState.update { it.copy(isUploadingAvatar = false) }
          onUploaded(publicUrl)
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isUploadingAvatar = false,
              errorMessage = error.localizedMessage ?: "Gagal mengunggah foto profil.",
            )
          }
        }
    }
  }

  fun updateProfile(
    fullName: String,
    accountType: String,
    bio: String?,
    city: String?,
    province: String?,
    avatarUrl: String?,
    onSuccess: () -> Unit,
  ) {
    val userId = authRepository.currentUserId() ?: return
    if (fullName.trim().length < 2) {
      _uiState.update { it.copy(errorMessage = "Nama lengkap minimal 2 karakter.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true, errorMessage = null) }
      profileRepository
        .updateProfile(
          userId = userId,
          update =
            ProfileUpdateDto(
              fullName = fullName.trim(),
              accountType = accountType,
              bio = bio?.trim()?.ifBlank { null },
              city = city?.trim()?.ifBlank { null },
              province = province?.trim()?.ifBlank { null },
              avatarUrl = avatarUrl?.trim()?.ifBlank { null },
            ),
        )
        .onSuccess { updated ->
          _uiState.update {
            it.copy(
              profile = updated,
              isSaving = false,
              actionMessage = "Profil berhasil diperbarui.",
            )
          }
          onSuccess()
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSaving = false,
              errorMessage = SupabaseErrorMapper.toUserMessage(error, "Gagal menyimpan profil."),
            )
          }
        }
    }
  }

  fun toggleOfferActive(offerId: String, nextActive: Boolean) {
    viewModelScope.launch {
      offerRepository
        .setOfferActive(offerId, nextActive)
        .onSuccess { updated ->
          _uiState.update { state ->
            state.copy(
              myOffers = state.myOffers.map { if (it.id == offerId) updated else it },
              actionMessage =
                if (nextActive) "Penawaran diaktifkan kembali." else "Penawaran dinonaktifkan.",
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              actionMessage =
                SupabaseErrorMapper.toUserMessage(error, "Gagal mengubah status penawaran."),
            )
          }
        }
    }
  }

  fun clearMessages() {
    _uiState.update { it.copy(errorMessage = null, actionMessage = null) }
  }
}
