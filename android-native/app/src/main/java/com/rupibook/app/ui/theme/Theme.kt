package com.rupibook.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rupibook.app.R

// Tokens copied from the web app (app/src/index.css). Change both together.
@Immutable
data class RupiColors(
  val bg: Color, val surface: Color, val surface2: Color, val surface3: Color,
  val line: Color, val lineStrong: Color,
  val text1: Color, val text2: Color, val text3: Color,
  val brand: Color, val brandStrong: Color, val brandTint: Color, val onBrand: Color,
  val danger: Color, val dangerTint: Color, val warning: Color, val info: Color,
  val isDark: Boolean,
)

val DarkColors = RupiColors(
  bg = Color(0xFF0A0C11), surface = Color(0xFF12151C), surface2 = Color(0xFF191D26), surface3 = Color(0xFF222734),
  line = Color.White.copy(alpha = 0.07f), lineStrong = Color.White.copy(alpha = 0.14f),
  text1 = Color(0xFFF0F2F5), text2 = Color(0xFF9BA2AE), text3 = Color(0xFF838A97),
  brand = Color(0xFF2CE0A7), brandStrong = Color(0xFF6FF0CC), brandTint = Color(0xFF2CE0A7).copy(alpha = 0.12f), onBrand = Color(0xFF06281D),
  danger = Color(0xFFFF6369), dangerTint = Color(0xFFFF6369).copy(alpha = 0.13f), warning = Color(0xFFFFB224), info = Color(0xFF62A6FF),
  isDark = true,
)

val LightColors = RupiColors(
  bg = Color(0xFFF6F6F3), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFF1F1EC), surface3 = Color(0xFFE8E8E2),
  line = Color(0xFF16181D).copy(alpha = 0.08f), lineStrong = Color(0xFF16181D).copy(alpha = 0.16f),
  // Every text colour here passes 4.5 to 1 on the page (WCAG AA). Same values as app/src/index.css.
  text1 = Color(0xFF16181D), text2 = Color(0xFF565D68), text3 = Color(0xFF686E79),
  brand = Color(0xFF06795A), brandStrong = Color(0xFF05664C), brandTint = Color(0xFF0C9F76).copy(alpha = 0.10f), onBrand = Color.White,
  danger = Color(0xFFC0313B), dangerTint = Color(0xFFC0313B).copy(alpha = 0.10f), warning = Color(0xFFB97A0A), info = Color(0xFF256FD4),
  isDark = false,
)

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun variable(res: Int, w: Int) = Font(res, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
val Display = FontFamily(variable(R.font.space_grotesk, 500), variable(R.font.space_grotesk, 600), variable(R.font.space_grotesk, 700))
val Body = FontFamily(variable(R.font.inter, 400), variable(R.font.inter, 500), variable(R.font.inter, 600))

// Three sizes per screen at most: display for money, title, body. Caption for small meta text.
object RupiType {
  private const val TNUM = "tnum"
  val hero = TextStyle(fontFamily = Display, fontWeight = FontWeight(600), fontSize = 40.sp, lineHeight = 44.sp, fontFeatureSettings = TNUM, letterSpacing = (-0.8).sp)
  val amount = TextStyle(fontFamily = Display, fontWeight = FontWeight(600), fontSize = 28.sp, lineHeight = 32.sp, fontFeatureSettings = TNUM, letterSpacing = (-0.4).sp)
  val title = TextStyle(fontFamily = Display, fontWeight = FontWeight(600), fontSize = 18.sp, lineHeight = 24.sp)
  val body = TextStyle(fontFamily = Body, fontWeight = FontWeight(400), fontSize = 15.sp, lineHeight = 21.sp)
  val bodyStrong = body.copy(fontWeight = FontWeight(500))
  val money = TextStyle(fontFamily = Display, fontWeight = FontWeight(500), fontSize = 15.sp, lineHeight = 21.sp, fontFeatureSettings = TNUM)
  val caption = TextStyle(fontFamily = Body, fontWeight = FontWeight(500), fontSize = 13.sp, lineHeight = 17.sp)
  /** Tab labels, chart axis labels, badges. The smallest text in the app. */
  val micro = TextStyle(fontFamily = Body, fontWeight = FontWeight(500), fontSize = 11.sp, lineHeight = 14.sp)
  /** The amount being typed on the Add screen. */
  val entry = TextStyle(fontFamily = Display, fontWeight = FontWeight(600), fontSize = 44.sp, lineHeight = 48.sp, fontFeatureSettings = TNUM, letterSpacing = (-0.8).sp)
  /** Number keys on the keypad. */
  val keypad = TextStyle(fontFamily = Display, fontWeight = FontWeight(600), fontSize = 23.sp, lineHeight = 28.sp, fontFeatureSettings = TNUM)
}

// Material parts (dialogs, date and time pickers, text buttons) read MaterialTheme, not RupiType.
// Same sizes as Material, brand fonts, and the app's own styles where they overlap.
private val base = androidx.compose.material3.Typography()
private val MaterialType = androidx.compose.material3.Typography(
  displayLarge = base.displayLarge.copy(fontFamily = Display), displayMedium = base.displayMedium.copy(fontFamily = Display),
  displaySmall = base.displaySmall.copy(fontFamily = Display), headlineLarge = base.headlineLarge.copy(fontFamily = Display),
  headlineMedium = base.headlineMedium.copy(fontFamily = Display), headlineSmall = base.headlineSmall.copy(fontFamily = Display),
  titleLarge = RupiType.title, titleMedium = base.titleMedium.copy(fontFamily = Body), titleSmall = base.titleSmall.copy(fontFamily = Body),
  bodyLarge = RupiType.body, bodyMedium = base.bodyMedium.copy(fontFamily = Body), bodySmall = base.bodySmall.copy(fontFamily = Body),
  labelLarge = RupiType.bodyStrong, labelMedium = base.labelMedium.copy(fontFamily = Body), labelSmall = base.labelSmall.copy(fontFamily = Body),
)
private val MaterialShapes = androidx.compose.material3.Shapes(
  extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp), small = androidx.compose.foundation.shape.RoundedCornerShape(Radius.control),
  medium = androidx.compose.foundation.shape.RoundedCornerShape(Radius.card), large = androidx.compose.foundation.shape.RoundedCornerShape(Radius.card),
  extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(Radius.sheet),
)

object Space { val xs = 4.dp; val sm = 8.dp; val md = 12.dp; val lg = 16.dp; val xl = 24.dp; val xxl = 32.dp; val xxxl = 48.dp }
object Radius { val card = 20.dp; val sheet = 28.dp; val control = 14.dp }

object Motion {
  // Same curve as the web app's --ease-out.
  val EaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
  const val PRESS = 150
  const val SMALL = 220
  const val PAGE = 300
  // Web spring stiffness 500, damping 40 gives a damping ratio of about 0.9.
  fun <T> pill() = spring<T>(dampingRatio = 0.9f, stiffness = 500f)
  fun <T> press() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
}

val LocalRupi = staticCompositionLocalOf { DarkColors }

enum class ThemeMode { SYSTEM, DARK, LIGHT }

@Composable
fun RupiTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
  val dark = when (mode) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.DARK -> true; ThemeMode.LIGHT -> false }
  val c = if (dark) DarkColors else LightColors
  val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
    primary = c.brand, onPrimary = c.onBrand, background = c.bg, onBackground = c.text1,
    surface = c.surface, onSurface = c.text1, surfaceVariant = c.surface2, onSurfaceVariant = c.text2,
    surfaceContainerLow = c.surface, surfaceContainer = c.surface, surfaceContainerHigh = c.surface2,
    outline = c.lineStrong, outlineVariant = c.line, error = c.danger,
  )
  CompositionLocalProvider(LocalRupi provides c) {
    MaterialTheme(colorScheme = scheme, typography = MaterialType, shapes = MaterialShapes, content = content)
  }
}

val rupi: RupiColors @Composable get() = LocalRupi.current
