package com.rupibook.app.ui.components

import androidx.compose.ui.unit.dp
import com.rupibook.app.ui.theme.RupiColors
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

/**
 * Frosted glass: blur what is behind, then a light tint so text on top stays readable.
 * Real blur needs Android 12. Older phones get the fallback tint, solid enough to read on.
 */
fun glassStyle(c: RupiColors) = HazeStyle(
  backgroundColor = c.bg,
  tint = HazeTint(c.surface.copy(alpha = if (c.isDark) 0.55f else 0.6f)),
  blurRadius = 24.dp,
  noiseFactor = 0.06f,
  fallbackTint = HazeTint(c.surface.copy(alpha = 0.94f)),
)
