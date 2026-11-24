package com.rupibook.app.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Dark Color Scheme - Soft Calm Warm
private val DarkColorScheme = darkColorScheme(
    // Brand
    primary = Color(0xFF2CE0A7),           // Brand Green
    onPrimary = Color(0xFF0A0C11),
    primaryContainer = Color(0xFF1E9B76),
    onPrimaryContainer = Color(0xFFFAFAFA),
    
    // Secondary
    secondary = Color(0xFF2CE0A7),
    onSecondary = Color(0xFF0A0C11),
    secondaryContainer = Color(0xFF14171E),
    onSecondaryContainer = Color(0xFFE8E8E8),
    
    // Tertiary (for accents)
    tertiary = Color(0xFF6DB3FF),
    onTertiary = Color(0xFF0A0C11),
    tertiaryContainer = Color(0xFF1A1D24),
    onTertiaryContainer = Color(0xFFB0B4BE),
    
    // Surface hierarchy
    surface = Color(0xFF14171E),           // Main surface
    onSurface = Color(0xFFE8E8E8),
    surfaceVariant = Color(0xFF1A1D24),
    onSurfaceVariant = Color(0xFFB0B4BE),
    
    // Background
    background = Color(0xFF0A0C11),
    onBackground = Color(0xFFF0F0F0),
    
    // Error
    error = Color(0xFFF46B6B),
    onError = Color(0xFF0A0C11),
    errorContainer = Color(0xFF3A1A1A),
    onErrorContainer = Color(0xFFF46B6B),
    
    // Outline
    outline = Color(0xFF2A2E3A),
    outlineVariant = Color(0xFF22252E),
    
    // Inverse
    inverseSurface = Color(0xFFF0F0F0),
    inverseOnSurface = Color(0xFF0A0C11),
    
    // Other
    scrim = Color.Black,
    surfaceTint = Color(0xFF2CE0A7)
)

// Light Color Scheme - Warm Soft
private val LightColorScheme = lightColorScheme(
    // Brand
    primary = Color(0xFF00A86B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB7E4C7),
    onPrimaryContainer = Color(0xFF002E14),
    
    secondary = Color(0xFF00A86B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0F0EC),
    onSecondaryContainer = Color(0xFF1A1A18),
    
    tertiary = Color(0xFF0288D1),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE8F0FE),
    onTertiaryContainer = Color(0xFF001D35),
    
    surface = Color.White,
    onSurface = Color(0xFF1A1A18),
    surfaceVariant = Color(0xFFF0F0EC),
    onSurfaceVariant = Color(0xFF4A4A48),
    
    background = Color(0xFFFAFAF8),
    onBackground = Color(0xFF1A1A18),
    
    error = Color(0xFFD32F2F),
    onError = Color.White,
    errorContainer = Color(0xFFFFEBEE),
    onErrorContainer = Color(0xFFD32F2F),
    
    outline = Color(0xFFE0E0D8),
    outlineVariant = Color(0xFFE8E8E0),
    
    inverseSurface = Color(0xFF1A1A18),
    inverseOnSurface = Color.White,
    
    scrim = Color.Black,
    surfaceTint = Color(0xFF00A86B)
)

@Composable
fun RupiBookTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    val context = LocalContext.current
    SideEffect {
        val window = (context as? androidx.appcompat.app.AppCompatActivity)?.window ?: return@SideEffect
        val isDark = darkTheme
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
        window.setStatusBarColor(colorScheme.background.toArgb())
        window.setNavigationBarColor(colorScheme.background.toArgb())
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}