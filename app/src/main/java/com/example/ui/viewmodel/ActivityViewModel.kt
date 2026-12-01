package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.model.PartnershipRequestStatusFilter
import com.example.data.model.RequestStatus
import com.example.data.model.RequestWithDetails
import com.example.data.repository.AuthRepository
import com.example.data.repository.RequestRepository
import com.example.data.repository.SupabaseErrorMapper
import com.example.notifications.SeventNotificationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActivitySegment(val label: String) {
  RECEIVED("Masuk"),
  SENT("Dikirim"),
}

data class ActivityUiState(
  val selectedSegment: ActivitySegment = ActivitySegment.RECEIVED,
  val selectedStatusFilter: PartnershipRequestStatusFilter = PartnershipRequestStatusFilter.ALL,
  val receivedRequests: List<RequestWithDetails> = emptyList(),
  val sentRequests: List<RequestWithDetails> = emptyList(),
  val statusFilteredRequests: List<RequestWithDetails>? = null,
  val isLoading: Boolean = false,
  val isFilteringStatus: Boolean = false,
  val isRealtimeActive: Boolean = false,
  val errorMessage: String? = null,
) {
  val activeSegmentRequests: List<RequestWithDetails>
    get() =
      when (selectedSegment) {
        ActivitySegment.RECEIVED -> receivedRequests
        ActivitySegment.SENT -> sentRequests
      }

  val pendingCount: Int
    get() = activeSegmentRequests.count {
      PartnershipRequestStatusFilter.PENDING.matches(RequestStatus.fromDb(it.request.status))
    }

  val approvedCount: Int
    get() = activeSegmentRequests.count {
      PartnershipRequestStatusFilter.APPROVED.matches(RequestStatus.fromDb(it.request.status))
    }

  val rejectedCount: Int
    get() = activeSegmentRequests.count {
      PartnershipRequestStatusFilter.REJECTED.matches(RequestStatus.fromDb(it.request.status))
    }

  val displayedRequests: List<RequestWithDetails>
    get() =
      when {
        selectedStatusFilter == PartnershipRequestStatusFilter.ALL -> activeSegmentRequests
        statusFilteredRequests != null -> statusFilteredRequests
        else -> activeSegmentRequests.filter {
          selectedStatusFilter.matches(RequestStatus.fromDb(it.request.status))
        }
      }
}

class ActivityViewModel(
  private val requestRepository: RequestRepository = AppContainer.requestRepository,
  private val authRepository: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(ActivityUiState())
  val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

  private var realtimeJob: Job? = null
  private var filterJob: Job? = null
  private var hasInitialSnapshot = false
  private var knownReceivedIds: Set<String> = emptySet()
  private var knownSentStatuses: Map<String, String> = emptyMap()

  fun selectSegment(segment: ActivitySegment) {
    val prev = _uiState.value.selectedSegment
    _uiState.update { it.copy(selectedSegment = segment, statusFilteredRequests = null) }
    if (prev != segment && _uiState.value.selectedStatusFilter != PartnershipRequestStatusFilter.ALL) {
      fetchFilteredRequestsFromSupabase(_uiState.value.selectedStatusFilter)
    }
  }

  fun selectStatusFilter(filter: PartnershipRequestStatusFilter) {
    _uiState.update {
      it.copy(
        selectedStatusFilter = filter,
        statusFilteredRequests = if (filter == PartnershipRequestStatusFilter.ALL) null else it.statusFilteredRequests,
        errorMessage = null,
      )
    }
    if (filter == PartnershipRequestStatusFilter.ALL) {
      filterJob?.cancel()
      _uiState.update { it.copy(isFilteringStatus = false, statusFilteredRequests = null) }
    } else {
      fetchFilteredRequestsFromSupabase(filter)
    }
  }

  private fun fetchFilteredRequestsFromSupabase(filter: PartnershipRequestStatusFilter) {
    val userId = authRepository.currentUserId() ?: return
    val isIncoming = _uiState.value.selectedSegment == ActivitySegment.RECEIVED
    filterJob?.cancel()
    filterJob = viewModelScope.launch {
      _uiState.update { it.copy(isFilteringStatus = true, errorMessage = null) }
      requestRepository
        .getRequestsByStatus(userId = userId, isIncoming = isIncoming, statusFilter = filter)
        .onSuccess { filtered ->
          _uiState.update {
            it.copy(
              isFilteringStatus = false,
              statusFilteredRequests = filtered,
              errorMessage = null,
            )
          }
        }
        .onFailure { error ->
          if (error is CancellationException) throw error
          _uiState.update {
            it.copy(
              isFilteringStatus = false,
              errorMessage = SupabaseErrorMapper.toUserMessage(error, "Gagal memfilter status pengajuan."),
            )
          }
        }
    }
  }

  fun startRealtime(appContext: Context) {
    val userId = authRepository.currentUserId() ?: return
    if (realtimeJob?.isActive == true) return
    realtimeJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isRealtimeActive = true) }
        requestRepository
          .observePartnershipRequestsChanges(userId)
          .catch {
            _uiState.update { it.copy(isRealtimeActive = false) }
          }
          .collect {
            loadRequests(appContext = appContext, notifyDiffs = true)
          }
      }
  }

  fun stopRealtime() {
    realtimeJob?.cancel()
    realtimeJob = null
    _uiState.update { it.copy(isRealtimeActive = false) }
  }

  fun loadRequests(appContext: Context? = null, notifyDiffs: Boolean = false) {
    val userId = authRepository.currentUserId() ?: return
    viewModelScope.launch {
      if (_uiState.value.receivedRequests.isEmpty() && _uiState.value.sentRequests.isEmpty()) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      }
      val receivedDeferred = async { requestRepository.getReceivedRequests(userId) }
      val sentDeferred = async { requestRepository.getSentRequests(userId) }

      val receivedResult = receivedDeferred.await()
      val sentResult = sentDeferred.await()

      val receivedList = receivedResult.getOrNull()
      val sentList = sentResult.getOrNull()

      if (appContext != null && notifyDiffs && hasInitialSnapshot) {
        if (receivedList != null) {
          val newlyArrived = receivedList.filter { it.request.id !in knownReceivedIds }
          newlyArrived.firstOrNull()?.let { latest ->
            val offerTitle = latest.offer?.title ?: "Penawaran Kemitraan"
            val businessName = latest.business?.name ?: "UMKM"
            SeventNotificationHelper.showActivityNotification(
              context = appContext,
              notificationId = latest.request.id.hashCode(),
              title = "Pengajuan kerja sama baru",
              body = "$businessName mengajukan kerja sama untuk \"$offerTitle\".",
            )
          }
        }
        if (sentList != null) {
          sentList.forEach { item ->
            val prevStatus = knownSentStatuses[item.request.id]
            if (prevStatus != null && prevStatus != item.request.status) {
              val nextLabel = RequestStatus.fromDb(item.request.status).label
              val offerTitle = item.offer?.title ?: "Penawaran Kemitraan"
              SeventNotificationHelper.showActivityNotification(
                context = appContext,
                notificationId = item.request.id.hashCode(),
                title = "Status pengajuan diperbarui",
                body = "Pengajuan untuk \"$offerTitle\" kini berstatus $nextLabel.",
              )
            }
          }
        }
      }

      if (receivedList != null) {
        knownReceivedIds = receivedList.map { it.request.id }.toSet()
      }
      if (sentList != null) {
        knownSentStatuses = sentList.associate { it.request.id to it.request.status }
      }
      if (receivedList != null || sentList != null) {
        hasInitialSnapshot = true
      }

      val firstError = receivedResult.exceptionOrNull() ?: sentResult.exceptionOrNull()
      _uiState.update {
        it.copy(
          receivedRequests = receivedList ?: it.receivedRequests,
          sentRequests = sentList ?: it.sentRequests,
          isLoading = false,
          errorMessage =
            firstError?.let { err ->
              SupabaseErrorMapper.toUserMessage(err, "Gagal memuat daftar kerja sama.")
            },
        )
      }

      val activeFilter = _uiState.value.selectedStatusFilter
      if (activeFilter != PartnershipRequestStatusFilter.ALL) {
        fetchFilteredRequestsFromSupabase(activeFilter)
      }
    }
  }
}
