package com.rupibook.app.ui.shell

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ShieldCheck
import com.rupibook.app.ui.components.CategoryBadge
import com.rupibook.app.ui.components.Feel
import com.rupibook.app.ui.components.PrimaryButton
import com.rupibook.app.ui.components.pressable
import com.rupibook.app.ui.components.rememberFeedback
import com.rupibook.app.ui.theme.Motion
import com.rupibook.app.ui.theme.Radius
import com.rupibook.app.ui.theme.RupiType
import com.rupibook.app.ui.theme.Space
import com.rupibook.app.ui.theme.reducedMotion
import com.rupibook.app.ui.theme.rupi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private class Slide(val title: String, val text: String, val art: @Composable (Boolean) -> Unit)

// Each line must stay true to what the app does today. Split with friends joins once splits exist.
private val SLIDES = listOf(
  Slide("Every rupee, logged", "Add a spend in seconds. Your month adds itself up.") { LoggedArt(it) },
  Slide("Cards that pay you back", "See the rewards on each card and which card to use where.") { CardArt(it) },
  Slide("Watch your money grow", "SIPs, FDs and bonds in one place, with your gains worked out.") { GrowArt(it) },
  Slide("Private and synced", "Your data stays in your own account and syncs with the web app.") { PrivateArt(it) },
)

/**
 * The welcome story, shown once per phone after the first sign in. It sits on top of Home, so the last
 * button can open a hole that grows until Home is all that is left.
 */
@Composable
fun WelcomeStory(onDone: () -> Unit) {
  val c = rupi
  val pager = rememberPagerState { SLIDES.size }
  val scope = rememberCoroutineScope()
  val play = rememberFeedback()
  val still = reducedMotion()
  val hole = remember { Animatable(0f) }
  var origin by remember { mutableStateOf(Offset.Zero) }
  val last = pager.currentPage == SLIDES.lastIndex
  fun finish() {
    if (hole.value > 0f) return
    play(Feel.TICK)
    if (still) { onDone(); return }
    scope.launch {
      hole.snapTo(0.001f)
      hole.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
      onDone()
    }
  }
  BackHandler(enabled = pager.currentPage > 0) { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }

  Column(
    Modifier.fillMaxSize()
      .drawWithContent {
        if (hole.value <= 0f) drawContent()
        else {
          // Full size is the distance to the farthest corner, so the hole ends exactly as the story is gone.
          val far = listOf(Offset.Zero, Offset(size.width, 0f), Offset(0f, size.height), Offset(size.width, size.height)).maxOf { (it - origin).getDistance() }
          clipPath(Path().apply { addOval(Rect(origin, far * hole.value)) }, ClipOp.Difference) { this@drawWithContent.drawContent() }
        }
      }
      // Home sits under the story, so stray taps must stop here.
      .pointerInput(Unit) { detectTapGestures { } }
      .background(c.bg).systemBarsPadding(),
  ) {
    Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = Space.xl), contentAlignment = Alignment.CenterEnd) {
      if (!last) Text("Skip", style = RupiType.bodyStrong, color = c.text2, modifier = Modifier.pressable({ finish() }).padding(Space.sm))
    }
    HorizontalPager(pager, Modifier.weight(1f)) { page ->
      val s = SLIDES[page]
      // Once a slide has been seen it stays drawn, so swiping back does not replay it.
      var seen by remember { mutableStateOf(false) }
      LaunchedEffect(pager.settledPage) { if (pager.settledPage == page) seen = true }
      Column(Modifier.fillMaxSize().padding(horizontal = Space.xl)) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { s.art(seen) }
        AnimatedVisibility(seen, enter = rise(0)) { Text(s.title, style = RupiType.headline, color = c.text1) }
        AnimatedVisibility(seen, enter = rise(1)) {
          Text(s.text, style = RupiType.body, color = c.text2, minLines = 2, modifier = Modifier.padding(top = Space.sm, bottom = Space.xl))
        }
      }
    }
    PathDots(pager.currentPage + pager.currentPageOffsetFraction, Modifier.padding(horizontal = Space.xl, vertical = Space.lg))
    PrimaryButton(
      text = if (last) "Start" else "Next",
      modifier = Modifier.padding(horizontal = Space.xl).onGloballyPositioned { origin = it.boundsInRoot().center },
      onClick = { if (last) finish() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
    )
    Spacer(Modifier.height(Space.xl))
  }
}

/**
 * The story pictures playing on their own, for the empty top of the sign in page. Each picture replays as it comes in.
 * Screen readers skip it, the page text already says the same. Hidden when the keyboard leaves no room.
 */
@Composable
fun StoryReel(modifier: Modifier = Modifier) {
  val c = rupi
  val still = reducedMotion()
  // A long run of pages that wraps, so the reel always moves forward instead of rewinding from the last slide.
  val pager = rememberPagerState(initialPage = 500 * SLIDES.size) { 1000 * SLIDES.size }
  LaunchedEffect(pager.settledPage, still) {
    if (still) return@LaunchedEffect
    delay(3800)
    pager.animateScrollToPage(pager.settledPage + 1, animationSpec = tween(700, easing = FastOutSlowInEasing))
  }
  BoxWithConstraints(modifier.fillMaxWidth().clearAndSetSemantics {}) {
    if (maxHeight < 220.dp) return@BoxWithConstraints
    Column {
      HorizontalPager(pager, Modifier.weight(1f)) { page ->
        val s = SLIDES[page % SLIDES.size]
        var seen by remember { mutableStateOf(false) }
        LaunchedEffect(pager.settledPage) { if (pager.settledPage == page) seen = true }
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
          Box(Modifier.weight(1f).fillMaxWidth().fitHeight(), contentAlignment = Alignment.Center) { s.art(seen || still) }
          Text(s.title, style = RupiType.bodyStrong, color = c.text2, modifier = Modifier.padding(top = Space.md))
        }
      }
      PathDots(pager.currentPage % SLIDES.size + pager.currentPageOffsetFraction, Modifier.padding(vertical = Space.md))
    }
  }
}

/** Shrinks the content evenly when it is taller than the room it gets, so a picture is never cut. */
private fun Modifier.fitHeight() = layout { measurable, constraints ->
  val p = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
  val s = if (constraints.hasBoundedHeight && p.height > constraints.maxHeight) constraints.maxHeight.toFloat() / p.height else 1f
  val h = if (constraints.hasBoundedHeight) constraints.maxHeight else p.height
  layout(p.width, h) { p.placeWithLayer(0, (h - p.height) / 2) { scaleX = s; scaleY = s } }
}

private fun rise(order: Int) =slideInVertically(tween(480, 120 + order * 90, Motion.EaseOut)) { it / 2 } + fadeIn(tween(360, 120 + order * 90))

/** A dotted path with one dot per slide and a bigger dot that travels along it as you swipe. */
@Composable
private fun PathDots(at: Float, modifier: Modifier = Modifier) {
  val c = rupi
  Canvas(modifier.fillMaxWidth().height(16.dp).semantics { contentDescription = "Slide ${Math.round(at) + 1} of ${SLIDES.size}" }) {
    val y = size.height / 2
    val stops = SLIDES.indices.map { size.width * (0.5f + it) / SLIDES.size }
    var x = stops.first()
    while (x < stops.last()) { drawCircle(c.surface3, 1.5.dp.toPx(), Offset(x, y)); x += 8.dp.toPx() }
    stops.forEach { drawCircle(c.text3, 3.dp.toPx(), Offset(it, y)) }
    val i = at.toInt().coerceIn(0, SLIDES.lastIndex)
    val next = (i + 1).coerceAtMost(SLIDES.lastIndex)
    drawCircle(c.text1, 6.dp.toPx(), Offset(lerp(stops[i], stops[next], at - i), y))
  }
}

private fun inr(n: Int) = "₹" + NumberFormat.getIntegerInstance(Locale("en", "IN")).format(n)

/** Three spends drop in one by one and the month total counts up to their sum. */
@Composable
private fun LoggedArt(play: Boolean) {
  val c = rupi
  val rows = listOf(Triple("Coffee", "Blue Tokai", 180), Triple("Groceries", "Big Basket", 1240), Triple("Fuel", "Indian Oil", 2000))
  val total by animateIntAsState(if (play) rows.sumOf { it.third } else 0, tween(900, 450, Motion.EaseOut), label = "total")
  Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
    Text("This month", style = RupiType.caption, color = c.text2)
    Text(inr(total), style = RupiType.hero, color = c.text1, modifier = Modifier.padding(bottom = Space.md))
    rows.forEachIndexed { i, (cat, shop, amt) ->
      AnimatedVisibility(play, enter = slideInVertically(Motion.bounce()) { -it } + fadeIn(tween(Motion.SMALL, i * 140))) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.control)).background(c.surface).padding(Space.md),
          verticalAlignment = Alignment.CenterVertically) {
          CategoryBadge(cat, 36.dp)
          Column(Modifier.weight(1f).padding(horizontal = Space.md)) {
            Text(shop, style = RupiType.bodyStrong, color = c.text1)
            Text(cat, style = RupiType.caption, color = c.text2)
          }
          Text(inr(amt), style = RupiType.money, color = c.text1)
        }
      }
    }
  }
}

/** A dark card with a band of light sliding across it, then the reward lines. */
@Composable
private fun CardArt(play: Boolean) {
  val c = rupi
  val shine = rememberInfiniteTransition(label = "shine")
  val sweep by shine.animateFloat(-0.6f, 1.6f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "sweep")
  Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.md)) {
    Box(
      Modifier.fillMaxWidth().aspectRatio(1.586f).clip(RoundedCornerShape(Radius.card))
        .background(Brush.linearGradient(listOf(Color(0xFF2A2A2E), Color(0xFF0A0A0A))))
        .drawWithContent {
          drawContent()
          val x = size.width * sweep
          drawRect(Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent),
            start = Offset(x - size.width * 0.3f, 0f), end = Offset(x + size.width * 0.3f, size.height)))
        }
        .padding(Space.xl),
    ) {
      RupiMark(32.dp, Color.White, Modifier.align(Alignment.TopStart))
      Text("Rewards card", style = RupiType.bodyStrong, color = Color.White, modifier = Modifier.align(Alignment.TopEnd))
      Text("••••  4821", style = RupiType.title, color = Color.White, modifier = Modifier.align(Alignment.BottomStart))
    }
    listOf("5% back on food orders", "1% back on everything else").forEachIndexed { i, line ->
      AnimatedVisibility(play, enter = slideInVertically(tween(420, 300 + i * 150, Motion.EaseOut)) { it } + fadeIn(tween(300, 300 + i * 150))) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(Modifier.size(24.dp).clip(CircleShape).background(c.surface2), contentAlignment = Alignment.Center) {
            Icon(Lucide.Check, contentDescription = null, tint = c.text1, modifier = Modifier.size(14.dp))
          }
          Text(line, style = RupiType.bodyStrong, color = c.text1, modifier = Modifier.padding(start = Space.md))
        }
      }
    }
  }
}

/** A growth line that draws itself from left to right, with the two holdings it adds up. */
@Composable
private fun GrowArt(play: Boolean) {
  val c = rupi
  val drawn = remember { Animatable(0f) }
  LaunchedEffect(play) { if (play) drawn.animateTo(1f, tween(1300, 200, Motion.EaseOut)) }
  // Points as share of width and height, rising with small dips like a real fund.
  val pts = listOf(0f to 0.92f, 0.16f to 0.8f, 0.3f to 0.84f, 0.46f to 0.6f, 0.6f to 0.64f, 0.76f to 0.36f, 0.88f to 0.3f, 1f to 0.08f)
  Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.md)) {
    Row(horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
      listOf("SIP" to 240000, "FD" to 100000).forEachIndexed { i, (k, v) ->
        AnimatedVisibility(play, enter = scaleIn(Motion.bounce(), 0.7f) + fadeIn(tween(Motion.SMALL, 900 + i * 120))) {
          Column(Modifier.clip(RoundedCornerShape(Radius.control)).background(c.surface).padding(horizontal = Space.lg, vertical = Space.md)) {
            Text(k, style = RupiType.caption, color = c.text2)
            Text(inr(v), style = RupiType.money, color = c.text1)
          }
        }
      }
    }
    // Inset so the round line ends are not cut at the edges.
    Canvas(Modifier.fillMaxWidth().height(180.dp).padding(horizontal = 4.dp, vertical = 4.dp)) {
      val line = Path()
      pts.forEachIndexed { i, (x, y) -> if (i == 0) line.moveTo(x * size.width, y * size.height) else line.lineTo(x * size.width, y * size.height) }
      val fill = Path().apply { addPath(line); lineTo(size.width, size.height); lineTo(0f, size.height); close() }
      // Revealing a fixed path with a clip keeps the shape still while it draws, instead of the line bending as it grows.
      clipRect(right = size.width * drawn.value) {
        drawPath(fill, Brush.verticalGradient(listOf(c.chartTo.copy(alpha = 0.28f), Color.Transparent)))
        drawPath(line, Brush.horizontalGradient(listOf(c.chartFrom, c.chartTo)), style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
      }
    }
  }
}

/** A lock that turns into a shield with a check, once the slide is in view. */
@Composable
private fun PrivateArt(play: Boolean) {
  val c = rupi
  var safe by remember { mutableStateOf(false) }
  LaunchedEffect(play) { if (play) { delay(700); safe = true } }
  Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.lg)) {
    Box(Modifier.size(132.dp).clip(CircleShape).background(c.surface), contentAlignment = Alignment.Center) {
      AnimatedContent(safe, label = "safe",
        transitionSpec = { (scaleIn(Motion.bounce(), 0.5f) + fadeIn(tween(Motion.PRESS))) togetherWith fadeOut(tween(Motion.PRESS)) },
      ) { ok -> StoryIcon(if (ok) Lucide.ShieldCheck else Lucide.Lock) }
    }
    listOf("Only you can see it", "Same data on phone and web").forEachIndexed { i, line ->
      AnimatedVisibility(safe, enter = fadeIn(tween(300, 200 + i * 150)) + slideInVertically(tween(420, 200 + i * 150, Motion.EaseOut)) { it }) {
        Text(line, style = RupiType.bodyStrong, color = c.text1)
      }
    }
  }
}

@Composable
private fun StoryIcon(icon: ImageVector) = Icon(icon, contentDescription = null, tint = rupi.text1, modifier = Modifier.size(56.dp))
