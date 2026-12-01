package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.Formatters
import com.example.data.model.OfferCategory
import com.example.data.model.RequestStatus
import com.example.ui.components.AvatarBadge
import com.example.ui.components.CategoryPill
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.RequestStatusBadge
import com.example.ui.components.SeventBackTopBar
import com.example.ui.components.SeventPrimaryButton
import com.example.ui.components.SeventSecondaryButton
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MonoMetaStyle
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.RequestDetailUiState

@Composable
fun RequestDetailScreen(
  uiState: RequestDetailUiState,
  onBack: () -> Unit,
  onRefresh: () -> Unit,
  onUpdateStatus: (RequestStatus) -> Unit,
  onSendMessage: (String, () -> Unit) -> Unit,
  onClearActionMessage: () -> Unit,
) {
  val detail = uiState.detail
  val currentUserId = uiState.currentUserId
  val snackbarHostState = remember { SnackbarHostState() }
  var confirmTargetStatus by remember { mutableStateOf<RequestStatus?>(null) }
  var messageDraft by rememberSaveable { mutableStateOf("") }

  LaunchedEffect(uiState.actionMessage) {
    val msg = uiState.actionMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      onClearActionMessage()
    }
  }

  confirmTargetStatus?.let { targetStatus ->
    val (title, body, confirmText) =
      when (targetStatus) {
        RequestStatus.REJECTED ->
          Triple(
            "Tolak pengajuan?",
            "Pemilik UMKM akan melihat bahwa pengajuan ini ditolak.",
            "Ya, tolak",
          )
        RequestStatus.CANCELLED ->
          Triple(
            "Batalkan pengajuan?",
            "Pengajuan yang dibatalkan tidak bisa dibuka kembali, namun Anda bisa mengajukan lagi nanti.",
            "Ya, batalkan",
          )
        else ->
          Triple(
            "Perbarui status?",
            "Status kerja sama akan diubah menjadi ${targetStatus.label}.",
            "Konfirmasi",
          )
      }
    AlertDialog(
      onDismissRequest = { confirmTargetStatus = null },
      title = { Text(text = title, style = MaterialTheme.typography.titleMedium) },
      text = { Text(text = body, style = MaterialTheme.typography.bodyMedium) },
      confirmButton = {
        TextButton(
          onClick = {
            confirmTargetStatus = null
            onUpdateStatus(targetStatus)
          },
          modifier = Modifier.testTag("confirm_status_dialog_button"),
        ) {
          Text(
            text = confirmText,
            color = if (targetStatus == RequestStatus.REJECTED) StatusDanger else BrandBlue,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmTargetStatus = null }) {
          Text("Batal", color = TextSecondary)
        }
      },
      containerColor = SurfaceCard,
    )
  }

  val status = detail?.let { RequestStatus.fromDb(it.request.status) }
  val isOfferOwner = detail != null && detail.offer?.ownerId == currentUserId
  val isRequester = detail != null && detail.request.requesterId == currentUserId

  Scaffold(
    containerColor = AppBackground,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      SeventBackTopBar(
        title = "Detail Kerja Sama",
        onBack = onBack,
        actions = {
          IconButton(
            onClick = onRefresh,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("request_detail_refresh"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Refresh,
              contentDescription = "Muat ulang",
              tint = TextPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        },
      )
    },
    bottomBar = {
      if (detail != null && status != null) {
        val showProviderPending = isOfferOwner && status == RequestStatus.PENDING
        val showProviderAccepted = isOfferOwner && status == RequestStatus.ACCEPTED
        val showRequesterPending = isRequester && status == RequestStatus.PENDING

        if (showProviderPending || showProviderAccepted || showRequesterPending) {
          Surface(color = SurfaceCard) {
            Column {
              HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .navigationBarsPadding()
                  .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
              ) {
                when {
                  showProviderPending -> {
                    Row(
                      horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      SeventSecondaryButton(
                        text = "Tolak",
                        onClick = { confirmTargetStatus = RequestStatus.REJECTED },
                        enabled = !uiState.isUpdatingStatus,
                        isDestructive = true,
                        modifier = Modifier.weight(1f),
                        testTag = "reject_request_button",
                      )
                      SeventPrimaryButton(
                        text = if (uiState.isUpdatingStatus) "Memproses" else "Terima",
                        onClick = { onUpdateStatus(RequestStatus.ACCEPTED) },
                        isLoading = uiState.isUpdatingStatus,
                        modifier = Modifier.weight(1f),
                        testTag = "accept_request_button",
                      )
                    }
                  }
                  showProviderAccepted -> {
                    SeventPrimaryButton(
                      text = if (uiState.isUpdatingStatus) "Memproses" else "Tandai selesai",
                      onClick = { confirmTargetStatus = RequestStatus.COMPLETED },
                      isLoading = uiState.isUpdatingStatus,
                      modifier = Modifier.fillMaxWidth(),
                      testTag = "complete_request_button",
                    )
                  }
                  showRequesterPending -> {
                    SeventSecondaryButton(
                      text = "Batalkan pengajuan",
                      onClick = { confirmTargetStatus = RequestStatus.CANCELLED },
                      enabled = !uiState.isUpdatingStatus,
                      isDestructive = true,
                      modifier = Modifier.fillMaxWidth(),
                      testTag = "cancel_request_button",
                    )
                  }
                }
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      verticalArrangement = Arrangement.spacedBy(DesignSpacing.Lg),
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(DesignSpacing.Lg),
    ) {
      when {
        uiState.isLoading && detail == null -> {
          LoadingSkeletonList(count = 3)
        }
        uiState.errorMessage != null && detail == null -> {
          ErrorBannerCard(
            message = uiState.errorMessage,
            onRetry = onRefresh,
          )
        }
        detail != null && status != null -> {
          if (uiState.errorMessage != null) {
            ErrorBannerCard(message = uiState.errorMessage)
          }

          Surface(
            shape = RoundedCornerShape(DesignRadius.Card),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                RequestStatusBadge(
                  status = status,
                  modifier = Modifier.testTag("request_detail_status_badge"),
                )
                val dateText = Formatters.formatDateTime(detail.request.createdAt)
                if (dateText.isNotEmpty()) {
                  Text(
                    text = dateText,
                    style = MonoMetaStyle,
                    color = TextMuted,
                  )
                }
              }

              Spacer(modifier = Modifier.height(DesignSpacing.Md))

              detail.offer?.let { offer ->
                CategoryPill(category = OfferCategory.fromDb(offer.category))
                Spacer(modifier = Modifier.height(DesignSpacing.Sm))
                Text(
                  text = offer.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(DesignSpacing.Xs))
                Text(
                  text =
                    "${Formatters.formatOfferPrice(offer)} · ${Formatters.formatLocation(offer.city, offer.province)}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                )
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(DesignRadius.Card),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
              modifier = Modifier.padding(DesignSpacing.Lg),
            ) {
              Text(
                text = "Profil usaha pengaju",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
              )

              detail.business?.let { biz ->
                Column {
                  Text(
                    text = biz.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                  )
                  Text(
                    text = "${biz.category} · ${Formatters.formatLocation(biz.city, biz.province)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                  )
                  if (!biz.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(DesignSpacing.Xs))
                    Text(
                      text = biz.description,
                      style = MaterialTheme.typography.bodyMedium,
                      color = TextMuted,
                    )
                  }
                }
              }

              HorizontalDivider(thickness = 1.dp, color = BorderSubtle)

              val counterpartLabel = if (isOfferOwner) "Pemilik UMKM" else "Penyedia mitra"
              val counterpart = if (isOfferOwner) detail.requesterProfile else detail.providerProfile
              val counterpartName = counterpart?.fullName ?: counterpartLabel

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
              ) {
                AvatarBadge(
                  name = counterpartName,
                  sizeDp = 40,
                  imageUrl = counterpart?.avatarUrl,
                )
                Column {
                  Text(
                    text = counterpartLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                  )
                  Text(
                    text = counterpartName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                  )
                }
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(DesignRadius.Card),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
              Text(
                text = "Pesan pengajuan awal",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
              )
              Spacer(modifier = Modifier.height(DesignSpacing.Sm))
              Text(
                text = detail.request.message,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(DesignRadius.Card),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
              modifier = Modifier.padding(DesignSpacing.Lg),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
                ) {
                  Text(
                    text = "Diskusi kerja sama",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                  )
                  if (uiState.isRealtimeActive) {
                    Surface(
                      shape = RoundedCornerShape(DesignRadius.Chip),
                      color = StatusSuccessBg,
                      border = BorderStroke(1.dp, StatusSuccessBorder),
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = DesignSpacing.Sm, vertical = DesignSpacing.Xs),
                      ) {
                        Box(
                          modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(StatusSuccess),
                        )
                        Spacer(modifier = Modifier.width(DesignSpacing.Xs))
                        Text(
                          text = "Live",
                          style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                          color = StatusSuccess,
                        )
                      }
                    }
                  }
                }
                TextButton(
                  onClick = onRefresh,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Text("Muat ulang", color = BrandBlue)
                }
              }

              if (uiState.messages.isEmpty()) {
                Text(
                  text = "Belum ada pesan lanjutan. Tulis pesan singkat untuk menindaklanjuti kerja sama.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextMuted,
                )
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
                  uiState.messages.forEach { msg ->
                    val isMine = msg.senderId == currentUserId
                    val align = if (isMine) Alignment.End else Alignment.Start
                    Column(
                      horizontalAlignment = align,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Surface(
                        shape = RoundedCornerShape(
                          topStart = DesignRadius.Card,
                          topEnd = DesignRadius.Card,
                          bottomEnd = if (isMine) DesignSpacing.Xs else DesignRadius.Card,
                          bottomStart = if (isMine) DesignRadius.Card else DesignSpacing.Xs,
                        ),
                        color = if (isMine) BrandBlue else AppBackground,
                        border = if (isMine) null else BorderStroke(1.dp, BorderSubtle),
                      ) {
                        Column(modifier = Modifier.padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Sm)) {
                          Text(
                            text = msg.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isMine) SurfaceCard else TextPrimary,
                          )
                          val time = Formatters.formatDateTime(msg.createdAt)
                          if (time.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(DesignSpacing.Xs))
                            Text(
                              text = time,
                              style = MonoMetaStyle,
                              color = if (isMine) SurfaceCard.copy(alpha = 0.78f) else TextMuted,
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
                modifier = Modifier.fillMaxWidth(),
              ) {
                OutlinedTextField(
                  value = messageDraft,
                  onValueChange = { if (it.length <= 2000) messageDraft = it },
                  placeholder = {
                    Text(
                      text = "Tulis pesan",
                      style = MaterialTheme.typography.bodyMedium,
                      color = TextMuted,
                    )
                  },
                  maxLines = 3,
                  shape = RoundedCornerShape(DesignRadius.Control),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = AppBackground,
                    focusedBorderColor = BrandBlue,
                    unfocusedBorderColor = BorderStrong,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("request_message_reply_input"),
                )
                IconButton(
                  onClick = {
                    val text = messageDraft.trim()
                    if (text.isNotEmpty()) {
                      onSendMessage(text) { messageDraft = "" }
                    }
                  },
                  enabled = messageDraft.isNotBlank() && !uiState.isSendingMessage,
                  modifier = Modifier
                    .size(48.dp)
                    .background(
                      color = if (messageDraft.isNotBlank()) BrandBlue else SurfaceElevated,
                      shape = RoundedCornerShape(DesignRadius.Control),
                    )
                    .testTag("request_message_send_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Kirim pesan",
                    tint = if (messageDraft.isNotBlank()) SurfaceCard else TextMuted,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
