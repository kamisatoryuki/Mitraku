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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Formatters
import com.example.data.model.OfferCategory
import com.example.data.model.ServiceMode
import com.example.ui.components.AvatarBadge
import com.example.ui.components.CategoryPill
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.InfoBannerCard
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.SeventBackTopBar
import com.example.ui.components.SeventPrimaryButton
import com.example.ui.components.SeventSecondaryButton
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.MonoPriceStyle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.OfferDetailUiState

@Composable
fun OfferDetailScreen(
  uiState: OfferDetailUiState,
  onBack: () -> Unit,
  onRetry: () -> Unit,
  onToggleFavorite: () -> Unit,
  onApplyPartnership: (String) -> Unit,
  onEditOffer: (String) -> Unit,
) {
  val item = uiState.item
  val isOwner = item != null && item.offer.ownerId == uiState.currentUserId

  Scaffold(
    containerColor = AppBackground,
    topBar = {
      SeventBackTopBar(
        title = "Detail Penawaran",
        onBack = onBack,
        actions = {
          if (item != null && !isOwner) {
            IconButton(
              onClick = onToggleFavorite,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("offer_detail_favorite"),
            ) {
              Icon(
                imageVector =
                  if (item.isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription =
                  if (item.isFavorite) "Hapus dari tersimpan" else "Simpan penawaran",
                tint = if (item.isFavorite) BrandBlue else TextPrimary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        },
      )
    },
    bottomBar = {
      if (item != null) {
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
                isOwner -> {
                  Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
                    Text(
                      text = "Penawaran ini milik Anda",
                      style = MaterialTheme.typography.bodyMedium,
                      color = TextMuted,
                    )
                    SeventSecondaryButton(
                      text = "Edit penawaran",
                      onClick = { onEditOffer(item.offer.id) },
                      modifier = Modifier.fillMaxWidth(),
                      testTag = "offer_detail_edit_button",
                    )
                  }
                }
                !item.offer.isActive -> {
                  InfoBannerCard(
                    message = "Penawaran ini sedang tidak aktif dan tidak menerima pengajuan baru.",
                  )
                }
                else -> {
                  SeventPrimaryButton(
                    text = "Ajukan kerja sama",
                    onClick = { onApplyPartnership(item.offer.id) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "offer_detail_apply_button",
                  )
                }
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState()),
    ) {
      when {
        uiState.isLoading -> {
          Box(modifier = Modifier.padding(DesignSpacing.Lg)) {
            LoadingSkeletonList(count = 2)
          }
        }
        uiState.errorMessage != null -> {
          Box(modifier = Modifier.padding(DesignSpacing.Lg)) {
            ErrorBannerCard(
              message = uiState.errorMessage,
              onRetry = onRetry,
            )
          }
        }
        item != null -> {
          val offer = item.offer
          val category = OfferCategory.fromDb(offer.category)
          val mode = ServiceMode.fromDb(offer.serviceMode)
          val provider = item.provider

          if (!offer.imageUrl.isNullOrBlank()) {
            AsyncImage(
              model = offer.imageUrl,
              contentDescription = offer.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(SurfaceElevated),
            )
            HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
          }

          // Primary summary section on crisp white sheet
          Surface(
            color = SurfaceCard,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column {
              Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  CategoryPill(category = category)
                  if (!offer.isActive) {
                    Surface(
                      shape = RoundedCornerShape(DesignRadius.Chip),
                      color = SurfaceElevated,
                    ) {
                      Text(
                        text = "Nonaktif",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = DesignSpacing.Sm, vertical = DesignSpacing.Xs),
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(DesignSpacing.Md))

                Text(
                  text = offer.title,
                  style = MaterialTheme.typography.headlineSmall,
                  color = TextPrimary,
                )

                Spacer(modifier = Modifier.height(DesignSpacing.Sm))

                Text(
                  text = Formatters.formatOfferPrice(offer),
                  style = MonoPriceStyle,
                  color = BrandBlue,
                )
              }
              HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
            }
          }

          Spacer(modifier = Modifier.height(DesignSpacing.Md))

          // Structured specification table (clean key-value rows separated by hairlines)
          Surface(
            shape = RoundedCornerShape(DesignRadius.Card),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DesignSpacing.Lg),
          ) {
            Column {
              DetailMetaRow(
                icon = Icons.Outlined.Payments,
                label = "Biaya / skema",
                value = Formatters.formatOfferPrice(offer),
                highlightValue = true,
              )
              HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
              DetailMetaRow(
                icon = Icons.Outlined.LocationOn,
                label = "Lokasi & jangkauan",
                value = buildString {
                  append(Formatters.formatLocation(offer.city, offer.province))
                  if (!offer.serviceArea.isNullOrBlank()) {
                    append(" (${offer.serviceArea})")
                  }
                },
              )
              HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
              DetailMetaRow(
                icon = Icons.Outlined.Public,
                label = "Mode layanan",
                value = mode.label,
              )
            }
          }

          Spacer(modifier = Modifier.height(DesignSpacing.Md))

          Surface(
            shape = RoundedCornerShape(DesignRadius.Card),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DesignSpacing.Lg),
          ) {
            Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
              Text(
                text = "Penyedia penawaran",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
              )
              Spacer(modifier = Modifier.height(DesignSpacing.Md))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
              ) {
                val providerName = provider?.fullName ?: "Penyedia Mitra"
                AvatarBadge(
                  name = providerName,
                  sizeDp = 44,
                  imageUrl = provider?.avatarUrl,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = providerName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                  )
                  val providerLoc = Formatters.formatLocation(provider?.city, provider?.province)
                  Text(
                    text = providerLoc,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                  )
                }
              }
              if (!provider?.bio.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(DesignSpacing.Md))
                Text(
                  text = provider!!.bio!!,
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(DesignSpacing.Md))

          Surface(
            shape = RoundedCornerShape(DesignRadius.Card),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DesignSpacing.Lg),
          ) {
            Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
              Text(
                text = "Deskripsi penawaran",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
              )
              Spacer(modifier = Modifier.height(DesignSpacing.Sm))
              Text(
                text = offer.description,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
              )
            }
          }

          Spacer(modifier = Modifier.height(DesignSpacing.Lg))
        }
      }
    }
  }
}

@Composable
private fun DetailMetaRow(
  icon: ImageVector,
  label: String,
  value: String,
  highlightValue: Boolean = false,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (highlightValue) BrandBlue else TextMuted,
      modifier = Modifier.size(18.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = TextMuted,
      )
      Text(
        text = value,
        style = if (highlightValue) MonoPriceStyle else MaterialTheme.typography.bodyMedium,
        color = if (highlightValue) BrandBlue else TextPrimary,
      )
    }
  }
}
