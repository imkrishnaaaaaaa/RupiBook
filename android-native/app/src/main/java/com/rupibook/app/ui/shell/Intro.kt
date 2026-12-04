package com.rupibook.app.ui.shell

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ChartColumnIncreasing
import com.composables.icons.lucide.CreditCard
import com.composables.icons.lucide.IndianRupee
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.PiggyBank
import com.composables.icons.lucide.ReceiptIndianRupee
import com.composables.icons.lucide.Wallet
import com.rupibook.app.ui.components.Feel
import com.rupibook.app.ui.components.rememberFeedback
import com.rupibook.app.ui.theme.Motion
import com.rupibook.app.ui.theme.reducedMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class)
private val LocalShared = staticCompositionLocalOf<SharedTransitionScope?> { null }
private val LocalIntro = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

/** The RupiBook mark: a thick ring with a thin ring inside, the same shape as the launcher icon. */
@Composable
fun RupiMark(size: Dp, color: Color, modifier: Modifier = Modifier) {
  Canvas(modifier.size(size).semantics { contentDescription = "RupiBook" }) {
    val s = this.size.minDimension
    // Launcher icon grid is 48 wide: outer ring from radius 14 to 20, inner ring from 6 to 8.
    drawCircle(color, radius = s * 17f / 48f, style = Stroke(s * 6f / 48f))
    drawCircle(color, radius = s * 7f / 48f, style = Stroke(s * 2f / 48f))
  }
}

/** Put on the page's own mark, so the splash mark glides into its place. Does nothing outside the intro. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.introMark(): Modifier {
  val shared = LocalShared.current ?: return this
  val scope = LocalIntro.current ?: return this
  return with(shared) {
    this@introMark.sharedBounds(rememberSharedContentState("rupi-mark"), scope, boundsTransform = { _, _ -> spring(dampingRatio = 0.85f, stiffness = 210f) })
  }
}

/** Slides a part of the page up as the splash leaves. Lower orders come first. Settled pages ignore it. */
@Composable
fun Modifier.introEnter(order: Int): Modifier {
  val scope = LocalIntro.current ?: return this
  val wait = 280 + order * 70
  return with(scope) {
    this@introEnter.animateEnterExit(
      enter = slideInVertically(tween(580, wait, Motion.EaseOut)) { it / 2 } + fadeIn(tween(430, wait)),
      exit = ExitTransition.None,
    )
  }
}

/**
 * Plays the splash once per app start, then shows [content]. A rotation does not replay it.
 * With "Remove animations" on, the app opens straight away.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Intro(signedIn: Boolean, content: @Composable () -> Unit) {
  val skip = reducedMotion()
  var playing by rememberSaveable { mutableStateOf(!skip) }
  SharedTransitionLayout {
    AnimatedContent(
      playing,
      transitionSpec = { fadeIn(tween(500, 190)) togetherWith fadeOut(tween(620)) using SizeTransform(clip = false) },
      label = "intro",
    ) { show ->
      CompositionLocalProvider(LocalShared provides this@SharedTransitionLayout, LocalIntro provides this) {
        if (show) Splash(short = signedIn) { playing = false } else content()
      }
    }
  }
}

private class Tile(val icon: ImageVector, val tint: Color, val x: Float, val y: Float, val turn: Float)

// Things from a money app, each in its own colour. Colour is allowed here because these are content, not app chrome.
private val TILES = listOf(
  Tile(Lucide.IndianRupee, Color(0xFFFFC145), -0.70f, -0.62f, -10f),
  Tile(Lucide.CreditCard, Color(0xFF6E9BFF), 0.72f, -0.48f, 12f),
  Tile(Lucide.ReceiptIndianRupee, Color(0xFFFF7EB0), -0.78f, 0.10f, 8f),
  Tile(Lucide.ChartColumnIncreasing, Color(0xFF4FD9C5), 0.80f, 0.22f, -8f),
  Tile(Lucide.PiggyBank, Color(0xFFFF9A5C), -0.42f, 0.70f, -14f),
  Tile(Lucide.Wallet, Color(0xFFB98CFF), 0.46f, 0.76f, 10f),
)

@Composable
private fun AnimatedVisibilityScope.Splash(short: Boolean, onDone: () -> Unit) {
  val play = rememberFeedback()
  val shown = remember { TILES.map { Animatable(0f) } }
  LaunchedEffect(Unit) {
    shown.forEachIndexed { i, a -> launch { delay(i * 70L); a.animateTo(1f, Motion.bounce()) } }
    // Signed in people open the app many times a day, so their splash is shorter.
    delay(if (short) 840 else 1380)
    play(Feel.TICK)
    onDone()
  }
  val float = rememberInfiniteTransition(label = "float")
  val drift by float.animateFloat(0f, 1f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "drift")
  Box(Modifier.fillMaxSize().background(Color.Black)) {
    TILES.forEachIndexed { i, t ->
      // Neighbours drift in opposite directions, so the group feels alive instead of moving as one block.
      val lift = (if (i % 2 == 0) drift else 1f - drift) * 6f
      Box(
        Modifier.align(Alignment.Center).offset(x = (t.x * 150).dp, y = (t.y * 230 - lift).dp)
          .animateEnterExit(
            exit = slideOut(tween(620, easing = Motion.EaseOut)) { IntOffset((t.x * it.width * 3).toInt(), (t.y * it.height * 3).toInt()) } +
              scaleOut(tween(620), targetScale = 1.5f) + fadeOut(tween(460)),
          )
          .graphicsLayer { val s = shown[i].value; scaleX = s; scaleY = s; alpha = s.coerceIn(0f, 1f); rotationZ = t.turn }
          .size(68.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFF1C1C1F)),
        contentAlignment = Alignment.Center,
      ) { Icon(t.icon, contentDescription = null, tint = t.tint, modifier = Modifier.size(32.dp)) }
    }
    RupiMark(104.dp, Color.White, Modifier.align(Alignment.Center).introMark())
  }
}
