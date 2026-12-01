package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.repository.AI_MODEL_NAME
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
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ExploreUiState

private val AI_OVERLAY_SAMPLE_PROMPTS = listOf(
  "Promosi gratis di Semarang",
  "Kemasan UMKM bisa negosiasi",
  "Distribusi online max 500rb",
  "Produksi makanan di Bandung",
)

@Composable
fun AiSearchFullScreenOverlay(
  uiState: ExploreUiState,
  onNlQueryChange: (String) -> Unit,
  onRunAiSearch: (String?) -> Unit,
  onClearAiSearch: () -> Unit,
  onApplyAndClose: () -> Unit,
  onOfferClick: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val focusManager = LocalFocusManager.current
  var showSqlPreview by remember { mutableStateOf(false) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      decorFitsSystemWindows = false,
    ),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(AppBackground)
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
        .testTag("ai_fullscreen_overlay"),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Surface(
          color = SurfaceCard,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(DesignRadius.Control))
                    .background(BrandBlueSoft)
                    .border(1.dp, BrandBlueBorder, RoundedCornerShape(DesignRadius.Control)),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.ManageSearch,
                    contentDescription = null,
                    tint = BrandBlue,
                    modifier = Modifier.size(20.dp),
                  )
                }
                Spacer(modifier = Modifier.width(DesignSpacing.Md))
                Column {
                  Text(
                    text = "Pencarian Cerdas Mitraku",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                  )
                  Text(
                    text = AI_MODEL_NAME,
                    style = MonoMetaStyle,
                    color = TextMuted,
                  )
                }
              }

              Row(verticalAlignment = Alignment.CenterVertically) {
                if (uiState.activeAiPlan != null) {
                  TextButton(
                    onClick = onClearAiSearch,
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("explore_ai_reset"),
                  ) {
                    Text("Reset", color = BrandBlue)
                  }
                }
                IconButton(
                  onClick = onDismiss,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ai_overlay_close"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Tutup layar pencarian cerdas",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
            HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
          }
        }

        // Flat top prompt sheet without wrapping everything inside nested cards
        Surface(
          color = SurfaceCard,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
            modifier = Modifier.padding(DesignSpacing.Lg),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Xs)) {
              Text(
                text = "Tuliskan kebutuhan kemitraan",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
              )
              Text(
                text = "Sebutkan kategori, kota, mode layanan, atau batas anggaran dalam kalimat biasa.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }

            OutlinedTextField(
              value = uiState.nlQueryInput,
              onValueChange = onNlQueryChange,
              placeholder = {
                Text(
                  text = "Contoh: mitra kemasan ramah lingkungan di Semarang di bawah 500rb",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextMuted,
                )
              },
              minLines = 2,
              maxLines = 4,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions = KeyboardActions(
                onSearch = {
                  focusManager.clearFocus()
                  onRunAiSearch(null)
                },
              ),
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
                .fillMaxWidth()
                .testTag("explore_ai_nl_input"),
            )

            Button(
              onClick = {
                focusManager.clearFocus()
                onRunAiSearch(null)
              },
              enabled = !uiState.isAiSearching,
              shape = RoundedCornerShape(DesignRadius.Control),
              colors = ButtonDefaults.buttonColors(
                containerColor = BrandBlue,
                contentColor = SurfaceCard,
                disabledContainerColor = SurfaceElevated,
                disabledContentColor = TextMuted,
              ),
              contentPadding = PaddingValues(horizontal = DesignSpacing.Xl, vertical = DesignSpacing.Md),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("explore_ai_search_button"),
            ) {
              if (uiState.isAiSearching) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  strokeWidth = 2.dp,
                  color = SurfaceCard,
                )
                Spacer(modifier = Modifier.width(DesignSpacing.Sm))
                Text("Menganalisis permintaan", style = MaterialTheme.typography.labelLarge)
              } else {
                Icon(
                  imageVector = Icons.Outlined.ManageSearch,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(DesignSpacing.Sm))
                Text("Cari mitra", style = MaterialTheme.typography.labelLarge)
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
              Text(
                text = "Contoh cepat",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
              )
              LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
                items(AI_OVERLAY_SAMPLE_PROMPTS) { example ->
                  AssistChip(
                    onClick = {
                      focusManager.clearFocus()
                      onRunAiSearch(example)
                    },
                    label = {
                      Text(
                        text = example,
                        style = MaterialTheme.typography.labelMedium,
                      )
                    },
                    shape = RoundedCornerShape(DesignRadius.Chip),
                    border = BorderStroke(1.dp, BorderSubtle),
                    colors = AssistChipDefaults.assistChipColors(
                      containerColor = AppBackground,
                      labelColor = TextPrimary,
                    ),
                  )
                }
              }
            }

            if (uiState.aiSearchError != null) {
              ErrorBannerCard(message = uiState.aiSearchError)
            }
          }
        }
        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)

        LazyColumn(
          contentPadding = PaddingValues(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Lg),
          verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        ) {
          uiState.activeAiPlan?.let { plan ->
            item {
              Surface(
                shape = RoundedCornerShape(DesignRadius.Card),
                color = BrandBlueSoft,
                border = BorderStroke(1.dp, BrandBlueBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
                  modifier = Modifier.padding(DesignSpacing.Lg),
                ) {
                  Text(
                    text = plan.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                  )
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .clickable { showSqlPreview = !showSqlPreview },
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Code,
                      contentDescription = null,
                      tint = BrandBlue,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(DesignSpacing.Sm))
                    Text(
                      text = if (showSqlPreview) "Sembunyikan kueri SQL" else "Lihat kueri SQL",
                      style = MaterialTheme.typography.labelMedium,
                      color = BrandBlue,
                    )
                  }
                  if (showSqlPreview) {
                    Surface(
                      shape = RoundedCornerShape(DesignRadius.Chip),
                      color = SurfaceCard,
                      border = BorderStroke(1.dp, BorderSubtle),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Text(
                        text = plan.sqlQueryPreview,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = TextPrimary,
                        modifier = Modifier.padding(DesignSpacing.Md),
                      )
                    }
                  }
                }
              }
            }

            val aiResults = uiState.aiOffersResult.orEmpty()
            item {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "${aiResults.size} penawaran cocok",
                  style = MaterialTheme.typography.titleSmall.copy(
                    fontFeatureSettings = "tnum",
                  ),
                  color = TextPrimary,
                )
                TextButton(
                  onClick = onApplyAndClose,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ai_overlay_apply"),
                ) {
                  Text("Tampilkan di Jelajah", color = BrandBlue)
                }
              }
            }

            if (aiResults.isEmpty()) {
              item {
                EmptyStateCard(
                  icon = Icons.Outlined.SearchOff,
                  title = "Belum ada yang cocok",
                  description = "Ubah kalimat pencarian atau longgarkan lokasi maupun batas anggaran.",
                  actionLabel = "Reset pencarian",
                  onAction = onClearAiSearch,
                )
              }
            } else {
              items(
                items = aiResults,
                key = { it.offer.id },
              ) { item ->
                OfferCard(
                  item = item,
                  onClick = {
                    onDismiss()
                    onOfferClick(item.offer.id)
                  },
                  onToggleFavorite = { onToggleFavorite(item.offer.id) },
                )
              }
            }
          }
        }
      }
    }
  }
}
