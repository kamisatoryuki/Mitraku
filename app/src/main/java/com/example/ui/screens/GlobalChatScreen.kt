package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AccountType
import com.example.data.model.Formatters
import com.example.data.model.GlobalChatMessageWithSender
import com.example.data.model.MentionHelper
import com.example.data.model.ProfileDto
import com.example.ui.components.AvatarBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.SeventMainTopBar
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MonoMetaStyle
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GlobalChatUiState

@Composable
fun GlobalChatScreen(
  uiState: GlobalChatUiState,
  onMessageInputChange: (String) -> Unit,
  onTriggerMention: () -> Unit,
  onSelectMention: (ProfileDto) -> Unit,
  onDismissMention: () -> Unit,
  onUploadFile: (android.content.Context, Uri) -> Unit,
  onClearAttachment: () -> Unit,
  onSendMessage: () -> Unit,
  onRefresh: () -> Unit,
  onSilentRefresh: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current.applicationContext
  val listState = rememberLazyListState()

  val documentPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
    onResult = { uri ->
      if (uri != null) {
        onUploadFile(context, uri)
      }
    },
  )

  LaunchedEffect(Unit) {
    onSilentRefresh()
  }

  LaunchedEffect(uiState.messages.size) {
    if (uiState.messages.isNotEmpty()) {
      listState.animateScrollToItem(uiState.messages.lastIndex)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBackground)
      .imePadding(),
  ) {
    SeventMainTopBar(
      title = "Global Chat",
      actions = {
        if (uiState.isRealtimeActive) {
          Surface(
            color = StatusSuccessBg,
            border = BorderStroke(1.dp, StatusSuccessBorder),
            shape = RoundedCornerShape(DesignRadius.Chip),
            modifier = Modifier.padding(end = DesignSpacing.Xs),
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
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Live",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = StatusSuccess,
              )
            }
          }
        }
        IconButton(
          onClick = onRefresh,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("global_chat_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = "Muat ulang chat global",
            tint = TextPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
      },
    )

    // Flat contextual strip instead of a boxed card inside the chat stream
    Surface(
      color = BrandBlueSoft,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
        modifier = Modifier.padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Sm),
      ) {
        Icon(
          imageVector = Icons.Outlined.Forum,
          contentDescription = null,
          tint = BrandBlue,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = "Ruang diskusi komunitas UMKM · Ketik @ untuk mention atau lampirkan file.",
          style = MaterialTheme.typography.bodySmall,
          color = BrandBlue,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    HorizontalDivider(thickness = 1.dp, color = BorderSubtle)

    LazyColumn(
      state = listState,
      contentPadding = PaddingValues(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
      verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .testTag("global_chat_list"),
    ) {
      when {
        uiState.isLoading && uiState.messages.isEmpty() -> {
          item { LoadingSkeletonList(count = 4) }
        }
        uiState.errorMessage != null && uiState.messages.isEmpty() -> {
          item {
            ErrorBannerCard(
              message = uiState.errorMessage,
              onRetry = onRefresh,
            )
          }
        }
        uiState.messages.isEmpty() -> {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.Forum,
              title = "Belum ada obrolan global",
              description = "Mulai percakapan dengan pelaku UMKM atau penyedia mitra lainnya, sebut dengan @nama, atau bagikan file katalog",
              modifier = Modifier.testTag("global_chat_empty"),
            )
          }
        }
        else -> {
          items(
            items = uiState.messages,
            key = { it.message.id },
          ) { item ->
            val isMine = uiState.currentUserId != null && item.message.senderId == uiState.currentUserId
            val mentionsCurrentUser =
              uiState.currentUserId != null &&
                uiState.currentUserId in item.message.mentionedUserIds
            GlobalChatBubble(
              item = item,
              isMine = isMine,
              mentionsCurrentUser = mentionsCurrentUser,
              knownProfileNames = uiState.knownProfileNames,
            )
          }
        }
      }
    }

    AnimatedVisibility(
      visible = uiState.activeMentionQuery != null && uiState.filteredMentionCandidates.isNotEmpty(),
    ) {
      Surface(
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle),
        shape = RoundedCornerShape(topStart = DesignRadius.Sheet, topEnd = DesignRadius.Sheet),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("mention_suggestion_panel"),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Sm),
          ) {
            Text(
              text = "Sebut anggota (@mention)",
              style = MaterialTheme.typography.labelMedium,
              color = BrandBlue,
            )
            TextButton(
              onClick = onDismissMention,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("Tutup", color = TextMuted)
            }
          }
          HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 184.dp),
          ) {
            items(
              items = uiState.filteredMentionCandidates,
              key = { it.id },
            ) { profile ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
                modifier = Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clickable { onSelectMention(profile) }
                  .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md)
                  .testTag("mention_suggestion_${profile.id}"),
              ) {
                AvatarBadge(
                  name = profile.fullName,
                  sizeDp = 36,
                  imageUrl = profile.avatarUrl,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = profile.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  val subtitle = buildList {
                    add(AccountType.fromDb(profile.accountType).label)
                    profile.city?.takeIf { it.isNotBlank() }?.let { add(it) }
                  }.joinToString(" · ")
                  Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(
                  text = "@",
                  style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                  color = BrandBlue,
                )
              }
            }
          }
        }
      }
    }

    if (uiState.isUploadingFile || uiState.pendingUploadedFile != null) {
      Surface(
        color = BrandBlueSoft,
        border = BorderStroke(1.dp, BrandBlueBorder),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("global_chat_pending_attachment"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
          modifier = Modifier.padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Sm),
        ) {
          if (uiState.isUploadingFile) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = BrandBlue,
            )
            Text(
              text = "Mengunggah lampiran",
              style = MaterialTheme.typography.labelMedium,
              color = BrandBlue,
              modifier = Modifier.weight(1f),
            )
          } else {
            val file = uiState.pendingUploadedFile!!
            Icon(
              imageVector = fileIconForMime(file.mimeType, file.fileName),
              contentDescription = null,
              tint = BrandBlue,
              modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = file.fileName,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              val sizeText = Formatters.formatFileSize(file.sizeBytes)
              if (sizeText.isNotEmpty()) {
                Text(
                  text = "$sizeText · Siap dikirim",
                  style = MonoMetaStyle,
                  color = BrandBlue,
                )
              }
            }
            IconButton(
              onClick = onClearAttachment,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("global_chat_remove_attachment"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Hapus lampiran",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    Surface(
      color = SurfaceCard,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
        Row(
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignSpacing.Sm, vertical = DesignSpacing.Sm),
        ) {
          IconButton(
            onClick = { documentPicker.launch(arrayOf("*/*")) },
            enabled = !uiState.isUploadingFile && !uiState.isSending,
            modifier = Modifier
              .size(48.dp)
              .testTag("global_chat_attach_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.AttachFile,
              contentDescription = "Lampirkan file",
              tint = BrandBlue,
              modifier = Modifier.size(18.dp),
            )
          }

          IconButton(
            onClick = onTriggerMention,
            enabled = !uiState.isSending,
            modifier = Modifier
              .size(48.dp)
              .testTag("global_chat_mention_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.AlternateEmail,
              contentDescription = "Sebut anggota (@)",
              tint = BrandBlue,
              modifier = Modifier.size(18.dp),
            )
          }

          OutlinedTextField(
            value = uiState.messageInput,
            onValueChange = onMessageInputChange,
            placeholder = {
              Text(
                text = "Tulis pesan",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
              )
            },
            minLines = 1,
            maxLines = 4,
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
              .testTag("global_chat_input"),
          )

          FilledIconButton(
            onClick = onSendMessage,
            enabled = uiState.canSend,
            shape = RoundedCornerShape(DesignRadius.Control),
            colors = IconButtonDefaults.filledIconButtonColors(
              containerColor = BrandBlue,
              contentColor = SurfaceCard,
              disabledContainerColor = SurfaceElevated,
              disabledContentColor = TextMuted,
            ),
            modifier = Modifier
              .size(48.dp)
              .testTag("global_chat_send_button"),
          ) {
            if (uiState.isSending) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = SurfaceCard,
              )
            } else {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Kirim pesan global",
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GlobalChatBubble(
  item: GlobalChatMessageWithSender,
  isMine: Boolean,
  mentionsCurrentUser: Boolean,
  knownProfileNames: List<String>,
) {
  val msg = item.message
  val senderName = item.sender?.fullName?.takeIf { it.isNotBlank() } ?: "Anggota Mitraku"
  val timeText = Formatters.formatDateTime(msg.createdAt)
  val uriHandler = LocalUriHandler.current

  val bubbleShape = RoundedCornerShape(
    topStart = DesignRadius.Card,
    topEnd = DesignRadius.Card,
    bottomEnd = if (isMine) DesignSpacing.Xs else DesignRadius.Card,
    bottomStart = if (isMine) DesignRadius.Card else DesignSpacing.Xs,
  )

  val containerColor =
    when {
      isMine -> BrandBlue
      mentionsCurrentUser -> BrandBlueSoft
      else -> SurfaceCard
    }

  val borderStroke =
    when {
      isMine -> null
      mentionsCurrentUser -> BorderStroke(1.dp, BrandBlueBorder)
      else -> BorderStroke(1.dp, BorderSubtle)
    }

  val bodyColor = if (isMine) SurfaceCard else TextPrimary
  val mentionHighlightColor = if (isMine) SurfaceCard else BrandBlue

  Row(
    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
    verticalAlignment = Alignment.Bottom,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("global_chat_bubble_${msg.id}"),
  ) {
    if (!isMine) {
      AvatarBadge(
        name = senderName,
        sizeDp = 36,
        imageUrl = item.sender?.avatarUrl,
      )
      Spacer(modifier = Modifier.width(DesignSpacing.Sm))
    }

    Surface(
      shape = bubbleShape,
      color = containerColor,
      border = borderStroke,
      modifier = Modifier.widthIn(max = 296.dp),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
        modifier = Modifier.padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Md),
      ) {
        if (!isMine || mentionsCurrentUser) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
          ) {
            if (!isMine) {
              Text(
                text = senderName,
                style = MaterialTheme.typography.labelMedium,
                color = BrandBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
            }
            if (mentionsCurrentUser) {
              Surface(
                color = if (isMine) SurfaceCard.copy(alpha = 0.22f) else BrandBlue,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.testTag("global_chat_mentioned_badge_${msg.id}"),
              ) {
                Text(
                  text = "Anda disebut",
                  style = MaterialTheme.typography.labelSmall,
                  color = SurfaceCard,
                  modifier = Modifier.padding(horizontal = DesignSpacing.Sm, vertical = 2.dp),
                )
              }
            }
          }
        }

        val fileUrl = msg.fileUrl
        if (!fileUrl.isNullOrBlank()) {
          val isImage = isImageAttachment(msg.fileMimeType, msg.fileName, fileUrl)
          val fileName = msg.fileName?.takeIf { it.isNotBlank() } ?: "Lampiran file"
          val sizeLabel = Formatters.formatFileSize(msg.fileSizeBytes)

          if (isImage) {
            Column(
              verticalArrangement = Arrangement.spacedBy(DesignSpacing.Xs),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DesignRadius.Chip))
                .clickable {
                  runCatching { uriHandler.openUri(fileUrl) }
                },
            ) {
              AsyncImage(
                model = fileUrl,
                contentDescription = fileName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 120.dp, max = 188.dp)
                  .clip(RoundedCornerShape(DesignRadius.Chip))
                  .background(SurfaceElevated),
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = fileName,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isMine) SurfaceCard.copy(alpha = 0.88f) else TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                if (sizeLabel.isNotEmpty()) {
                  Spacer(modifier = Modifier.width(DesignSpacing.Sm))
                  Text(
                    text = sizeLabel,
                    style = MonoMetaStyle,
                    color = if (isMine) SurfaceCard.copy(alpha = 0.78f) else TextMuted,
                  )
                }
              }
            }
          } else {
            Surface(
              shape = RoundedCornerShape(DesignRadius.Chip),
              color = if (isMine) SurfaceCard.copy(alpha = 0.14f) else AppBackground,
              border = BorderStroke(
                width = 1.dp,
                color = if (isMine) SurfaceCard.copy(alpha = 0.24f) else BorderSubtle,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DesignRadius.Chip))
                .clickable {
                  runCatching { uriHandler.openUri(fileUrl) }
                },
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Sm),
              ) {
                Icon(
                  imageVector = fileIconForMime(msg.fileMimeType, fileName),
                  contentDescription = null,
                  tint = if (isMine) SurfaceCard else BrandBlue,
                  modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = fileName,
                    style = MaterialTheme.typography.labelMedium,
                    color = bodyColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = if (sizeLabel.isNotEmpty()) "$sizeLabel · Buka" else "Buka lampiran",
                    style = MonoMetaStyle,
                    color = if (isMine) SurfaceCard.copy(alpha = 0.78f) else TextMuted,
                  )
                }
                Icon(
                  imageVector = Icons.Outlined.OpenInNew,
                  contentDescription = "Buka lampiran",
                  tint = if (isMine) SurfaceCard else TextSecondary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }

        if (msg.content.isNotBlank()) {
          val ranges = MentionHelper.findMentionRanges(msg.content, knownProfileNames)
          val annotated = buildAnnotatedString {
            append(msg.content)
            ranges.forEach { range ->
              if (range.first >= 0 && range.last < msg.content.length) {
                addStyle(
                  style = SpanStyle(
                    color = mentionHighlightColor,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (isMine) TextDecoration.Underline else TextDecoration.None,
                  ),
                  start = range.first,
                  end = range.last + 1,
                )
              }
            }
          }
          Text(
            text = annotated,
            style = MaterialTheme.typography.bodyMedium,
            color = bodyColor,
          )
        }

        if (timeText.isNotEmpty()) {
          Text(
            text = timeText,
            style = MonoMetaStyle,
            color = if (isMine) SurfaceCard.copy(alpha = 0.78f) else TextMuted,
            modifier = Modifier.align(Alignment.End),
          )
        }
      }
    }
  }
}

private fun isImageAttachment(mimeType: String?, fileName: String?, url: String): Boolean {
  if (mimeType?.startsWith("image/", ignoreCase = true) == true) return true
  val candidate = (fileName ?: url).lowercase()
  return candidate.endsWith(".jpg") ||
    candidate.endsWith(".jpeg") ||
    candidate.endsWith(".png") ||
    candidate.endsWith(".webp") ||
    candidate.endsWith(".gif")
}

private fun fileIconForMime(mimeType: String?, fileName: String?): androidx.compose.ui.graphics.vector.ImageVector {
  val lowerName = fileName.orEmpty().lowercase()
  val lowerMime = mimeType.orEmpty().lowercase()
  return when {
    lowerMime.contains("pdf") || lowerName.endsWith(".pdf") -> Icons.Outlined.PictureAsPdf
    lowerMime.contains("text") ||
      lowerMime.contains("word") ||
      lowerMime.contains("document") ||
      lowerName.endsWith(".doc") ||
      lowerName.endsWith(".docx") ||
      lowerName.endsWith(".txt") -> Icons.Outlined.Description
    else -> Icons.Outlined.InsertDriveFile
  }
}
