package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = TealPrimary,
  onPrimary = Color.White,
  primaryContainer = TealPrimaryContainer,
  onPrimaryContainer = OnTealPrimaryContainer,
  secondary = SageSecondary,
  onSecondary = Color.White,
  secondaryContainer = SageSecondaryContainer,
  onSecondaryContainer = OnSageSecondaryContainer,
  tertiary = AmberOfficial,
  onTertiary = Color.White,
  tertiaryContainer = AmberOfficialContainer,
  onTertiaryContainer = OnAmberOfficialContainer,
  error = EmergencyRed,
  onError = Color.White,
  errorContainer = EmergencyRedContainer,
  onErrorContainer = OnEmergencyRedContainer,
  background = SurfaceBackground,
  onBackground = TextPrimary,
  surface = SurfaceCard,
  onSurface = TextPrimary,
  surfaceVariant = SurfaceVariantSoft,
  onSurfaceVariant = TextSecondary,
  outline = OutlineSoft,
)

private val DarkColorScheme = darkColorScheme(
  primary = TealPrimaryLight,
  onPrimary = OnTealPrimaryContainer,
  primaryContainer = TealDarkContainer,
  onPrimaryContainer = TealPrimaryContainer,
  secondary = Color(0xFF9CD1C7),
  onSecondary = Color(0xFF0F2B26),
  secondaryContainer = Color(0xFF21423C),
  onSecondaryContainer = Color(0xFFCDE8E2),
  tertiary = Color(0xFFFBBF24),
  onTertiary = Color(0xFF451A03),
  tertiaryContainer = Color(0xFF5C2D09),
  onTertiaryContainer = Color(0xFFFEF3C7),
  error = Color(0xFFFCA5A5),
  onError = Color(0xFF690D0D),
  errorContainer = Color(0xFF7F1D1D),
  onErrorContainer = Color(0xFFFEE2E2),
  background = DarkBackground,
  onBackground = DarkTextPrimary,
  surface = DarkSurface,
  onSurface = DarkTextPrimary,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkTextSecondary,
  outline = DarkOutline,
)

private val NeighbourNetShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
)

@Composable
fun NeighbourNetTheme(
  largeText: Boolean = false,
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = neighbourNetTypography(largeText = largeText),
    shapes = NeighbourNetShapes,
    content = content,
  )
}
