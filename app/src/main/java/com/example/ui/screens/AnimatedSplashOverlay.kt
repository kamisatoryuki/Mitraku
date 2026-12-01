package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignMotion
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.MonoMetaStyle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AnimatedSplashOverlay(
  visible: Boolean,
  modifier: Modifier = Modifier,
) {
  val contentAlpha = remember { Animatable(0f) }
  val contentOffsetY = remember { Animatable(10f) }

  LaunchedEffect(Unit) {
    launch {
      contentAlpha.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = DesignMotion.DURATION_STANDARD, easing = DesignMotion.EaseOut),
      )
    }
    launch {
      contentOffsetY.animateTo(
        targetValue = 0f,
        animationSpec = tween(durationMillis = DesignMotion.DURATION_STANDARD, easing = DesignMotion.EaseOut),
      )
    }
  }

  AnimatedVisibility(
    visible = visible,
    exit = fadeOut(animationSpec = tween(durationMillis = DesignMotion.DURATION_STANDARD, easing = DesignMotion.EaseOut)),
    modifier = modifier.fillMaxSize(),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .fillMaxSize()
        .background(AppBackground)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("splash_screen"),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
          .padding(horizontal = DesignSpacing.Xxl)
          .alpha(contentAlpha.value)
          .offset { IntOffset(0, contentOffsetY.value.dp.toPx().roundToInt()) },
      ) {
        Surface(
          shape = RoundedCornerShape(DesignRadius.Sheet),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BrandBlueBorder),
          modifier = Modifier.size(92.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .fillMaxSize()
              .background(BrandBlueSoft.copy(alpha = 0.45f)),
          ) {
            Image(
              painter = painterResource(id = R.drawable.sevent_logo),
              contentDescription = "Logo Mitraku",
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .fillMaxSize()
                .padding(DesignSpacing.Lg),
            )
          }
        }

        Spacer(modifier = Modifier.height(DesignSpacing.Xl))

        Text(
          text = "Mitraku",
          style = MaterialTheme.typography.displaySmall,
          color = TextPrimary,
        )

        Spacer(modifier = Modifier.height(DesignSpacing.Xs))

        Text(
          text = "Jejaring kemitraan UMKM",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )

        Spacer(modifier = Modifier.height(DesignSpacing.Xxl))

        LinearProgressIndicator(
          color = BrandBlue,
          trackColor = BrandBlueSoft,
          modifier = Modifier
            .width(120.dp)
            .height(2.dp)
            .clip(RoundedCornerShape(4.dp)),
        )

        Spacer(modifier = Modifier.height(DesignSpacing.Md))

        Text(
          text = "Menyiapkan penawaran",
          style = MonoMetaStyle,
          color = TextMuted,
        )
      }
    }
  }
}
