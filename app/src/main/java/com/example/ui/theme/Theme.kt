package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SleekColorScheme = lightColorScheme(
  primary = Indigo600,
  onPrimary = Color.White,
  primaryContainer = Indigo50,
  onPrimaryContainer = Indigo700,
  secondary = Indigo500,
  onSecondary = Color.White,
  secondaryContainer = SleekSubCardBg,
  onSecondaryContainer = Slate800,
  tertiary = AmberGold,
  onTertiary = Color.White,
  tertiaryContainer = Amber100,
  onTertiaryContainer = AmberGlow,
  background = SleekBgCanvas,
  onBackground = Slate900,
  surface = SleekCardBg,
  onSurface = Slate900,
  surfaceVariant = SleekSubCardBg,
  onSurfaceVariant = Slate600,
  surfaceContainer = SleekSubCardBg,
  surfaceContainerHigh = SleekInputBg,
  surfaceContainerHighest = SleekBorder,
  outline = SleekBorder,
  outlineVariant = SleekBorderSubtle,
  error = RoseCoral,
  onError = Color.White
)

@Composable
fun WorldOsTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = SleekColorScheme,
    typography = Typography,
    content = content
  )
}

