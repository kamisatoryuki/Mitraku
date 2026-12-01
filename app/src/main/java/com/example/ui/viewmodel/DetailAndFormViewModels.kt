package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.model.BusinessDto
import com.example.data.model.BusinessInsertDto
import com.example.data.model.BusinessUpdateDto
import com.example.data.model.OfferCategory
import com.example.data.model.OfferWithProvider
import com.example.data.model.PartnerOfferDto
import com.example.data.model.PartnerOfferInsertDto
import com.example.data.model.PartnerOfferUpdateDto
import com.example.data.model.PartnershipMessageDto
import com.example.data.model.PricingType
import com.example.data.model.RequestStatus
import com.example.data.model.RequestWithDetails
import com.example.data.model.ServiceMode
import com.example.data.repository.AuthRepository
import com.example.data.repository.BusinessRepository
import com.example.data.repository.MediaRepository
import com.example.data.repository.OfferRepository
import com.example.data.repository.RequestRepository
import com.example.data.repository.SeventAiRepository
import com.example.data.repository.SupabaseErrorMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OfferDetailUiState(
  val item: OfferWithProvider? = null,
  val currentUserId: String? = null,
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
)

class OfferDetailViewModel(
  private val offerRepository: OfferRepository = AppContainer.offerRepository,
  private val authRepository: AuthRepository = AppContainer.authRepository,
) : ViewModel() {
  private val _uiState = MutableStateFlow(OfferDetailUiState())
  val uiState: StateFlow<OfferDetailUiState> = _uiState.asStateFlow()

  fun load(offerId: String) {
    val userId = authRepository.currentUserId()
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null, currentUserId = userId) }
      offerRepository
        .getOfferDetail(offerId, userId)
        .onSuccess { item ->
          _uiState.update {
            it.copy(
              item = item,
              isLoading = false,
              errorMessage = if (item == null) "Penawaran tidak ditemukan." else null,
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isLoading = false,
              errorMessage =
                SupabaseErrorMapper.toUserMessage(error, "Gagal memuat detail penawaran."),
            )
          }
        }
    }
  }

  fun toggleFavorite() {
    val userId = authRepository.currentUserId() ?: return
    val current = _uiState.value.item ?: return
    val next = !current.isFavorite
    _uiState.update { it.copy(item = current.copy(isFavorite = next)) }
    viewModelScope.launch {
      offerRepository.toggleFavorite(userId, current.offer.id, current.isFavorite).onFailure { err ->
        _uiState.update {
          it.copy(
            item = current,
            errorMessage = SupabaseErrorMapper.toUserMessage(err, "Gagal memperbarui favorit."),
          )
        }
      }
    }
  }
}

data class OfferFormUiState(
  val existingOffer: PartnerOfferDto? = null,
  val isLoading: Boolean = false,
  val isSaving: Boolean = false,
  val isUploadingImage: Boolean = false,
  val isGeneratingAiCopy: Boolean = false,
  val errorMessage: String? = null,
  val aiHelperError: String? = null,
)

class OfferFormViewModel(
  private val offerRepository: OfferRepository = AppContainer.offerRepository,
  private val authRepository: AuthRepository = AppContainer.authRepository,
  private val mediaRepository: MediaRepository = AppContainer.mediaRepository,
  private val aiRepository: SeventAiRepository = AppContainer.aiRepository,
) : ViewModel() {
  private val _uiState = MutableStateFlow(OfferFormUiState())
  val uiState: StateFlow<OfferFormUiState> = _uiState.asStateFlow()

  fun loadForEdit(offerId: String?) {
    if (offerId == null) {
      _uiState.value = OfferFormUiState()
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      offerRepository
        .getOfferDetail(offerId, authRepository.currentUserId())
        .onSuccess { detail ->
          _uiState.update {
            it.copy(
              existingOffer = detail?.offer,
              isLoading = false,
              errorMessage = if (detail == null) "Penawaran tidak ditemukan." else null,
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isLoading = false,
              errorMessage = SupabaseErrorMapper.toUserMessage(error, "Gagal memuat penawaran."),
            )
          }
        }
    }
  }

  fun uploadOfferImage(context: Context, uri: Uri, onUploaded: (String) -> Unit) {
    val ownerId = authRepository.currentUserId() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isUploadingImage = true, errorMessage = null) }
      mediaRepository
        .uploadImageFromUri(context, uri, folder = "offers", userId = ownerId)
        .onSuccess { publicUrl ->
          _uiState.update { it.copy(isUploadingImage = false) }
          onUploaded(publicUrl)
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isUploadingImage = false,
              errorMessage = error.localizedMessage ?: "Gagal mengunggah foto penawaran.",
            )
          }
        }
    }
  }

  fun refineDescriptionWithAi(
    title: String,
    category: OfferCategory,
    serviceMode: ServiceMode,
    pricingType: PricingType,
    city: String,
    roughNotes: String,
    onStreamingText: (String) -> Unit,
  ) {
    if (title.trim().length < 3 && roughNotes.trim().length < 5) {
      _uiState.update {
        it.copy(aiHelperError = "Isi judul penawaran atau catatan singkat terlebih dahulu.")
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isGeneratingAiCopy = true, aiHelperError = null) }
      try {
        aiRepository
          .streamRefinedOfferDescription(
            title = title,
            category = category,
            serviceMode = serviceMode,
            pricingType = pricingType,
            city = city,
            roughNotes = roughNotes.ifBlank { title },
          )
          .collect { partial ->
            onStreamingText(partial)
          }
        _uiState.update { it.copy(isGeneratingAiCopy = false) }
      } catch (e: TimeoutCancellationException) {
        _uiState.update {
          it.copy(
            isGeneratingAiCopy = false,
            aiHelperError = "Pembuatan deskripsi AI melebihi batas waktu. Coba lagi.",
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isGeneratingAiCopy = false,
            aiHelperError = e.localizedMessage ?: "Gagal merapikan deskripsi dengan AI.",
          )
        }
      }
    }
  }

  fun saveOffer(
    offerId: String?,
    title: String,
    category: OfferCategory,
    description: String,
    serviceArea: String,
    city: String,
    province: String,
    serviceMode: ServiceMode,
    pricingType: PricingType,
    priceInput: String,
    priceUnit: String,
    imageUrl: String,
    isActive: Boolean,
    onSuccess: () -> Unit,
  ) {
    val ownerId = authRepository.currentUserId()
    if (ownerId == null) {
      _uiState.update { it.copy(errorMessage = "Sesi berakhir. Silakan masuk kembali.") }
      return
    }
    if (title.trim().length < 4) {
      _uiState.update { it.copy(errorMessage = "Judul penawaran minimal 4 karakter.") }
      return
    }
    if (description.trim().length < 10) {
      _uiState.update { it.copy(errorMessage = "Deskripsi penawaran minimal 10 karakter.") }
      return
    }

    val parsedPrice: Double? =
      if (pricingType == PricingType.FIXED) {
        val clean = priceInput.replace(".", "").replace(",", "").trim()
        val value = clean.toDoubleOrNull()
        if (value == null || value < 0.0) {
          _uiState.update {
            it.copy(errorMessage = "Masukkan nominal harga yang valid (minimal 0).")
          }
          return
        }
        value
      } else {
        null
      }

    val cleanImageUrl = imageUrl.trim().ifBlank { null }

    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true, errorMessage = null) }
      val result =
        if (offerId == null) {
          offerRepository.createOffer(
            PartnerOfferInsertDto(
              ownerId = ownerId,
              title = title.trim(),
              category = category.dbValue,
              description = description.trim(),
              serviceArea = serviceArea.trim().ifBlank { null },
              city = city.trim().ifBlank { null },
              province = province.trim().ifBlank { null },
              serviceMode = serviceMode.dbValue,
              pricingType = pricingType.dbValue,
              price = parsedPrice,
              priceUnit = priceUnit.trim().ifBlank { null },
              imageUrl = cleanImageUrl,
              isActive = isActive,
            ),
          )
        } else {
          offerRepository.updateOffer(
            offerId = offerId,
            payload =
              PartnerOfferUpdateDto(
                title = title.trim(),
                category = category.dbValue,
                description = description.trim(),
                serviceArea = serviceArea.trim().ifBlank { null },
                city = city.trim().ifBlank { null },
                province = province.trim().ifBlank { null },
                serviceMode = serviceMode.dbValue,
                pricingType = pricingType.dbValue,
                price = parsedPrice,
                priceUnit = priceUnit.trim().ifBlank { null },
                imageUrl = cleanImageUrl,
                isActive = isActive,
              ),
          )
        }

      result
        .onSuccess {
          _uiState.update { it.copy(isSaving = false) }
          onSuccess()
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSaving = false,
              errorMessage = SupabaseErrorMapper.toUserMessage(error, "Gagal menyimpan penawaran."),
            )
          }
        }
    }
  }
}

data class BusinessFormUiState(
  val existingBusiness: BusinessDto? = null,
  val isLoading: Boolean = false,
  val isSaving: Boolean = false,
  val isUploadingLogo: Boolean = false,
  val errorMessage: String? = null,
)

class BusinessFormViewModel(
  private val businessRepository: BusinessRepository = AppContainer.businessRepository,
  private val authRepository: AuthRepository = AppContainer.authRepository,
  private val mediaRepository: MediaRepository = AppContainer.mediaRepository,
) : ViewModel() {
  private val _uiState = MutableStateFlow(BusinessFormUiState())
  val uiState: StateFlow<BusinessFormUiState> = _uiState.asStateFlow()

  fun loadForEdit(businessId: String?) {
    if (businessId == null) {
      _uiState.value = BusinessFormUiState()
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      businessRepository
        .getBusinessById(businessId)
        .onSuccess { biz ->
          _uiState.update {
            it.copy(
              existingBusiness = biz,
              isLoading = false,
              errorMessage = if (biz == null) "Data usaha tidak ditemukan." else null,
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isLoading = false,
              errorMessage = SupabaseErrorMapper.toUserMessage(error, "Gagal memuat data usaha."),
            )
          }
        }
    }
  }

  fun uploadBusinessLogo(context: Context, uri: Uri, onUploaded: (String) -> Unit) {
    val ownerId = authRepository.currentUserId() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isUploadingLogo = true, errorMessage = null) }
      mediaRepository
        .uploadImageFromUri(context, uri, folder = "businesses", userId = ownerId)
        .onSuccess { publicUrl ->
          _uiState.update { it.copy(isUploadingLogo = false) }
          onUploaded(publicUrl)
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isUploadingLogo = false,
              errorMessage = error.localizedMessage ?: "Gagal mengunggah logo usaha.",
            )
          }
        }
    }
  }

  fun saveBusiness(
    businessId: String?,
    name: String,
    category: String,
    description: String,
    address: String,
    city: String,
    province: String,
    logoUrl: String,
    isActive: Boolean,
    onSuccess: () -> Unit,
  ) {
    val ownerId = authRepository.currentUserId()
    if (ownerId == null) {
      _uiState.update { it.copy(errorMessage = "Sesi berakhir. Silakan masuk kembali.") }
      return
    }
    if (name.trim().length < 2) {
      _uiState.update { it.copy(errorMessage = "Nama usaha wajib diisi (minimal 2 karakter).") }
      return
    }
    if (category.trim().isEmpty()) {
      _uiState.update { it.copy(errorMessage = "Bidang / kategori usaha wajib diisi.") }
      return
    }
    if (city.trim().isEmpty() || province.trim().isEmpty()) {
      _uiState.update { it.copy(errorMessage = "Kota dan provinsi usaha wajib diisi.") }
      return
    }

    val cleanLogoUrl = logoUrl.trim().ifBlank { null }

    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true, errorMessage = null) }
      val result =
        if (businessId == null) {
          businessRepository.createBusiness(
            BusinessInsertDto(
              ownerId = ownerId,
              name = name.trim(),
              category = category.trim(),
              description = description.trim().ifBlank { null },
              address = address.trim().ifBlank { null },
              city = city.trim(),
              province = province.trim(),
              logoUrl = cleanLogoUrl,
              isActive = isActive,
            ),
          )
        } else {
          businessRepository.updateBusiness(
            businessId = businessId,
            payload =
              BusinessUpdateDto(
                name = name.trim(),
                category = category.trim(),
                description = description.trim().ifBlank { null },
                address = address.trim().ifBlank { null },
                city = city.trim(),
                province = province.trim(),
                logoUrl = cleanLogoUrl,
                isActive = isActive,
              ),
          )
        }

      result
        .onSuccess {
          _uiState.update { it.copy(isSaving = false) }
          onSuccess()
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSaving = false,
              errorMessage = SupabaseErrorMapper.toUserMessage(error, "Gagal menyimpan usaha."),
            )
          }
        }
    }
  }
}

data class SubmitRequestUiState(
  val offerDetail: OfferWithProvider? = null,
  val myActiveBusinesses: List<BusinessDto> = emptyList(),
  val selectedBusinessId: String? = null,
  val isLoading: Boolean = false,
  val isSubmitting: Boolean = false,
  val isGeneratingDraft: Boolean = false,
  val errorMessage: String? = null,
  val aiDraftError: String? = null,
)

class SubmitRequestViewModel(
  private val offerRepository: OfferRepository = AppContainer.offerRepository,
  private val businessRepository: BusinessRepository = AppContainer.businessRepository,
  private val requestRepository: RequestRepository = AppContainer.requestRepository,
  private val authRepository: AuthRepository = AppContainer.authRepository,
  private val aiRepository: SeventAiRepository = AppContainer.aiRepository,
) : ViewModel() {
  private val _uiState = MutableStateFlow(SubmitRequestUiState())
  val uiState: StateFlow<SubmitRequestUiState> = _uiState.asStateFlow()

  fun load(offerId: String) {
    val userId = authRepository.currentUserId() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      val offerDeferred = async { offerRepository.getOfferDetail(offerId, userId) }
      val bizDeferred = async { businessRepository.getMyBusinesses(userId, activeOnly = true) }

      val offerRes = offerDeferred.await()
      val bizRes = bizDeferred.await()

      val businesses = bizRes.getOrDefault(emptyList())
      val err = offerRes.exceptionOrNull() ?: bizRes.exceptionOrNull()
      _uiState.update { prev ->
        prev.copy(
          offerDetail = offerRes.getOrNull(),
          myActiveBusinesses = businesses,
          selectedBusinessId =
            prev.selectedBusinessId?.takeIf { id -> businesses.any { it.id == id } }
              ?: businesses.firstOrNull()?.id,
          isLoading = false,
          errorMessage =
            err?.let { SupabaseErrorMapper.toUserMessage(it, "Gagal memuat data pengajuan.") },
        )
      }
    }
  }

  fun selectBusiness(businessId: String) {
    _uiState.update { it.copy(selectedBusinessId = businessId, errorMessage = null) }
  }

  fun generatePitchDraftWithAi(extraNotes: String, onStreamingText: (String) -> Unit) {
    val detail = _uiState.value.offerDetail ?: return
    val biz = _uiState.value.myActiveBusinesses.firstOrNull { it.id == _uiState.value.selectedBusinessId }
    if (biz == null) {
      _uiState.update { it.copy(aiDraftError = "Pilih usaha UMKM Anda terlebih dahulu.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isGeneratingDraft = true, aiDraftError = null) }
      try {
        aiRepository
          .streamPartnershipRequestDraft(
            business = biz,
            offer = detail.offer,
            providerName = detail.provider?.fullName,
            extraNotes = extraNotes,
          )
          .collect { partial ->
            onStreamingText(partial.take(1500))
          }
        _uiState.update { it.copy(isGeneratingDraft = false) }
      } catch (e: TimeoutCancellationException) {
        _uiState.update {
          it.copy(
            isGeneratingDraft = false,
            aiDraftError = "Pembuatan draf AI melebihi batas waktu. Coba lagi.",
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isGeneratingDraft = false,
            aiDraftError = e.localizedMessage ?: "Gagal membuat draf pengajuan dengan AI.",
          )
        }
      }
    }
  }

  fun submit(offerId: String, message: String, onSuccess: (String) -> Unit) {
    val requesterId = authRepository.currentUserId()
    if (requesterId == null) {
      _uiState.update { it.copy(errorMessage = "Sesi berakhir. Silakan masuk kembali.") }
      return
    }
    val businessId = _uiState.value.selectedBusinessId
    if (businessId == null) {
      _uiState.update {
        it.copy(errorMessage = "Pilih atau buat profil usaha aktif terlebih dahulu.")
      }
      return
    }
    val cleanMessage = message.trim()
    if (cleanMessage.length < 5) {
      _uiState.update { it.copy(errorMessage = "Pesan pengajuan minimal 5 karakter.") }
      return
    }
    if (cleanMessage.length > 1500) {
      _uiState.update { it.copy(errorMessage = "Pesan pengajuan maksimal 1.500 karakter.") }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      requestRepository
        .createRequest(
          businessId = businessId,
          offerId = offerId,
          requesterId = requesterId,
          message = cleanMessage,
        )
        .onSuccess { created ->
          _uiState.update { it.copy(isSubmitting = false) }
          onSuccess(created.id)
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              errorMessage =
                SupabaseErrorMapper.toUserMessage(error, "Gagal mengirim pengajuan kerja sama."),
            )
          }
        }
    }
  }
}

data class RequestDetailUiState(
  val detail: RequestWithDetails? = null,
  val messages: List<PartnershipMessageDto> = emptyList(),
  val currentUserId: String? = null,
  val isLoading: Boolean = false,
  val isUpdatingStatus: Boolean = false,
  val isSendingMessage: Boolean = false,
  val isRealtimeActive: Boolean = false,
  val errorMessage: String? = null,
  val actionMessage: String? = null,
)

class RequestDetailViewModel(
  private val requestRepository: RequestRepository = AppContainer.requestRepository,
  private val authRepository: AuthRepository = AppContainer.authRepository,
) : ViewModel() {
  private val _uiState = MutableStateFlow(RequestDetailUiState())
  val uiState: StateFlow<RequestDetailUiState> = _uiState.asStateFlow()

  private var messagesRealtimeJob: Job? = null
  private var statusRealtimeJob: Job? = null

  fun load(requestId: String) {
    val userId = authRepository.currentUserId()
    viewModelScope.launch {
      if (_uiState.value.detail == null) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, currentUserId = userId) }
      }
      val detailRes = requestRepository.getRequestDetail(requestId)
      val messagesRes = requestRepository.getMessages(requestId)

      detailRes
        .onSuccess { detail ->
          _uiState.update {
            it.copy(
              detail = detail,
              messages = messagesRes.getOrDefault(it.messages),
              isLoading = false,
              errorMessage = if (detail == null) "Permintaan tidak ditemukan." else null,
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isLoading = false,
              errorMessage =
                SupabaseErrorMapper.toUserMessage(error, "Gagal memuat detail permintaan."),
            )
          }
        }
    }
  }

  fun startRealtime(requestId: String) {
    if (messagesRealtimeJob?.isActive == true) return
    messagesRealtimeJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isRealtimeActive = true) }
        requestRepository
          .observeRequestMessages(requestId)
          .catch {
            _uiState.update { it.copy(isRealtimeActive = false) }
          }
          .collect { incoming ->
            _uiState.update { state ->
              if (state.messages.any { it.id == incoming.id }) {
                state
              } else {
                state.copy(messages = state.messages + incoming)
              }
            }
          }
      }

    statusRealtimeJob =
      viewModelScope.launch {
        requestRepository
          .observePartnershipRequestsChanges("detail-$requestId")
          .catch { }
          .collect {
            requestRepository.getRequestDetail(requestId).onSuccess { refreshed ->
              if (refreshed != null) {
                _uiState.update { it.copy(detail = refreshed) }
              }
            }
          }
      }
  }

  fun stopRealtime() {
    messagesRealtimeJob?.cancel()
    statusRealtimeJob?.cancel()
    messagesRealtimeJob = null
    statusRealtimeJob = null
    _uiState.update { it.copy(isRealtimeActive = false) }
  }

  override fun onCleared() {
    super.onCleared()
    stopRealtime()
  }

  fun updateStatus(requestId: String, nextStatus: RequestStatus) {
    viewModelScope.launch {
      _uiState.update { it.copy(isUpdatingStatus = true, errorMessage = null, actionMessage = null) }
      requestRepository
        .updateRequestStatus(requestId, nextStatus)
        .onSuccess { updated ->
          _uiState.update { state ->
            state.copy(
              detail = state.detail?.copy(request = updated),
              isUpdatingStatus = false,
              actionMessage = "Status diperbarui menjadi ${nextStatus.label}.",
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isUpdatingStatus = false,
              errorMessage =
                SupabaseErrorMapper.toUserMessage(error, "Gagal memperbarui status permintaan."),
            )
          }
        }
    }
  }

  fun sendMessage(requestId: String, content: String, onSent: () -> Unit) {
    val senderId = authRepository.currentUserId() ?: return
    val clean = content.trim()
    if (clean.isEmpty() || clean.length > 2000) return

    viewModelScope.launch {
      _uiState.update { it.copy(isSendingMessage = true, errorMessage = null) }
      requestRepository
        .sendMessage(requestId, senderId, clean)
        .onSuccess { msg ->
          _uiState.update { state ->
            val updated =
              if (state.messages.any { it.id == msg.id }) state.messages else state.messages + msg
            state.copy(
              messages = updated,
              isSendingMessage = false,
            )
          }
          onSent()
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSendingMessage = false,
              errorMessage =
                SupabaseErrorMapper.toUserMessage(error, "Gagal mengirim pesan."),
            )
          }
        }
    }
  }

  fun clearActionMessage() {
    _uiState.update { it.copy(actionMessage = null) }
  }
}
