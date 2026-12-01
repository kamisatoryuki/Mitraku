package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.Formatters
import com.example.data.model.OfferCategory
import com.example.ui.components.AiAssistButton
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LabeledTextField
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.SeventBackTopBar
import com.example.ui.components.SeventPrimaryButton
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.MonoPriceStyle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SubmitRequestUiState

@Composable
fun SubmitRequestScreen(
  uiState: SubmitRequestUiState,
  onBack: () -> Unit,
  onSelectBusiness: (String) -> Unit,
  onCreateBusinessClick: () -> Unit,
  onGenerateDraftWithAi: (extraNotes: String, onStreamingText: (String) -> Unit) -> Unit,
  onSubmit: (message: String) -> Unit,
  onRetry: () -> Unit,
) {
  var message by rememberSaveable { mutableStateOf("") }
  val focusManager = LocalFocusManager.current

  Scaffold(
    containerColor = AppBackground,
    topBar = {
      SeventBackTopBar(
        title = "Ajukan Kerja Sama",
        onBack = onBack,
      )
    },
    bottomBar = {
      if (uiState.myActiveBusinesses.isNotEmpty() && uiState.offerDetail != null) {
        Surface(color = SurfaceCard) {
          Column {
            HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
            ) {
              SeventPrimaryButton(
                text = if (uiState.isSubmitting) "Mengirim" else "Kirim pengajuan",
                onClick = {
                  focusManager.clearFocus()
                  onSubmit(message)
                },
                isLoading = uiState.isSubmitting,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
                testTag = "submit_request_button",
              )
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
        uiState.isLoading -> {
          LoadingSkeletonList(count = 2)
        }
        uiState.errorMessage != null && uiState.offerDetail == null -> {
          ErrorBannerCard(
            message = uiState.errorMessage,
            onRetry = onRetry,
          )
        }
        else -> {
          if (uiState.errorMessage != null) {
            ErrorBannerCard(message = uiState.errorMessage)
          }

          uiState.offerDetail?.let { detail ->
            val offer = detail.offer
            Surface(
              shape = RoundedCornerShape(DesignRadius.Card),
              color = SurfaceCard,
              border = BorderStroke(1.dp, BorderSubtle),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
                Text(
                  text = "Penawaran tujuan",
                  style = MaterialTheme.typography.labelMedium,
                  color = TextMuted,
                )
                Spacer(modifier = Modifier.height(DesignSpacing.Sm))
                CategoryPill(category = OfferCategory.fromDb(offer.category))
                Spacer(modifier = Modifier.height(DesignSpacing.Sm))
                Text(
                  text = offer.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(DesignSpacing.Xs))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = "Oleh ${detail.provider?.fullName ?: "Penyedia Mitra"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                  )
                  Text(
                    text = Formatters.formatOfferPrice(offer),
                    style = MonoPriceStyle,
                    color = BrandBlue,
                  )
                }
              }
            }
          }

          if (uiState.myActiveBusinesses.isEmpty()) {
            EmptyStateCard(
              icon = Icons.Outlined.Storefront,
              title = "Buat profil usaha terlebih dahulu",
              description =
                "Penyedia penawaran perlu melihat profil UMKM Anda sebelum menyetujui kerja sama",
              actionLabel = "Tambah profil usaha",
              onAction = onCreateBusinessClick,
            )
          } else {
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
                  Text(
                    text = "Pilih usaha Anda",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                  )
                  Text(
                    text = "+ Tambah usaha",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandBlue,
                    modifier = Modifier
                      .clickable(onClick = onCreateBusinessClick)
                      .padding(vertical = DesignSpacing.Xs),
                  )
                }

                uiState.myActiveBusinesses.forEach { biz ->
                  val selected = uiState.selectedBusinessId == biz.id
                  Surface(
                    shape = RoundedCornerShape(DesignRadius.Control),
                    color = if (selected) BrandBlueSoft else AppBackground,
                    border = BorderStroke(1.dp, if (selected) BrandBlueBorder else BorderSubtle),
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(DesignRadius.Control))
                      .clickable { onSelectBusiness(biz.id) }
                      .testTag("select_business_${biz.id}"),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier.padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Md),
                    ) {
                      RadioButton(
                        selected = selected,
                        onClick = { onSelectBusiness(biz.id) },
                        colors = RadioButtonDefaults.colors(selectedColor = BrandBlue),
                      )
                      Column(modifier = Modifier.padding(start = DesignSpacing.Sm)) {
                        Text(
                          text = biz.name,
                          style = MaterialTheme.typography.titleSmall,
                          color = TextPrimary,
                        )
                        Text(
                          text = "${biz.category} · ${Formatters.formatLocation(biz.city, biz.province)}",
                          style = MaterialTheme.typography.bodySmall,
                          color = TextMuted,
                        )
                      }
                    }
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
              Column(
                verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
                modifier = Modifier.padding(DesignSpacing.Lg),
              ) {
                LabeledTextField(
                  label = "Pesan pengajuan",
                  value = message,
                  onValueChange = { if (it.length <= 1500) message = it },
                  placeholder = "Ceritakan kebutuhan dan rencana kerja sama Anda",
                  helperText = "${message.length}/1500 karakter",
                  singleLine = false,
                  minLines = 4,
                  maxLines = 8,
                  testTag = "request_message_input",
                )

                AiAssistButton(
                  text =
                    if (uiState.isGeneratingDraft) "Menyusun draf"
                    else "Buat draf pesan dengan AI",
                  isLoading = uiState.isGeneratingDraft,
                  onClick = {
                    focusManager.clearFocus()
                    onGenerateDraftWithAi(message) { streamed ->
                      message = streamed
                    }
                  },
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "request_ai_draft_button",
                )

                if (uiState.aiDraftError != null) {
                  ErrorBannerCard(message = uiState.aiDraftError)
                }
              }
            }
          }
        }
      }
    }
  }
}
