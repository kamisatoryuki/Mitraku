package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.IndustryPreset
import com.example.data.model.OfferCategory
import com.example.data.model.PricingType
import com.example.data.model.ServiceMode
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.OfferCard
import com.example.ui.components.PartnershipOfferSearchCard
import com.example.ui.components.SeventMainTopBar
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ExploreUiState

@Composable
fun ExploreScreen(
  uiState: ExploreUiState,
  onOpenAiOverlay: () -> Unit,
  onClearAiSearch: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onIndustryQueryChange: (String) -> Unit,
  onSelectIndustryPreset: (IndustryPreset) -> Unit,
  onExecutePostgrestSearch: () -> Unit,
  onCityFilterChange: (String) -> Unit,
  onSelectCityChip: (String) -> Unit,
  onSelectCategory: (OfferCategory?) -> Unit,
  onSelectServiceMode: (ServiceMode?) -> Unit,
  onSelectPricingType: (PricingType?) -> Unit,
  onToggleOnlyFavorites: () -> Unit,
  onClearFilters: () -> Unit,
  onOfferClick: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val filtered = uiState.filteredOffers

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(AppBackground),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      SeventMainTopBar(
        title = "Jelajah Mitra",
        actions = {
          IconButton(
            onClick = onRefresh,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("explore_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Refresh,
              contentDescription = "Muat ulang penawaran",
              tint = TextPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        },
      )

      LazyColumn(
        contentPadding = PaddingValues(start = DesignSpacing.Lg, end = DesignSpacing.Lg, top = DesignSpacing.Md, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
        modifier = Modifier.fillMaxSize(),
      ) {
        uiState.activeAiPlan?.let { plan ->
          item {
            Surface(
              shape = RoundedCornerShape(DesignRadius.Control),
              color = BrandBlueSoft,
              border = BorderStroke(1.dp, BrandBlueBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
                modifier = Modifier.padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Md),
              ) {
                Icon(
                  imageVector = Icons.Outlined.ManageSearch,
                  contentDescription = null,
                  tint = BrandBlue,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = plan.explanation,
                  style = MaterialTheme.typography.bodySmall,
                  color = TextPrimary,
                  modifier = Modifier.weight(1f),
                )
                TextButton(
                  onClick = onOpenAiOverlay,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Text("Ubah", color = BrandBlue)
                }
                TextButton(
                  onClick = onClearAiSearch,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("explore_ai_reset"),
                ) {
                  Text("Reset", color = BrandBlue)
                }
              }
            }
          }
        }

        item {
          PartnershipOfferSearchCard(
            searchQuery = uiState.searchQuery,
            industryQuery = uiState.industryQuery,
            selectedCategory = uiState.selectedCategory,
            selectedIndustryId = uiState.selectedIndustryId,
            isSearching = uiState.isPostgrestSearching,
            searchError = uiState.postgrestSearchError,
            resultCount = filtered.size,
            hasActiveFilters = uiState.hasActiveFilters,
            onSearchQueryChange = onSearchQueryChange,
            onIndustryQueryChange = onIndustryQueryChange,
            onSelectCategory = onSelectCategory,
            onSelectIndustryPreset = onSelectIndustryPreset,
            onExecuteSearch = onExecutePostgrestSearch,
            onResetSearch = onClearFilters,
          )
        }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
            OutlinedTextField(
              value = uiState.cityFilter,
              onValueChange = onCityFilterChange,
              placeholder = {
                Text(
                  text = "Filter kota atau provinsi (mis. Semarang)",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextMuted,
                )
              },
              singleLine = true,
              leadingIcon = {
                Icon(
                  imageVector = Icons.Outlined.LocationOn,
                  contentDescription = null,
                  tint = TextMuted,
                  modifier = Modifier.size(18.dp),
                )
              },
              trailingIcon = {
                if (uiState.cityFilter.isNotEmpty()) {
                  IconButton(
                    onClick = { onCityFilterChange("") },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Close,
                      contentDescription = "Hapus filter kota",
                      tint = TextMuted,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              },
              shape = RoundedCornerShape(DesignRadius.Control),
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceCard,
                unfocusedContainerColor = SurfaceCard,
                focusedBorderColor = BrandBlue,
                unfocusedBorderColor = BorderStrong,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("explore_city_input"),
            )

            if (uiState.quickCityChips.isNotEmpty()) {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
                items(uiState.quickCityChips) { city ->
                  val selected = uiState.cityFilter.equals(city, ignoreCase = true)
                  FilterChip(
                    selected = selected,
                    onClick = { onSelectCityChip(city) },
                    label = { Text(city) },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    },
                    shape = RoundedCornerShape(DesignRadius.Chip),
                    border = FilterChipDefaults.filterChipBorder(
                      enabled = true,
                      selected = selected,
                      borderColor = BorderSubtle,
                      selectedBorderColor = BrandBlueBorder,
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = BrandBlueSoft,
                      selectedLabelColor = BrandBlue,
                      selectedLeadingIconColor = BrandBlue,
                      containerColor = SurfaceCard,
                      labelColor = TextSecondary,
                      iconColor = TextMuted,
                    ),
                    modifier = Modifier.testTag("filter_city_$city"),
                  )
                }
              }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
              item {
                FilterChip(
                  selected = uiState.onlyFavorites,
                  onClick = onToggleOnlyFavorites,
                  label = { Text("Tersimpan") },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Outlined.BookmarkBorder,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                  },
                  shape = RoundedCornerShape(DesignRadius.Chip),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = uiState.onlyFavorites,
                    borderColor = BorderSubtle,
                    selectedBorderColor = BrandBlueBorder,
                  ),
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BrandBlueSoft,
                    selectedLabelColor = BrandBlue,
                    selectedLeadingIconColor = BrandBlue,
                    containerColor = SurfaceCard,
                    labelColor = TextSecondary,
                    iconColor = TextMuted,
                  ),
                  modifier = Modifier.testTag("filter_favorites"),
                )
              }
              items(ServiceMode.entries) { mode ->
                val selected = uiState.selectedServiceMode == mode
                FilterChip(
                  selected = selected,
                  onClick = { onSelectServiceMode(mode) },
                  label = { Text(mode.label) },
                  shape = RoundedCornerShape(DesignRadius.Chip),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = BorderSubtle,
                    selectedBorderColor = BrandBlueBorder,
                  ),
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BrandBlueSoft,
                    selectedLabelColor = BrandBlue,
                    containerColor = SurfaceCard,
                    labelColor = TextSecondary,
                  ),
                  modifier = Modifier.testTag("filter_mode_${mode.dbValue}"),
                )
              }
              items(PricingType.entries) { pricing ->
                val selected = uiState.selectedPricingType == pricing
                FilterChip(
                  selected = selected,
                  onClick = { onSelectPricingType(pricing) },
                  label = { Text(pricing.label) },
                  shape = RoundedCornerShape(DesignRadius.Chip),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = BorderSubtle,
                    selectedBorderColor = BrandBlueBorder,
                  ),
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BrandBlueSoft,
                    selectedLabelColor = BrandBlue,
                    containerColor = SurfaceCard,
                    labelColor = TextSecondary,
                  ),
                  modifier = Modifier.testTag("filter_pricing_${pricing.dbValue}"),
                )
              }
            }

            if (uiState.hasActiveFilters) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "${filtered.size} penawaran ditemukan",
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontFeatureSettings = "tnum",
                  ),
                  color = TextMuted,
                )
                Text(
                  text = "Hapus filter",
                  style = MaterialTheme.typography.labelMedium,
                  color = BrandBlue,
                  modifier = Modifier
                    .clickable(onClick = onClearFilters)
                    .padding(vertical = DesignSpacing.Xs)
                    .testTag("clear_filters_inline"),
                )
              }
            }
          }
        }

        when {
          (uiState.isLoading && uiState.offers.isEmpty()) ||
            (uiState.isPostgrestSearching && filtered.isEmpty()) -> {
            item { LoadingSkeletonList(count = 4) }
          }
          uiState.errorMessage != null && uiState.offers.isEmpty() -> {
            item {
              ErrorBannerCard(
                message = uiState.errorMessage,
                onRetry = onRefresh,
              )
            }
          }
          filtered.isEmpty() -> {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.SearchOff,
                title = "Belum ada penawaran di sini",
                description =
                  if (uiState.hasActiveFilters) {
                    "Ubah kata kunci atau hapus sebagian filter untuk melihat penawaran lain"
                  } else {
                    "Belum ada penawaran mitra yang aktif saat ini"
                  },
                actionLabel = if (uiState.hasActiveFilters) "Hapus filter" else "Muat ulang",
                onAction = if (uiState.hasActiveFilters) onClearFilters else onRefresh,
              )
            }
          }
          else -> {
            items(
              items = filtered,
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
}
