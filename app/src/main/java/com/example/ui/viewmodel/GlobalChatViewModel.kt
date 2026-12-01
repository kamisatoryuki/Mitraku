package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.model.GlobalChatMessageInsertDto
import com.example.data.model.GlobalChatMessageWithSender
import com.example.data.model.MentionHelper
import com.example.data.model.ProfileDto
import com.example.data.model.UploadedChatFile
import com.example.data.repository.AuthRepository
import com.example.data.repository.GlobalChatRepository
import com.example.data.repository.MediaRepository
import com.example.data.repository.ProfileRepository
import com.example.data.repository.SupabaseErrorMapper
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GlobalChatUiState(
  val messages: List<GlobalChatMessageWithSender> = emptyList(),
  val allProfiles: List<ProfileDto> = emptyList(),
  val activeMentionQuery: String? = null,
  val messageInput: String = "",
  val trackedMentions: Map<String, String> = emptyMap(),
  val pendingUploadedFile: UploadedChatFile? = null,
  val isLoading: Boolean = false,
  val isUploadingFile: Boolean = false,
  val isSending: Boolean = false,
  val isRealtimeActive: Boolean = false,
  val errorMessage: String? = null,
  val actionError: String? = null,
  val currentUserId: String? = null,
) {
  val filteredMentionCandidates: List<ProfileDto>
    get() {
      val query = activeMentionQuery?.trim()?.lowercase() ?: return emptyList()
      return allProfiles
        .filter { profile ->
          query.isEmpty() || profile.fullName.lowercase().contains(query)
        }
        .sortedWith(
          compareBy<ProfileDto> { it.id == currentUserId }
            .thenBy { it.fullName.lowercase() },
        )
        .take(15)
    }

  val knownProfileNames: List<String>
    get() = (
      allProfiles.map { it.fullName } +
        messages.mapNotNull { it.sender?.fullName }
      ).filter { it.isNotBlank() }.distinct()

  val canSend: Boolean
    get() = !isSending && !isUploadingFile && (messageInput.isNotBlank() || pendingUploadedFile != null)
}

class GlobalChatViewModel(
  private val globalChatRepository: GlobalChatRepository = AppContainer.globalChatRepository,
  private val profileRepository: ProfileRepository = AppContainer.profileRepository,
  private val mediaRepository: MediaRepository = AppContainer.mediaRepository,
  private val authRepository: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(GlobalChatUiState())
  val uiState: StateFlow<GlobalChatUiState> = _uiState.asStateFlow()

  private var realtimeJob: Job? = null

  fun loadInitial() {
    val userId = authRepository.currentUserId()
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isLoading = it.messages.isEmpty(),
          errorMessage = null,
          currentUserId = userId,
        )
      }

      val messagesDeferred = async { globalChatRepository.getRecentMessages(limit = 80) }
      val profilesDeferred = async { profileRepository.getAllProfiles(limit = 60) }

      val messagesResult = messagesDeferred.await()
      val profilesResult = profilesDeferred.await()

      messagesResult
        .onSuccess { list ->
          _uiState.update { state ->
            state.copy(
              messages = list,
              allProfiles = profilesResult.getOrDefault(state.allProfiles),
              isLoading = false,
              errorMessage = null,
              currentUserId = authRepository.currentUserId(),
            )
          }
        }
        .onFailure { error ->
          _uiState.update { state ->
            state.copy(
              allProfiles = profilesResult.getOrDefault(state.allProfiles),
              isLoading = false,
              errorMessage =
                SupabaseErrorMapper.toUserMessage(error, "Gagal memuat Global Chat."),
            )
          }
        }
    }
  }

  fun refreshSilently() {
    val userId = authRepository.currentUserId() ?: return
    viewModelScope.launch {
      globalChatRepository.getRecentMessages(limit = 80).onSuccess { list ->
        _uiState.update { state ->
          state.copy(
            messages = list,
            errorMessage = null,
            currentUserId = userId,
          )
        }
      }
      if (_uiState.value.allProfiles.isEmpty()) {
        profileRepository.getAllProfiles(limit = 60).onSuccess { profiles ->
          _uiState.update { it.copy(allProfiles = profiles) }
        }
      }
    }
  }

  fun startRealtime() {
    if (realtimeJob?.isActive == true) return
    realtimeJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isRealtimeActive = true) }
        globalChatRepository
          .observeGlobalChatMessages()
          .catch {
            _uiState.update { it.copy(isRealtimeActive = false) }
          }
          .collect { incomingDto ->
            val alreadyExists = _uiState.value.messages.any { it.message.id == incomingDto.id }
            if (!alreadyExists) {
              val enriched = globalChatRepository.enrichMessage(incomingDto)
              _uiState.update { state ->
                if (state.messages.any { it.message.id == enriched.message.id }) {
                  state
                } else {
                  state.copy(messages = state.messages + enriched)
                }
              }
            }
          }
      }
  }

  fun stopRealtime() {
    realtimeJob?.cancel()
    realtimeJob = null
    _uiState.update { it.copy(isRealtimeActive = false) }
  }

  override fun onCleared() {
    super.onCleared()
    stopRealtime()
  }

  fun onMessageInputChanged(text: String) {
    _uiState.update { state ->
      state.copy(
        messageInput = text,
        activeMentionQuery = MentionHelper.extractActiveMentionQuery(text),
        actionError = null,
      )
    }
  }

  fun insertMentionTrigger() {
    val current = _uiState.value.messageInput
    val next =
      when {
        current.isEmpty() -> "@"
        current.endsWith("@") -> current
        current.endsWith(" ") || current.endsWith("\n") -> "$current@"
        else -> "$current @"
      }
    _uiState.update { state ->
      state.copy(
        messageInput = next,
        activeMentionQuery = MentionHelper.extractActiveMentionQuery(next),
      )
    }
  }

  fun dismissMentionSuggestions() {
    _uiState.update { it.copy(activeMentionQuery = null) }
  }

  fun selectMention(profile: ProfileDto) {
    _uiState.update { state ->
      val updatedText = MentionHelper.applyMention(state.messageInput, profile.fullName)
      val updatedTracked = state.trackedMentions + (profile.fullName.trim() to profile.id)
      state.copy(
        messageInput = updatedText,
        trackedMentions = updatedTracked,
        activeMentionQuery = null,
      )
    }
  }

  fun uploadAttachment(context: Context, uri: Uri) {
    val userId = authRepository.currentUserId()
    if (userId == null) {
      _uiState.update { it.copy(actionError = "Sesi berakhir. Silakan masuk kembali.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isUploadingFile = true, actionError = null) }
      mediaRepository
        .uploadChatFileFromUri(context, uri, userId)
        .onSuccess { uploaded ->
          _uiState.update {
            it.copy(
              isUploadingFile = false,
              pendingUploadedFile = uploaded,
              actionError = null,
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isUploadingFile = false,
              actionError =
                SupabaseErrorMapper.toUserMessage(
                  error,
                  error.localizedMessage ?: "Gagal mengunggah lampiran.",
                ),
            )
          }
        }
    }
  }

  fun clearPendingAttachment() {
    _uiState.update { it.copy(pendingUploadedFile = null) }
  }

  fun sendMessage() {
    val state = _uiState.value
    if (state.isSending || state.isUploadingFile) return

    val senderId = authRepository.currentUserId()
    if (senderId == null) {
      _uiState.update { it.copy(actionError = "Sesi berakhir. Silakan masuk kembali.") }
      return
    }

    val cleanContent = state.messageInput.trim()
    val attachment = state.pendingUploadedFile
    if (cleanContent.isEmpty() && attachment == null) return
    if (cleanContent.length > 2000) {
      _uiState.update { it.copy(actionError = "Pesan maksimal 2.000 karakter.") }
      return
    }

    val mentionedIds = MentionHelper.filterValidMentionIds(cleanContent, state.trackedMentions)
    val payload =
      GlobalChatMessageInsertDto(
        senderId = senderId,
        content = cleanContent,
        mentionedUserIds = mentionedIds,
        fileUrl = attachment?.url,
        fileName = attachment?.fileName,
        fileMimeType = attachment?.mimeType,
        fileSizeBytes = attachment?.sizeBytes,
      )

    viewModelScope.launch {
      _uiState.update { it.copy(isSending = true, actionError = null) }
      globalChatRepository
        .sendMessage(payload)
        .onSuccess { sent ->
          _uiState.update { current ->
            val nextMessages =
              if (current.messages.any { it.message.id == sent.message.id }) {
                current.messages
              } else {
                current.messages + sent
              }
            current.copy(
              messages = nextMessages,
              messageInput = "",
              trackedMentions = emptyMap(),
              activeMentionQuery = null,
              pendingUploadedFile = null,
              isSending = false,
              actionError = null,
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSending = false,
              actionError =
                SupabaseErrorMapper.toUserMessage(error, "Gagal mengirim pesan ke Global Chat."),
            )
          }
        }
    }
  }

  fun clearActionError() {
    _uiState.update { it.copy(actionError = null) }
  }
}
