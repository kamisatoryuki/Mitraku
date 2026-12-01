package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.PartnershipRequestStatusFilter
import com.example.notifications.SeventNotificationHelper
import com.example.ui.components.PartnershipStatusList
import com.example.ui.components.SeventMainTopBar
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ActivitySegment
import com.example.ui.viewmodel.ActivityUiState

@Composable
fun ActivityScreen(
  uiState: ActivityUiState,
  onSelectSegment: (ActivitySegment) -> Unit,
  onSelectStatusFilter: (PartnershipRequestStatusFilter) -> Unit,
  onRequestClick: (String) -> Unit,
  onExploreClick: () -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var hasNotificationPermission by remember {
    mutableStateOf(SeventNotificationHelper.hasNotificationPermission(context))
  }
  var bannerDismissed by remember { mutableStateOf(false) }
  val notificationLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
    onResult = { granted ->
      hasNotificationPermission = granted
      if (!granted) bannerDismissed = true
    },
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBackground),
  ) {
    SeventMainTopBar(
      title = "Status Kemitraan",
      actions = {
        if (uiState.isRealtimeActive) {
          Surface(
            shape = RoundedCornerShape(DesignRadius.Chip),
            color = StatusSuccessBg,
            border = BorderStroke(1.dp, StatusSuccessBorder),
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
          modifier = Modifier.minimumInteractiveComponentSize().testTag("activity_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = "Muat ulang aktivitas",
            tint = TextPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
      },
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission && !bannerDismissed) {
      Surface(
        shape = RoundedCornerShape(DesignRadius.Control),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BrandBlueBorder),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Sm),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
          modifier = Modifier.padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
        ) {
          Icon(
            imageVector = Icons.Outlined.NotificationsActive,
            contentDescription = null,
            tint = BrandBlue,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Aktifkan notifikasi untuk pembaruan pengajuan masuk dan status kerja sama.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1f),
          )
          TextButton(
            onClick = {
              notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("activity_enable_notifications"),
          ) {
            Text("Izinkan", color = BrandBlue)
          }
        }
      }
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Sm),
    ) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ActivitySegment.entries.forEachIndexed { index, segment ->
          val count =
            if (segment == ActivitySegment.RECEIVED) uiState.receivedRequests.size
            else uiState.sentRequests.size
          val label = if (count > 0) "${segment.label} ($count)" else segment.label
          SegmentedButton(
            selected = uiState.selectedSegment == segment,
            onClick = { onSelectSegment(segment) },
            shape = SegmentedButtonDefaults.itemShape(
              index = index,
              count = ActivitySegment.entries.size,
            ),
            colors = SegmentedButtonDefaults.colors(
              activeContainerColor = BrandBlue,
              activeContentColor = SurfaceCard,
              inactiveContainerColor = SurfaceCard,
              inactiveContentColor = TextSecondary,
              activeBorderColor = BrandBlue,
              inactiveBorderColor = BorderSubtle,
            ),
            modifier = Modifier.testTag("activity_segment_${segment.name.lowercase()}"),
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }

    PartnershipStatusList(
      requests = uiState.displayedRequests,
      receivedRequests = uiState.receivedRequests,
      sentRequests = uiState.sentRequests,
      totalCount = uiState.activeSegmentRequests.size,
      pendingCount = uiState.pendingCount,
      approvedCount = uiState.approvedCount,
      rejectedCount = uiState.rejectedCount,
      selectedStatusFilter = uiState.selectedStatusFilter,
      isIncoming = uiState.selectedSegment == ActivitySegment.RECEIVED,
      isLoading = uiState.isLoading,
      isFilteringFromSupabase = uiState.isFilteringStatus,
      errorMessage = uiState.errorMessage,
      onSelectStatusFilter = onSelectStatusFilter,
      onRequestClick = onRequestClick,
      onRefresh = onRefresh,
      onExploreClick = onExploreClick,
      modifier = Modifier.weight(1f).fillMaxWidth(),
    )
  }
}
