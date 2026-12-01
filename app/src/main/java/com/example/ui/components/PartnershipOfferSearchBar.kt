package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DesignServices
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.model.IndustryPreset
import com.example.data.model.OfferCategory
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun industryIcon(preset: IndustryPreset): ImageVector = when (preset) {
  IndustryPreset.CULINARY -> Icons.Outlined.Restaurant
  IndustryPreset.COFFEE -> Icons.Outlined.LocalCafe
  IndustryPreset.FASHION -> Icons.Outlined.Checkroom
  IndustryPreset.CRAFT -> Icons.Outlined.Handyman
  IndustryPreset.BEAUTY -> Icons.Outlined.Spa
  IndustryPreset.RETAIL -> Icons.Outlined.Store
  IndustryPreset.AGRIBUSINESS -> Icons.Outlined.Agriculture
  IndustryPreset.SERVICES -> Icons.Outlined.DesignServices
}

@Composable
fun PartnershipOfferSearchCard(
  searchQuery: String,
  industryQuery: String,
  selectedCategory: OfferCategory?,
  selectedIndustryId: String?,
  isSearching: Boolean,
  searchError: String?,
  resultCount: Int,
  hasActiveFilters: Boolean,
  onSearchQueryChange: (String) -> Unit,
  onIndustryQueryChange: (String) -> Unit,
  onSelectCategory: (OfferCategory?) -> Unit,
  onSelectIndustryPreset: (IndustryPreset) -> Unit,
  onExecuteSearch: () -> Unit,
  onResetSearch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current

  Surface(
    shape = RoundedCornerShape(DesignRadius.Card),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = modifier
      .fillMaxWidth()
      .testTag("partnership_offer_search_card"),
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
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Cari penawaran kemitraan",
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
          )
          Text(
            text = "Saring menurut kategori layanan atau sektor usaha",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
          )
        }

        if (hasActiveFilters) {
          TextButton(
            onClick = {
              focusManager.clearFocus()
              onResetSearch()
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("partnership_search_reset"),
          ) {
            Text(
              text = "Reset",
              style = MaterialTheme.typography.labelLarge,
              color = BrandBlue,
            )
          }
        }
      }

      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = {
          Text(
            text = "Kata kunci layanan",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
          )
        },
        singleLine = true,
        leadingIcon = {
          Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp),
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchQueryChange("") },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("partnership_search_query_clear"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Hapus kata kunci",
                tint = TextMuted,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
          onSearch = {
            focusManager.clearFocus()
            onExecuteSearch()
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
          .testTag("explore_search_input"),
      )

      OutlinedTextField(
        value = industryQuery,
        onValueChange = onIndustryQueryChange,
        placeholder = {
          Text(
            text = "Sektor industri (mis. Kuliner, Kopi, Fashion)",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
          )
        },
        singleLine = true,
        leadingIcon = {
          Icon(
            imageVector = Icons.Outlined.WorkOutline,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp),
          )
        },
        trailingIcon = {
          if (industryQuery.isNotEmpty()) {
            IconButton(
              onClick = { onIndustryQueryChange("") },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("partnership_search_industry_clear"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Hapus filter industri",
                tint = TextMuted,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
          onSearch = {
            focusManager.clearFocus()
            onExecuteSearch()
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
          .testTag("partnership_search_industry_input"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
        Text(
          text = "Kategori kemitraan",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
          item {
            val selected = selectedCategory == null
            FilterChip(
              selected = selected,
              onClick = { onSelectCategory(null) },
              label = { Text("Semua kategori") },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Outlined.Category,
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
                containerColor = AppBackground,
                labelColor = TextSecondary,
                iconColor = TextMuted,
              ),
              modifier = Modifier.testTag("filter_category_all"),
            )
          }
          items(OfferCategory.entries) { category ->
            val selected = selectedCategory == category
            FilterChip(
              selected = selected,
              onClick = { onSelectCategory(category) },
              label = { Text(category.label) },
              leadingIcon = {
                Icon(
                  imageVector = categoryIcon(category),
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
                containerColor = AppBackground,
                labelColor = TextSecondary,
                iconColor = TextMuted,
              ),
              modifier = Modifier.testTag("filter_category_${category.dbValue}"),
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
        Text(
          text = "Sektor industri",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
          items(IndustryPreset.entries) { preset ->
            val selected = selectedIndustryId == preset.id
            FilterChip(
              selected = selected,
              onClick = { onSelectIndustryPreset(preset) },
              label = { Text(preset.label) },
              leadingIcon = {
                Icon(
                  imageVector = industryIcon(preset),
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
                containerColor = AppBackground,
                labelColor = TextSecondary,
                iconColor = TextMuted,
              ),
              modifier = Modifier.testTag("filter_industry_${preset.id}"),
            )
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Button(
          onClick = {
            focusManager.clearFocus()
            onExecuteSearch()
          },
          enabled = !isSearching,
          shape = RoundedCornerShape(DesignRadius.Control),
          colors = ButtonDefaults.buttonColors(
            containerColor = BrandBlue,
            contentColor = SurfaceCard,
            disabledContainerColor = SurfaceElevated,
            disabledContentColor = TextMuted,
          ),
          contentPadding = PaddingValues(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("partnership_search_submit"),
        ) {
          if (isSearching) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = SurfaceCard,
            )
            Spacer(modifier = Modifier.width(DesignSpacing.Sm))
            Text("Mencari", style = MaterialTheme.typography.labelLarge)
          } else {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(DesignSpacing.Sm))
            Text("Cari penawaran", style = MaterialTheme.typography.labelLarge)
          }
        }

        if (hasActiveFilters) {
          Surface(
            shape = RoundedCornerShape(DesignRadius.Control),
            color = BrandBlueSoft,
            border = BorderStroke(1.dp, BrandBlueBorder),
          ) {
            Text(
              text = "$resultCount hasil",
              style = MaterialTheme.typography.labelMedium.copy(
                fontFeatureSettings = "tnum",
              ),
              color = BrandBlue,
              modifier = Modifier.padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Md),
            )
          }
        }
      }

      AnimatedVisibility(visible = isSearching) {
        LinearProgressIndicator(
          color = BrandBlue,
          trackColor = SurfaceElevated,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .testTag("partnership_search_progress"),
        )
      }

      if (searchError != null) {
        ErrorBannerCard(
          message = searchError,
          onRetry = onExecuteSearch,
        )
      }
    }
  }
}
