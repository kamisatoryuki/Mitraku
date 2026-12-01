package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val DmSansFamily = FontFamily(
  Font(R.font.dm_sans, FontWeight.Normal),
  Font(R.font.dm_sans, FontWeight.Medium),
  Font(R.font.dm_sans, FontWeight.SemiBold),
)

val JetBrainsMonoFamily = FontFamily(
  Font(R.font.jetbrains_mono, FontWeight.Normal),
  Font(R.font.jetbrains_mono, FontWeight.Medium),
  Font(R.font.jetbrains_mono, FontWeight.SemiBold),
)

// Tabular / monospace numerals used selectively for comparable figures, prices, dates, and SQL
val TabularFigureStyle = TextStyle(
  fontFamily = DmSansFamily,
  fontWeight = FontWeight.SemiBold,
  fontSize = 22.sp,
  lineHeight = 28.sp,
  letterSpacing = (-0.2).sp,
  fontFeatureSettings = "tnum",
  color = TextPrimary,
)

val MonoPriceStyle = TextStyle(
  fontFamily = JetBrainsMonoFamily,
  fontWeight = FontWeight.Medium,
  fontSize = 14.sp,
  lineHeight = 20.sp,
  letterSpacing = 0.sp,
  fontFeatureSettings = "tnum",
  color = BrandBlue,
)

val MonoMetaStyle = TextStyle(
  fontFamily = JetBrainsMonoFamily,
  fontWeight = FontWeight.Normal,
  fontSize = 12.sp,
  lineHeight = 16.sp,
  letterSpacing = 0.sp,
  fontFeatureSettings = "tnum",
  color = TextMuted,
)

val Typography = Typography(
  displaySmall = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 26.sp,
    lineHeight = 32.sp,
    letterSpacing = (-0.3).sp,
    color = TextPrimary,
  ),
  headlineSmall = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp,
    lineHeight = 26.sp,
    letterSpacing = (-0.15).sp,
    color = TextPrimary,
  ),
  titleMedium = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    letterSpacing = 0.sp,
    color = TextPrimary,
  ),
  titleSmall = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.sp,
    color = TextPrimary,
  ),
  bodyLarge = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 22.sp,
    letterSpacing = 0.sp,
    color = TextPrimary,
  ),
  bodyMedium = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.sp,
    color = TextSecondary,
  ),
  bodySmall = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.sp,
    color = TextMuted,
  ),
  labelLarge = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.sp,
  ),
  labelMedium = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.1.sp,
  ),
  labelSmall = TextStyle(
    fontFamily = DmSansFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 11.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.1.sp,
  ),
)
