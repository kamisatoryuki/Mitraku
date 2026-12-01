package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Outbox
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Formatters
import com.example.data.model.OfferCategory
import com.example.data.model.PartnershipRequestStatusFilter
import com.example.data.model.RequestStatus
import com.example.data.model.RequestWithDetails
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.MonoMetaStyle
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerBorder
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessBorder
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TabularFigureStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PartnershipStatusList(
  requests: List<RequestWithDetails>,
  receivedRequests: List<RequestWithDetails>,
  sentRequests: List<RequestWithDetails>,
  totalCount: Int,
  pendingCount: Int,
  approvedCount: Int,
  rejectedCount: Int,
  selectedStatusFilter: PartnershipRequestStatusFilter,
  isIncoming: Boolean,
  isLoading: Boolean,
  isFilteringFromSupabase: Boolean,
  errorMessage: String?,
  onSelectStatusFilter: (PartnershipRequestStatusFilter) -> Unit,
  onRequestClick: (String) -> Unit,
  onRefresh: () -> Unit,
  onExploreClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    contentPadding = PaddingValues(start = DesignSpacing.Lg, end = DesignSpacing.Lg, top = DesignSpacing.Md, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
    modifier = modifier.testTag("partnership_status_list"),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md)) {
        PartnershipPerformanceDashboard(
          receivedRequests = receivedRequests,
          sentRequests = sentRequests,
        )

        PartnershipStatusSummaryRow(
          pendingCount = pendingCount,
          approvedCount = approvedCount,
          rejectedCount = rejectedCount,
          selectedFilter = selectedStatusFilter,
          onSelectFilter = { toggled ->
            val next =
              if (selectedStatusFilter == toggled) {
                PartnershipRequestStatusFilter.ALL
              } else {
                toggled
              }
            onSelectStatusFilter(next)
          },
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
          items(PartnershipRequestStatusFilter.entries) { filter ->
            val count =
              when (filter) {
                PartnershipRequestStatusFilter.ALL -> totalCount
                PartnershipRequestStatusFilter.PENDING -> pendingCount
                PartnershipRequestStatusFilter.APPROVED -> approvedCount
                PartnershipRequestStatusFilter.REJECTED -> rejectedCount
              }
            val selected = selectedStatusFilter == filter
            val label = if (count > 0) "${filter.label} ($count)" else filter.label
            FilterChip(
              selected = selected,
              onClick = { onSelectStatusFilter(filter) },
              label = { Text(label) },
              leadingIcon = {
                Icon(
                  imageVector = filterIcon(filter),
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              shape = RoundedCornerShape(DesignRadius.Chip),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = BorderSubtle,
                selectedBorderColor = filterChipSelectedBorder(filter),
              ),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = filterChipSelectedBg(filter),
                selectedLabelColor = filterChipSelectedFg(filter),
                selectedLeadingIconColor = filterChipSelectedFg(filter),
                containerColor = SurfaceCard,
                labelColor = TextSecondary,
                iconColor = TextMuted,
              ),
              modifier = Modifier.testTag("status_filter_${filter.testKey}"),
            )
          }
        }

        AnimatedVisibility(visible = isFilteringFromSupabase) {
          LinearProgressIndicator(
            color = BrandBlue,
            trackColor = SurfaceElevated,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(4.dp))
              .testTag("partnership_status_loading_bar"),
          )
        }
      }
    }

    when {
      (isLoading || isFilteringFromSupabase) && requests.isEmpty() -> {
        item { LoadingSkeletonList(count = 3) }
      }
      errorMessage != null && requests.isEmpty() -> {
        item {
          ErrorBannerCard(
            message = errorMessage,
            onRetry = onRefresh,
          )
        }
      }
      requests.isEmpty() -> {
        item {
          PartnershipStatusEmptyState(
            selectedFilter = selectedStatusFilter,
            isIncoming = isIncoming,
            onResetFilter = { onSelectStatusFilter(PartnershipRequestStatusFilter.ALL) },
            onExploreClick = onExploreClick,
          )
        }
      }
      else -> {
        if (errorMessage != null) {
          item {
            ErrorBannerCard(
              message = errorMessage,
              onRetry = onRefresh,
            )
          }
        }
        items(
          items = requests,
          key = { it.request.id },
        ) { item ->
          PartnershipStatusItemCard(
            item = item,
            isIncoming = isIncoming,
            onClick = { onRequestClick(item.request.id) },
          )
        }
      }
    }
  }
}

@Composable
fun PartnershipStatusSummaryRow(
  pendingCount: Int,
  approvedCount: Int,
  rejectedCount: Int,
  selectedFilter: PartnershipRequestStatusFilter,
  onSelectFilter: (PartnershipRequestStatusFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  // Unified 3-column summary ledger bar instead of 3 repetitive identical cards
  Surface(
    shape = RoundedCornerShape(DesignRadius.Card),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min),
    ) {
      StatusSummaryCell(
        label = "Pending",
        count = pendingCount,
        dotColor = StatusWarning,
        selectedBg = StatusWarningBg,
        selected = selectedFilter == PartnershipRequestStatusFilter.PENDING,
        onClick = { onSelectFilter(PartnershipRequestStatusFilter.PENDING) },
        testTag = "status_summary_pending",
        modifier = Modifier.weight(1f),
      )
      VerticalDivider(thickness = 1.dp, color = BorderSubtle, modifier = Modifier.fillMaxHeight())
      StatusSummaryCell(
        label = "Approved",
        count = approvedCount,
        dotColor = StatusSuccess,
        selectedBg = StatusSuccessBg,
        selected = selectedFilter == PartnershipRequestStatusFilter.APPROVED,
        onClick = { onSelectFilter(PartnershipRequestStatusFilter.APPROVED) },
        testTag = "status_summary_approved",
        modifier = Modifier.weight(1f),
      )
      VerticalDivider(thickness = 1.dp, color = BorderSubtle, modifier = Modifier.fillMaxHeight())
      StatusSummaryCell(
        label = "Rejected",
        count = rejectedCount,
        dotColor = StatusDanger,
        selectedBg = StatusDangerBg,
        selected = selectedFilter == PartnershipRequestStatusFilter.REJECTED,
        onClick = { onSelectFilter(PartnershipRequestStatusFilter.REJECTED) },
        testTag = "status_summary_rejected",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun StatusSummaryCell(
  label: String,
  count: Int,
  dotColor: Color,
  selectedBg: Color,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .heightIn(min = 72.dp)
      .background(if (selected) selectedBg else SurfaceCard)
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(DesignSpacing.Xs),
      modifier = Modifier.padding(DesignSpacing.Md),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(dotColor),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = if (selected) dotColor else TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = count.toString(),
        style = TabularFigureStyle,
        color = if (selected) dotColor else TextPrimary,
      )
    }
    Spacer(modifier = Modifier.weight(1f, fill = true))
    if (selected) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(2.dp)
          .background(dotColor),
      )
    }
  }
}

@Composable
fun PartnershipStatusItemCard(
  item: RequestWithDetails,
  isIncoming: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = RequestStatus.fromDb(item.request.status)
  val offerTitle = item.offer?.title ?: "Penawaran Kemitraan"
  val category = item.offer?.category?.let { OfferCategory.fromDb(it) }
  val businessName = item.business?.name ?: "Usaha UMKM"
  val counterpartName =
    if (isIncoming) {
      item.requesterProfile?.fullName ?: "Pemilik UMKM"
    } else {
      item.providerProfile?.fullName ?: "Penyedia Mitra"
    }
  val dateText = Formatters.formatShortDate(item.request.createdAt)
  val statusHint =
    when (status) {
      RequestStatus.PENDING ->
        if (isIncoming) "Menunggu keputusan Anda" else "Menunggu konfirmasi mitra"
      RequestStatus.ACCEPTED -> "Disetujui · Lanjutkan koordinasi"
      RequestStatus.REJECTED -> "Pengajuan ditolak"
      RequestStatus.COMPLETED -> "Kemitraan selesai"
      RequestStatus.CANCELLED -> "Pengajuan dibatalkan"
    }

  Surface(
    shape = RoundedCornerShape(DesignRadius.Card),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(DesignRadius.Card))
      .clickable(onClick = onClick)
      .testTag("request_card_${item.request.id}"),
  ) {
    Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
        ) {
          RequestStatusBadge(status = status)
          if (category != null) {
            Surface(
              color = SurfaceElevated,
              shape = RoundedCornerShape(DesignRadius.Chip),
            ) {
              Text(
                text = category.label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = DesignSpacing.Sm, vertical = DesignSpacing.Xs),
              )
            }
          }
        }
        if (dateText.isNotEmpty()) {
          Text(
            text = dateText,
            style = MonoMetaStyle,
            color = TextMuted,
          )
        }
      }

      Spacer(modifier = Modifier.height(DesignSpacing.Md))

      Text(
        text = offerTitle,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(DesignSpacing.Sm))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          contentAlignment = Alignment.CenterStart,
          modifier = Modifier.width(22.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Storefront,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(15.dp),
          )
        }
        Text(
          text =
            if (isIncoming) {
              "Dari $businessName ($counterpartName)"
            } else {
              "$businessName · $counterpartName"
            },
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(DesignSpacing.Md))
      HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
      Spacer(modifier = Modifier.height(DesignSpacing.Md))

      Text(
        text = item.request.message,
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(DesignSpacing.Md))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = statusHint,
          style = MaterialTheme.typography.labelMedium,
          color = statusHintColor(status),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DesignSpacing.Sm))
        Text(
          text = if (isIncoming && status == RequestStatus.PENDING) "Tinjau" else "Lihat detail",
          style = MaterialTheme.typography.labelMedium,
          color = BrandBlue,
        )
      }
    }
  }
}

@Composable
private fun PartnershipStatusEmptyState(
  selectedFilter: PartnershipRequestStatusFilter,
  isIncoming: Boolean,
  onResetFilter: () -> Unit,
  onExploreClick: (() -> Unit)?,
) {
  if (selectedFilter != PartnershipRequestStatusFilter.ALL) {
    EmptyStateCard(
      icon = filterIcon(selectedFilter),
      title = "Tidak ada pengajuan ${selectedFilter.label}",
      description =
        if (isIncoming) {
          "Belum ada pengajuan kemitraan masuk dengan status ${selectedFilter.label}"
        } else {
          "Belum ada pengajuan kemitraan berstatus ${selectedFilter.label}"
        },
      actionLabel = "Tampilkan semua status",
      onAction = onResetFilter,
    )
  } else if (isIncoming) {
    EmptyStateCard(
      icon = Icons.Outlined.Inbox,
      title = "Belum ada pengajuan masuk",
      description =
        "Pengajuan kerja sama dari pemilik UMKM untuk penawaran Anda akan muncul di sini",
    )
  } else {
    EmptyStateCard(
      icon = Icons.Outlined.Outbox,
      title = "Belum ada pengajuan dikirim",
      description =
        "Jelajahi penawaran mitra yang sesuai dengan kebutuhan usaha Anda lalu kirim pengajuan",
      actionLabel = if (onExploreClick != null) "Jelajahi penawaran" else null,
      onAction = onExploreClick,
    )
  }
}

private fun filterIcon(filter: PartnershipRequestStatusFilter): ImageVector = when (filter) {
  PartnershipRequestStatusFilter.ALL -> Icons.Outlined.FilterList
  PartnershipRequestStatusFilter.PENDING -> Icons.Outlined.Schedule
  PartnershipRequestStatusFilter.APPROVED -> Icons.Outlined.CheckCircle
  PartnershipRequestStatusFilter.REJECTED -> Icons.Outlined.Cancel
}

private fun filterChipSelectedBg(filter: PartnershipRequestStatusFilter): Color = when (filter) {
  PartnershipRequestStatusFilter.ALL -> BrandBlueSoft
  PartnershipRequestStatusFilter.PENDING -> StatusWarningBg
  PartnershipRequestStatusFilter.APPROVED -> StatusSuccessBg
  PartnershipRequestStatusFilter.REJECTED -> StatusDangerBg
}

private fun filterChipSelectedFg(filter: PartnershipRequestStatusFilter): Color = when (filter) {
  PartnershipRequestStatusFilter.ALL -> BrandBlue
  PartnershipRequestStatusFilter.PENDING -> StatusWarning
  PartnershipRequestStatusFilter.APPROVED -> StatusSuccess
  PartnershipRequestStatusFilter.REJECTED -> StatusDanger
}

private fun filterChipSelectedBorder(filter: PartnershipRequestStatusFilter): Color = when (filter) {
  PartnershipRequestStatusFilter.ALL -> BrandBlueBorder
  PartnershipRequestStatusFilter.PENDING -> StatusWarningBorder
  PartnershipRequestStatusFilter.APPROVED -> StatusSuccessBorder
  PartnershipRequestStatusFilter.REJECTED -> StatusDangerBorder
}

private fun statusHintColor(status: RequestStatus): Color = when (status) {
  RequestStatus.PENDING -> StatusWarning
  RequestStatus.ACCEPTED -> StatusSuccess
  RequestStatus.REJECTED -> StatusDanger
  RequestStatus.COMPLETED -> BrandBlue
  RequestStatus.CANCELLED -> TextMuted
}
