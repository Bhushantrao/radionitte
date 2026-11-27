package com.nitte.radio.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Branding Colors
val PurplePrimary = Color(0xFF49277D)
val PurpleLight = Color(0xFF7549B8)
val AccentOrange = Color(0xFFFF9B45)

// Deep Player Gradient
val PlayerGradientTop = Color(0xFF3A1E66)
val PlayerGradientBottom = Color(0xFF1E1033)

// Surfaces & Backgrounds
val AppBackground = Color(0xFFF7F5FA)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF1ECF7)
val SearchBarBg = Color(0xFFECE8F3)
val BorderLight = Color(0xFFE9E5EF)

// Typography & Text
val TextPrimary = Color(0xFF25212D)
val TextSecondary = Color(0xFF777184)
val TextMuted = Color(0xFF9E99A8)
val TextOnPurple = Color(0xFFFFFFFF)
val TextOnPurpleSecondary = Color(0xFFEEE7F8)

// Player Specific Text & Accents
val PlayerTextPrimary = Color(0xFFFFFFFF)
val PlayerTextSecondary = Color(0xFFB7A7D6)
val PlayerTagColor = Color(0xFFCDBDEB)
val PlayerControlBg = Color(0x1AFFFFFF) // 10% white
val PlayerCardBg = Color(0x12FFFFFF)

// Status & Badges
val SuccessGreen = Color(0xFF1E8449)
val SuccessGreenBg = Color(0xFFE3F4E8)
val LiveBadgeOrange = Color(0xFFFFD6B0)
val LiveBadgeBg = Color(0x26FFFFFF)
val CardTintPodcast = Color(0xFFF8E3D2)
val CardTintMusic = Color(0xFFE4DBF5)

// Gradients
val HeroGradient = Brush.linearGradient(
    colors = listOf(PurplePrimary, PurpleLight)
)

val PlayerBackgroundGradient = Brush.verticalGradient(
    colors = listOf(PlayerGradientTop, PlayerGradientBottom)
)
