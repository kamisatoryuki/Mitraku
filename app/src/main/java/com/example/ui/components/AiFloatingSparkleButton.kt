package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceCard

@Composable
fun AiFloatingSparkleButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .size(60.dp)
      .semantics { contentDescription = "Buka Mitraku AI" }
      .testTag("nav_ai_fab_button"),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(56.dp)
        .shadow(
          elevation = 4.dp,
          shape = CircleShape,
          ambientColor = BrandBlueDeep.copy(alpha = 0.22f),
          spotColor = BrandBlueDeep.copy(alpha = 0.26f),
        )
        .clip(CircleShape)
        .background(BrandBlue)
        .border(width = 1.dp, color = BrandBlueBorder.copy(alpha = 0.45f), shape = CircleShape)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true, color = SurfaceCard),
          role = Role.Button,
          onClick = onClick,
        ),
    ) {
      Icon(
        imageVector = Icons.Outlined.ManageSearch,
        contentDescription = null,
        tint = SurfaceCard,
        modifier = Modifier.size(24.dp),
      )
    }

    Box(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .offset(x = (-2).dp, y = 2.dp)
        .size(12.dp)
        .clip(CircleShape)
        .background(StatusSuccess)
        .border(width = 2.dp, color = AppBackground, shape = CircleShape),
    )
  }
}
