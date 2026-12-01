package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val DisplayFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val BodyFontFamily = FontFamily(
  Font(R.font.inter, FontWeight.Normal),
  Font(R.font.inter, FontWeight.Medium),
  Font(R.font.inter, FontWeight.SemiBold),
  Font(R.font.inter, FontWeight.Bold),
)

fun neighbourNetTypography(largeText: Boolean): Typography {
  val scale = if (largeText) 1.22f else 1.0f
  return Typography(
    headlineLarge = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = (26 * scale).sp,
      lineHeight = (33 * scale).sp,
    ),
    headlineMedium = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = (22 * scale).sp,
      lineHeight = (29 * scale).sp,
    ),
    headlineSmall = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (19 * scale).sp,
      lineHeight = (26 * scale).sp,
    ),
    titleLarge = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (18 * scale).sp,
      lineHeight = (24 * scale).sp,
    ),
    titleMedium = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (16 * scale).sp,
      lineHeight = (22 * scale).sp,
    ),
    titleSmall = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = (14 * scale).sp,
      lineHeight = (20 * scale).sp,
    ),
    bodyLarge = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = (16 * scale).sp,
      lineHeight = (24 * scale).sp,
    ),
    bodyMedium = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = (14 * scale).sp,
      lineHeight = (21 * scale).sp,
    ),
    bodySmall = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = (13 * scale).sp,
      lineHeight = (18 * scale).sp,
    ),
    labelLarge = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (14 * scale).sp,
      lineHeight = (20 * scale).sp,
    ),
    labelMedium = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (12 * scale).sp,
      lineHeight = (16 * scale).sp,
    ),
    labelSmall = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = (11 * scale).sp,
      lineHeight = (15 * scale).sp,
    ),
  )
}
