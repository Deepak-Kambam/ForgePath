package com.example.forgepath.ui.theme

import androidx.compose.ui.graphics.Color

// ── Modern Tech Palette (Sleek Zinc / Neon Accents) ─────────────────

val PrimaryBlue = Color(0xFF3B82F6)      // Vibrant HyperBlue
val SecondaryCyan = Color(0xFF06B6D4)    // Electric Cyan
val AccentIndigo = Color(0xFF8B5CF6)     // Neon Indigo
val SuccessGreen = Color(0xFF10B981)     // Smooth Emerald
val WarningRed = Color(0xFFEF4444)       // Crisp Rose/Red
val ErrorRed = Color(0xFFDC2626)         // Crimson Error
val WarningAmber = Color(0xFFF59E0B)     // Soft Amber
val InfoBlue = Color(0xFF3B82F6)         // Info

// ── Background & Surfaces (Modern Zinc Dark Mode) ───────────────────

val BaseBackground = Color(0xFF09090B)   // True OLED Zinc Black
val SurfaceDark = Color(0xFF18181B)      // Elevated Zinc Surface
val SurfaceLighter = Color(0xFF27272A)   // Floating Card Surface
val BorderColor = Color(0xFF3F3F46)      // Muted Zinc Border

// ── Text Colors ─────────────────────────────────────────────────────

val TextPrimary = Color(0xFFFAFAFA)      // Slate White
val TextSecondary = Color(0xFFA1A1AA)    // Muted Zinc Steel
val TextMuted = Color(0xFF71717A)        // Deep Zinc Dust

// ── Ghostly White Light Mode Palette ─────────────────────────────────

val LightBackground = Color(0xFFF8FAFC)  // Crisp Slate White
val LightSurface = Color(0xFFFFFFFF)     // Pure Glass Surface
val LightBorder = Color(0xFFE2E8F0)      // Slate Border
val LightTextPrimary = Color(0xFF0F172A) // Deep Navy Primary
val LightTextSecondary = Color(0xFF475569) // Muted Slate Support
val LightTextMuted = Color(0xFF94A3B8)   // Ghostly Slate Dust

// ── Subject Tints (For Bento Cards) ─────────────────────────────────

val PhysicsTint = PrimaryBlue.copy(alpha = 0.12f)
val ChemistryTint = SuccessGreen.copy(alpha = 0.12f)
val MathematicsTint = AccentIndigo.copy(alpha = 0.12f)

// ── Claymorphism & Glass Effects (Ultra-Smooth) ─────────────────────

val GlassStroke = Color.White.copy(alpha = 0.08f)
val GlassHighlight = Color.White.copy(alpha = 0.04f)
val ShadowDark = Color.Black.copy(alpha = 0.8f)
val ClayShadowLight = Color.White.copy(alpha = 0.03f)
val ClayShadowDark = Color.Black.copy(alpha = 0.6f)

// ── Legacy / Refactoring Mapping ─────────────────────────────────────
val BackgroundBase = BaseBackground
val CardSurface = SurfaceDark
val ElevatedSurface = SurfaceLighter
val PrimaryText = TextPrimary
val SecondaryText = TextSecondary
val MutedText = TextMuted

val DeepBlack = BaseBackground
val SurfaceWhite = SurfaceDark
val PaperBackground = BaseBackground
val PrimaryViolet = PrimaryBlue
val PrimaryVioletTint = PhysicsTint
val PrimaryOrange = SecondaryCyan
val PrimaryOrangeTint = ChemistryTint
val SecondaryCoral = AccentIndigo
val SuccessGreenTint = SuccessGreen.copy(alpha = 0.12f)

val SoftGlass = Color.White.copy(alpha = 0.05f)
val ShadowColor = Color.Black.copy(alpha = 0.5f)