package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Concept C — Social & Gamified visual language: forest green, warm ivory,
// adventure orange, lagoon teal and playful jewel accents.
val SilkBackground = Color(0xFFF3F7EE)
val SilkMenuTop = Color(0xFFE4F0D8)
val SilkBottomWash = Color(0xFFFFF0DD)
val SilkSurface = Color(0xFFFFFDF7)
val SilkSurfaceVariant = Color(0xFFEDF3E8)
val SilkPinkContainer = Color(0xFFFFE8D2)

val SkyRoyalBlue = Color(0xFFEF762E)       // Primary adventure orange
val DeepSkyNavy = Color(0xFF183D32)        // Deep forest ink
val SkyTintContainer = Color(0xFFFFE7D1)

val SilkRosePink = Color(0xFF168C83)       // Lagoon teal
val RoseOutline = Color(0xFFF2CBAA)
val SkyOutline = Color(0xFFD7E3D1)
val SlateInk = Color(0xFF20372F)
val SlateMuted = Color(0xFF687B6B)
val ForestEmerald = Color(0xFF267A45)

val SilkSkyAccentBrush =
  Brush.horizontalGradient(
    listOf(
      Color(0xFFFF9B38),
      Color(0xFFEF762E),
      Color(0xFFE85B35),
    )
  )

val SilkPastelWashBrush =
  Brush.horizontalGradient(
    listOf(
      Color(0xFFFFF4E7),
      Color(0xFFEAF4E6),
    )
  )

val SilkBackdropBrush =
  Brush.verticalGradient(
    listOf(
      Color(0xFFE3F0DC),
      Color(0xFFF4F7EC),
      Color(0xFFFFF1E1),
    )
  )
