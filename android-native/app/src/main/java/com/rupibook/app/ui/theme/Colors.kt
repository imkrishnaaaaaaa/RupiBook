package com.rupibook.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.Easing

/**
 * RupiBook Premium Color System
 * 
 * Based on soft-calm warm aesthetic with brand green (2CE0A7) as accent.
 * Dark-first design with warm neutrals.
 */

// ========================================================================
// BRAND ACCENT - The single accent color (sage green)
// ========================================================================
object Brand {
    val Green = Color(0xFF2CE0A7)           // Primary brand - vibrant but not harsh
    val GreenSoft = Color(0xFF25C094)        // Slightly muted for containers
    val GreenMuted = Color(0xFF1E9B76)       // Muted for subtle accents
    val GreenFaint = Color(0x1A2CE0A7)       // 10% opacity for backgrounds
}

// ========================================================================
// NEUTRAL PALETTE - Warm dark theme (soft-calm warm)
// ========================================================================
object NeutralDark {
    // Backgrounds - layered depth
    val Background = Color(0xFF0A0C11)           // Deepest - main background
    val BackgroundElevated = Color(0xFF101218)   // +1 elevation
    val Surface = Color(0xFF14171E)              // Cards, sheets
    val SurfaceElevated = Color(0xFF1A1D26)      // Modals, dialogs
    val SurfaceHover = Color(0xFF1E222C)         // Hover state
    val SurfacePressed = Color(0xFF232834)       // Pressed state
    
    // Borders & dividers
    val Border = Color(0xFF2A2E3A)               // Subtle borders (8% white)
    val BorderStrong = Color(0xFF3A3F4D)         // Stronger borders
    val Divider = Color(0xFF22252E)              // Hairline dividers
    
    // Text - never pure white/black
    val TextPrimary = Color(0xFFE8E8E8)          // Primary text (soft white)
    val TextSecondary = Color(0xFFB0B4BE)        // Secondary text
    val TextTertiary = Color(0xFF7A7E8A)         // Captions, hints
    val TextDisabled = Color(0xFF4A4E5A)         // Disabled text
    val TextOnBrand = Color(0xFF0A0C11)          // Text on brand green
    val TextOnSurface = Color(0xFFE8E8E8)        // Text on surface
    
    // Semantic
    val Error = Color(0xFFF46B6B)                // Softer red
    val ErrorContainer = Color(0xFF3A1A1A)       // Error background
    val Warning = Color(0xFFFFB84D)              // Amber warning
    val Success = Color(0xFF4CD97A)              // Success green
    val Info = Color(0xFF6DB3FF)                 // Info blue
}

object NeutralLight {
    // Backgrounds - warm off-white
    val Background = Color(0xFFFAFAF8)           // Warm off-white
    val BackgroundElevated = Color(0xFFFFFFFF)   // Pure white for cards
    val Surface = Color(0xFFFFFFFF)              // Pure white
    val SurfaceElevated = Color(0xFFF8F8F5)      // Slightly warmer
    val SurfaceHover = Color(0xFFF0F0EC)         // Hover
    val SurfacePressed = Color(0xFFE8E8E3)       // Pressed
    
    // Borders
    val Border = Color(0xFFE0E0D8)               // Subtle warm borders
    val BorderStrong = Color(0xFFD0D0C8)         // Stronger
    val Divider = Color(0xFFE8E8E0)              // Hairline
    
    // Text
    val TextPrimary = Color(0xFF1A1A18)          // Near black, warm
    val TextSecondary = Color(0xFF4A4A48)        // Secondary
    val TextTertiary = Color(0xFF7A7A78)         // Tertiary
    val TextDisabled = Color(0xFFB0B0AE)         // Disabled
    val TextOnBrand = Color(0xFFFFFFFF)          // On brand
    val TextOnSurface = Color(0xFF1A1A18)        // On surface
    
    // Semantic
    val Error = Color(0xFFD32F2F)
    val ErrorContainer = Color(0xFFFFEBEE)
    val Warning = Color(0xFFF57C00)
    val Success = Color(0xFF2E7D32)
    val Info = Color(0xFF0288D1)
}

// ========================================================================
// SPACING SCALE - Consistent 4dp base
// ========================================================================
object Spacing {
    val XS = 4.dp    // 4
    val SM = 8.dp    // 8
    val MD = 12.dp   // 12
    val LG = 16.dp   // 16
    val XL = 24.dp   // 24
    val XXL = 32.dp  // 32
    val XXXL = 48.dp // 48
    val XXXXL = 64.dp // 64
}

// ========================================================================
// BORDER RADIUS - Consistent radius scale
// ========================================================================
object Radius {
    val XS = 4.dp    // Chips, badges
    val SM = 8.dp    // Buttons, inputs
    val MD = 12.dp   // Cards
    val LG = 16.dp   // Large cards, sheets
    val XL = 24.dp   // Modals, dialogs
    val Full = 9999.dp // Pills, avatars
}

// ========================================================================
// SHADOWS - Soft, subtle elevation
// ========================================================================
object Elevation {
    val Level0 = 0.dp
    val Level1 = 1.dp   // Cards at rest
    val Level2 = 4.dp   // Hovered cards
    val Level3 = 8.dp   // Dropdowns, menus
    val Level4 = 16.dp  // Modals, dialogs
    val Level5 = 24.dp  // Sheets, bottom sheets
}

// ========================================================================
// ANIMATION - Subtle, calm transitions
// ========================================================================
object Motion {
    val Fast: Int = 150      // Micro-interactions
    val Normal: Int = 200    // Standard transitions
    val Slow: Int = 300      // Page transitions
    val Easing = androidx.compose.animation.core.FastOutSlowInEasing
}