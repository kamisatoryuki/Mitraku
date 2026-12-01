package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Formatters
import com.example.data.model.OfferCategory
import com.example.data.model.ProfileDto
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.OfferCard
import com.example.ui.components.SeventPrimaryButton
import com.example.ui.components.SeventSecondaryButton
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TabularFigureStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ExploreUiState

@Composable
fun HomeScreen(
  profile: ProfileDto?,
  exploreState: ExploreUiState,
  onSearchClick: () -> Unit,
  onCategoryClick: (OfferCategory) -> Unit,
  onCreateOfferClick: () -> Unit,
  onCreateBusinessClick: () -> Unit,
  onOfferClick: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onSeeAllOffers: () -> Unit,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val displayName = profile?.fullName?.takeIf { it.isNotBlank() } ?: "Rekan UMKM"
  val hasLocation = !profile?.city.isNullOrBlank() || !profile?.province.isNullOrBlank()
  val cityText = Formatters.formatLocation(profile?.city, profile?.province)

  val activeOfferCount = exploreState.offers.size
  val savedOfferCount = exploreState.offers.count { it.isFavorite }
  val activeCityCount = exploreState.offers
    .mapNotNull { it.offer.city?.trim()?.takeIf { city -> city.isNotEmpty() }?.lowercase() }
    .distinct()
    .size

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBackground),
  ) {
    // Clean white header band anchored by Mitraku Blue accent
    Surface(
      color = SurfaceCard,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
        modifier = Modifier
          .statusBarsPadding()
          .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Surface(
            shape = RoundedCornerShape(DesignRadius.Control),
            color = BrandBlueSoft,
            border = BorderStroke(1.dp, BrandBlueBorder),
            modifier = Modifier.size(42.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.sevent_logo),
              contentDescription = "Logo Mitraku",
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Mitraku",
              style = MaterialTheme.typography.headlineSmall,
              color = TextPrimary,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(6.dp)
                  .clip(CircleShape)
                  .background(StatusSuccess),
              )
              Text(
                text = if (hasLocation) "$displayName · $cityText" else displayName,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(DesignRadius.Control),
          color = AppBackground,
          border = BorderStroke(1.dp, BorderSubtle),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(DesignRadius.Control))
            .clickable(onClick = onSearchClick)
            .testTag("home_search_bar"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
          ) {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = "Cari",
              tint = BrandBlue,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(DesignSpacing.Md))
            Text(
              text = "Cari mitra atau layanan",
              style = MaterialTheme.typography.bodyMedium,
              color = TextMuted,
            )
          }
        }
      }
    }
    HorizontalDivider(thickness = 1.dp, color = BorderSubtle)

    LazyColumn(
      contentPadding = PaddingValues(start = DesignSpacing.Lg, end = DesignSpacing.Lg, top = DesignSpacing.Lg, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(DesignSpacing.Lg),
      modifier = Modifier.fillMaxSize(),
    ) {
      // Single unified summary ledger strip (avoids 3 repetitive identical metric cards)
      item {
        Surface(
          shape = RoundedCornerShape(DesignRadius.Card),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BorderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Min),
          ) {
            HomeLedgerMetric(
              label = "Penawaran",
              value = activeOfferCount.toString(),
              highlighted = true,
              modifier = Modifier.weight(1f),
            )
            VerticalDivider(thickness = 1.dp, color = BorderSubtle, modifier = Modifier.fillMaxHeight())
            HomeLedgerMetric(
              label = "Kota aktif",
              value = activeCityCount.toString(),
              highlighted = false,
              modifier = Modifier.weight(1f),
            )
            VerticalDivider(thickness = 1.dp, color = BorderSubtle, modifier = Modifier.fillMaxHeight())
            HomeLedgerMetric(
              label = "Tersimpan",
              value = savedOfferCount.toString(),
              highlighted = false,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Category filter strip directly on background
      item {
        Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
          Text(
            text = "Kategori kebutuhan",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
            items(OfferCategory.entries) { category ->
              Surface(
                shape = RoundedCornerShape(DesignRadius.Chip),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                  .clip(RoundedCornerShape(DesignRadius.Chip))
                  .clickable { onCategoryClick(category) }
                  .testTag("home_category_${category.dbValue}"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Md),
                ) {
                  Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = null,
                    tint = BrandBlue,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(DesignSpacing.Sm))
                  Text(
                    text = category.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                  )
                }
              }
            }
          }
        }
      }

      // Left-accented blue provider action strip
      item {
        Surface(
          shape = RoundedCornerShape(DesignRadius.Card),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BrandBlueBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
              modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(BrandBlue),
            )
            Column(modifier = Modifier.weight(1f).padding(DesignSpacing.Lg)) {
              Text(
                text = "Untuk penyedia & pemilik usaha",
                style = MaterialTheme.typography.labelMedium,
                color = BrandBlue,
              )
              Spacer(modifier = Modifier.height(DesignSpacing.Xs))
              Text(
                text = "Punya layanan atau ruang promosi untuk UMKM?",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
              Spacer(modifier = Modifier.height(DesignSpacing.Xs))
              Text(
                text = "Pasang penawaran agar pemilik UMKM bisa langsung mengajukan kerja sama.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
              Spacer(modifier = Modifier.height(DesignSpacing.Md))
              Row(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
                SeventPrimaryButton(
                  text = "Pasang penawaran",
                  onClick = onCreateOfferClick,
                  testTag = "home_create_offer_button",
                )
                SeventSecondaryButton(
                  text = "Profil usaha",
                  onClick = onCreateBusinessClick,
                  testTag = "home_create_business_button",
                )
              }
            }
          }
        }
      }

      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Peluang kemitraan",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          TextButton(
            onClick = onSeeAllOffers,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("home_see_all_button"),
          ) {
            Text(
              text = "Lihat semua",
              style = MaterialTheme.typography.labelLarge,
              color = BrandBlue,
            )
          }
        }
      }

      when {
        exploreState.isLoading && exploreState.offers.isEmpty() -> {
          item {
            LoadingSkeletonList(count = 3)
          }
        }
        exploreState.errorMessage != null && exploreState.offers.isEmpty() -> {
          item {
            ErrorBannerCard(
              message = exploreState.errorMessage,
              onRetry = onRetry,
            )
          }
        }
        exploreState.offers.isEmpty() -> {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.Storefront,
              title = "Belum ada penawaran aktif",
              description =
                "Jadilah penyedia mitra pertama yang mempublikasikan penawaran kerja sama untuk UMKM",
              actionLabel = "Buat penawaran pertama",
              onAction = onCreateOfferClick,
            )
          }
        }
        else -> {
          items(
            items = exploreState.offers.take(8),
            key = { it.offer.id },
          ) { item ->
            OfferCard(
              item = item,
              onClick = { onOfferClick(item.offer.id) },
              onToggleFavorite = { onToggleFavorite(item.offer.id) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HomeLedgerMetric(
  label: String,
  value: String,
  highlighted: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    verticalArrangement = Arrangement.spacedBy(DesignSpacing.Xs),
    modifier = modifier.padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Md),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = TextMuted,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = value,
      style = TabularFigureStyle,
      color = if (highlighted) BrandBlue else TextPrimary,
    )
  }
}
