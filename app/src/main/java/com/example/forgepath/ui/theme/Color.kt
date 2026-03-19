package com.example.forgepath.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand Colors
val PaperBackground = Color(0xFFF7F9FB)
val SurfaceWhite = Color(0xFFFFFFFF)
val PrimaryOrange = Color(0xFFFF7E33) // Vibrant Forge Orange
val SecondaryAmber = Color(0xFFFFB300) // Glowing Metal Amber
val SuccessGreen = Color(0xFF43D39E)
val WarningRed = Color(0xFFFF5F5F)
val DeepBlack = Color(0xFF1D1E20)

// Semantic Tints (Glassmorphism + Tactile support)
val PrimaryOrangeTint = PrimaryOrange.copy(alpha = 0.12f)
val SecondaryAmberTint = SecondaryAmber.copy(alpha = 0.12f)
val SuccessGreenTint = SuccessGreen.copy(alpha = 0.12f)
val WarningRedTint = WarningRed.copy(alpha = 0.12f)

// Vibrant Mesh Tints
val PrimaryVibrantTint = PrimaryOrange.copy(alpha = 0.08f)
val SecondaryVibrantTint = SecondaryAmber.copy(alpha = 0.08f)
val TertiaryGold = Color(0xFFFFD700)
val TertiaryGoldTint = TertiaryGold.copy(alpha = 0.06f)

// Structural Colors
val TextDark = Color(0xFF2D3436)
val TextMuted = Color(0xFF64748B)
val ShadowColor = Color(0xFF0F172A).copy(alpha = 0.12f)
val PrimaryShadow = Color(0xFF8B4513) // Saddle Brown for Forge depth
val SoftGlass = Color(0xFFFFFFFF).copy(alpha = 0.7f)

// Aliases for compatibility during migration
val PrimaryViolet = PrimaryOrange
val PrimaryVioletTint = PrimaryOrangeTint
val SecondaryCoral = SecondaryAmber
val SecondaryCoralTint = SecondaryAmberTint