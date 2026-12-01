package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.RequestStatus
import com.example.data.model.RequestWithDetails
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TabularFigureStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PartnershipPerformanceDashboard(
  receivedRequests: List<RequestWithDetails>,
  sentRequests: List<RequestWithDetails>,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val allRequests = receivedRequests + sentRequests
  val totalCount = allRequests.size
  val activeCollaborations = allRequests.count {
    val st = RequestStatus.fromDb(it.request.status)
    st == RequestStatus.ACCEPTED || st == RequestStatus.COMPLETED
  }
  val pendingRequests = allRequests.count {
    RequestStatus.fromDb(it.request.status) == RequestStatus.PENDING
  }
  val rejectedCount = allRequests.count {
    RequestStatus.fromDb(it.request.status) == RequestStatus.REJECTED
  }
  val acceptedCount = allRequests.count { RequestStatus.fromDb(it.request.status) == RequestStatus.ACCEPTED }
  val completedCount = allRequests.count { RequestStatus.fromDb(it.request.status) == RequestStatus.COMPLETED }

  val successRate = if (totalCount > 0) {
    (activeCollaborations * 100) / totalCount
  } else {
    0
  }

  Surface(
    shape = RoundedCornerShape(DesignRadius.Card),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = modifier
      .fillMaxWidth()
      .testTag("partnership_performance_dashboard"),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(DesignSpacing.Lg),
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
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(DesignRadius.Control))
              .background(BrandBlueSoft),
          ) {
            Icon(
              imageVector = Icons.Outlined.Analytics,
              contentDescription = null,
              tint = BrandBlue,
              modifier = Modifier.size(18.dp),
            )
          }
          Column {
            Text(
              text = "Kinerja Kemitraan",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )
            Text(
              text = "Ringkasan data kolaborasi UMKM",
              style = MaterialTheme.typography.bodySmall,
              color = TextMuted,
            )
          }
        }

        OutlinedButton(
          onClick = {
            val reportText = buildString {
              appendLine("=== LAPORAN KINERJA KEMITRAAN MITRAKU ===")
              appendLine("Total Pengajuan: $totalCount")
              appendLine("Kolaborasi Aktif (Disetujui/Selesai): $activeCollaborations")
              appendLine("- Disetujui: $acceptedCount")
              appendLine("- Selesai: $completedCount")
              appendLine("Menunggu Konfirmasi (Pending): $pendingRequests")
              appendLine("Ditolak: $rejectedCount")
              appendLine("Tingkat Keberhasilan: $successRate%")
              appendLine("Dibuat melalui aplikasi Mitraku Android")
            }
            val sendIntent = Intent().apply {
              action = Intent.ACTION_SEND
              putExtra(Intent.EXTRA_SUBJECT, "Laporan Kinerja Kemitraan Mitraku")
              putExtra(Intent.EXTRA_TEXT, reportText)
              type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Unduh/Bagikan Laporan Kemitraan")
            context.startActivity(shareIntent)
          },
          shape = RoundedCornerShape(DesignRadius.Control),
          border = BorderStroke(1.dp, BrandBlueBorder),
          colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfaceCard,
            contentColor = BrandBlue,
          ),
          modifier = Modifier.testTag("export_report_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Download,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Unduh Laporan", style = MaterialTheme.typography.labelMedium)
        }
      }

      // Summary Ledger Metric Row
      Surface(
        shape = RoundedCornerShape(DesignRadius.Control),
        color = AppBackground,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        ) {
          DashboardMetricCell(
            label = "Aktif",
            value = activeCollaborations.toString(),
            color = StatusSuccess,
            modifier = Modifier.weight(1f),
            testTag = "metric_active_collaborations",
          )
          VerticalDivider(thickness = 1.dp, color = BorderSubtle, modifier = Modifier.fillMaxHeight())
          DashboardMetricCell(
            label = "Pending",
            value = pendingRequests.toString(),
            color = StatusWarning,
            modifier = Modifier.weight(1f),
            testTag = "metric_pending_requests",
          )
          VerticalDivider(thickness = 1.dp, color = BorderSubtle, modifier = Modifier.fillMaxHeight())
          DashboardMetricCell(
            label = "Total",
            value = totalCount.toString(),
            color = BrandBlue,
            modifier = Modifier.weight(1f),
            testTag = "metric_total_requests",
          )
        }
      }

      // Proportional Bar Breakdown Chart
      Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Distribusi Status Pengajuan",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          Text(
            text = "$totalCount total · $successRate% sukses",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
          )
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(SurfaceElevated),
        ) {
          if (totalCount > 0) {
            val pAccepted = acceptedCount.toFloat() / totalCount
            val pCompleted = completedCount.toFloat() / totalCount
            val pPending = pendingRequests.toFloat() / totalCount
            val pRejected = rejectedCount.toFloat() / totalCount

            Canvas(modifier = Modifier.fillMaxWidth().height(14.dp)) {
              val w = size.width
              val h = size.height
              var currentX = 0f

              if (pAccepted > 0f) {
                val segW = w * pAccepted
                drawRect(color = StatusSuccess, topLeft = Offset(currentX, 0f), size = Size(segW, h))
                currentX += segW
              }
              if (pCompleted > 0f) {
                val segW = w * pCompleted
                drawRect(color = BrandBlue, topLeft = Offset(currentX, 0f), size = Size(segW, h))
                currentX += segW
              }
              if (pPending > 0f) {
                val segW = w * pPending
                drawRect(color = StatusWarning, topLeft = Offset(currentX, 0f), size = Size(segW, h))
                currentX += segW
              }
              if (pRejected > 0f) {
                val segW = w * pRejected
                drawRect(color = StatusDanger, topLeft = Offset(currentX, 0f), size = Size(segW, h))
              }
            }
          }
        }

        // Legend
        Row(
          horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Lg),
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        ) {
          LegendItem(color = StatusSuccess, label = "Disetujui ($acceptedCount)")
          LegendItem(color = BrandBlue, label = "Selesai ($completedCount)")
          LegendItem(color = StatusWarning, label = "Pending ($pendingRequests)")
          LegendItem(color = StatusDanger, label = "Ditolak ($rejectedCount)")
        }
      }
    }
  }
}

@Composable
private fun DashboardMetricCell(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  Column(
    verticalArrangement = Arrangement.spacedBy(2.dp),
    modifier = modifier
      .padding(DesignSpacing.Md)
      .testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(color),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = value,
      style = TabularFigureStyle,
      color = TextPrimary,
    )
  }
}

@Composable
private fun LegendItem(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = TextSecondary,
      maxLines = 1,
    )
  }
}
