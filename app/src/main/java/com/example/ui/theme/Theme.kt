package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldSafe,
    onPrimary = Color(0xFF042F21),
    primaryContainer = EmeraldSafeContainer,
    onPrimaryContainer = OnEmeraldSafeContainer,
    secondary = AmberScan,
    onSecondary = Color(0xFF2B1300),
    secondaryContainer = AmberScanContainer,
    onSecondaryContainer = OnAmberScanContainer,
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF082F49),
    error = CrimsonThreat,
    onError = Color.White,
    errorContainer = CrimsonThreatContainer,
    onErrorContainer = OnCrimsonThreatContainer,
    background = SlateAbyss,
    onBackground = TextPrimaryDark,
    surface = SlateSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateCardElevated,
    outline = SlateOutline,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldLightPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightContainer,
    onPrimaryContainer = OnEmeraldLightContainer,
    secondary = AmberLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberLightContainer,
    onSecondaryContainer = OnAmberLightContainer,
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    error = CrimsonLightError,
    onError = Color.White,
    errorContainer = CrimsonLightContainer,
    onErrorContainer = OnCrimsonLightContainer,
    background = LightCanvas,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = Color(0xFFDCE6F2),
    outline = LightOutline,
  )

@Composable
fun TheanScanTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
