package com.example.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

object DesignSpacing {
  val Xs = 4.dp
  val Sm = 8.dp
  val Md = 12.dp
  val Lg = 16.dp
  val Xl = 20.dp
  val Xxl = 24.dp
}

object DesignRadius {
  val Chip = 6.dp
  val Control = 10.dp
  val Card = 12.dp
  val Sheet = 16.dp
}

object DesignMotion {
  const val DURATION_FAST = 180
  const val DURATION_STANDARD = 280
  val EaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
}

private val MitrakuLightColorScheme = lightColorScheme(
  primary = BrandBlue,
  onPrimary = SurfaceCard,
  primaryContainer = BrandBlueSoft,
  onPrimaryContainer = BrandBlue,
  secondary = BrandBlueDeep,
  onSecondary = SurfaceCard,
  secondaryContainer = SurfaceElevated,
  onSecondaryContainer = TextPrimary,
  tertiary = StatusInfo,
  onTertiary = SurfaceCard,
  background = AppBackground,
  onBackground = TextPrimary,
  surface = SurfaceCard,
  onSurface = TextPrimary,
  surfaceVariant = SurfaceElevated,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = SurfaceCard,
  surfaceContainerLow = AppBackground,
  surfaceContainer = SurfaceCard,
  surfaceContainerHigh = SurfaceElevated,
  outline = BorderSubtle,
  outlineVariant = BorderStrong,
  error = StatusDanger,
  onError = SurfaceCard,
  errorContainer = StatusDangerBg,
  onErrorContainer = StatusDanger,
)

val SeventShapes = Shapes(
  extraSmall = RoundedCornerShape(DesignRadius.Chip),
  small = RoundedCornerShape(DesignRadius.Chip),
  medium = RoundedCornerShape(DesignRadius.Control),
  large = RoundedCornerShape(DesignRadius.Card),
  extraLarge = RoundedCornerShape(DesignRadius.Sheet),
)

@Composable
fun SeventTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = MitrakuLightColorScheme,
    typography = Typography,
    shapes = SeventShapes,
    content = content,
  )
}
