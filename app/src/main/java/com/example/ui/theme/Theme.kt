package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightLuxuryColorScheme =
  lightColorScheme(
    primary = VenetianMahogany,
    onPrimary = Color.White,
    primaryContainer = MahoganyTint,
    onPrimaryContainer = DeepOxblood,
    secondary = AntiqueBrass,
    onSecondary = Color.White,
    secondaryContainer = ChampagneWash,
    onSecondaryContainer = CharcoalEspresso,
    tertiary = SoftGoldHairline,
    onTertiary = CharcoalEspresso,
    background = AlabasterBackground,
    onBackground = CharcoalEspresso,
    surface = PorcelainSurface,
    onSurface = CharcoalEspresso,
    surfaceVariant = SandstoneSurfaceVariant,
    onSurfaceVariant = WarmStoneMuted,
    outline = SoftGoldHairline,
  )

@Composable
fun SoldiersDuelTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = LightLuxuryColorScheme,
    typography = Typography,
    content = content,
  )
}
