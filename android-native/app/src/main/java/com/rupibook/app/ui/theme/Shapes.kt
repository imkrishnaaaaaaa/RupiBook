package com.rupibook.app.ui.theme

import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Premium Shape System
 * 
 * Consistent radius scale following soft-calm aesthetic
 * Generous rounding for warm, approachable feel
 */

val Shapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),   // Chips, badges, tags
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),        // Buttons, FABs, inputs
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),      // Cards, dialogs
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),       // Sheets, modals
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)   // Bottom sheets, full-screen modals
)

// Additional custom shapes for specific use cases
object CustomShapes {
    val Pill = androidx.compose.foundation.shape.RoundedCornerShape(9999.dp)   // Pills, tags, avatars
    val Circle = androidx.compose.foundation.shape.CircleShape                 // Avatars, FABs
    val Card = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)     // Premium cards
    val Sheet = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)    // Bottom sheets
    val Modal = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)    // Dialogs, modals
    val Input = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)    // Text fields
    val Button = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)   // Buttons
    val Chip = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)      // Chips, badges
    val Tag = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)       // Small tags
}