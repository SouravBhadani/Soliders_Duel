package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SilkSkyColorScheme =
  lightColorScheme(
    primary = SkyRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = SkyTintContainer,
    onPrimaryContainer = DeepSkyNavy,
    secondary = SilkRosePink,
    onSecondary = Color.White,
    secondaryContainer = SilkPinkContainer,
    onSecondaryContainer = SlateInk,
    tertiary = ForestEmerald,
    onTertiary = Color.White,
    background = SilkBackground,
    onBackground = SlateInk,
    surface = SilkSurface,
    onSurface = SlateInk,
    surfaceVariant = SilkSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = SkyOutline,
  )

@Composable
fun SoldiersDuelTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = SilkSkyColorScheme,
    typography = Typography,
    content = content,
  )
}
