package com.rupibook.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.ui.components.ChipRail
import com.rupibook.app.ui.components.safeLaunch
import com.rupibook.app.ui.components.FieldLabel
import com.rupibook.app.ui.components.WhenPicker
import com.rupibook.app.data.local.entity.AccountEntity
import com.rupibook.app.data.local.entity.ExpenseEntity
import com.rupibook.app.finance.DupFacts
import com.rupibook.app.ui.components.PrimaryButton
import com.rupibook.app.ui.components.ToastState
import com.rupibook.app.ui.components.money
import com.rupibook.app.ui.components.pressable
import com.rupibook.app.ui.theme.Motion
import com.rupibook.app.ui.theme.Radius
import com.rupibook.app.ui.theme.RupiType
import com.rupibook.app.ui.theme.Space
import com.rupibook.app.ui.theme.rupi
import kotlinx.coroutines.launch
import java.util.UUID


/** Pure input rule, kept separate so it is easy to test: up to 7 rupee digits and 2 paise digits. */
fun typeKey(current: String, key: String): String = when (key) {
  "back" -> current.dropLast(1)
  "." -> if ('.' in current) current else (current.ifEmpty { "0" } + ".")
  else -> {
    val next = if (current == "0") key else current + key
    val (r, p) = next.split('.').let { it[0] to it.getOrNull(1) }
    if (r.length > 7 || (p != null && p.length > 2)) current else next
  }
}

/** Same rule as the keypad for typed amounts: up to 7 rupee digits and 2 paise digits, else keep the old text. */
fun cleanAmount(new: String, old: String): String = if (Regex("^\\d{0,7}(\\.\\d{0,2})?$").matches(new)) new else old

fun toPaise(text: String): Long = text.toBigDecimalOrNull()?.movePointRight(2)?.toLong() ?: 0L

@Composable
fun AddScreen(data: BookData, toast: ToastState, contentPadding: PaddingValues, onAddAccount: () -> Unit) {
  val c = rupi
  val f = RupiBookApplication.instance.container.finance
  val scope = rememberCoroutineScope()
  var amount by rememberSaveable { mutableStateOf("") }
  // Saveable, so a rotation never files the amount under a reset category.
  var cat by rememberSaveable { mutableStateOf<UUID?>(null) }
  var src by rememberSaveable { mutableStateOf<UUID?>(null) }
  var mode by rememberSaveable { mutableStateOf<UUID?>(null) }
  var acct by rememberSaveable { mutableStateOf<UUID?>(null) }
  var note by rememberSaveable { mutableStateOf("") }
  // null means "now", read fresh at save time so an idle screen never saves an old clock.
  var whenMs by rememberSaveable { mutableStateOf<Long?>(null) }
  // Blocks a second tap while the first save is still running, so one tap is one expense.
  var saving by remember { mutableStateOf(false) }
  var copy by remember { mutableStateOf<Pair<ExpenseEntity, Int>?>(null) }
  LaunchedEffect(data.categories) { if (cat == null || data.category(cat) == null) cat = data.categories.firstOrNull()?.id }
  val sources = data.sources.filter { it.categoryId == null || it.categoryId == cat }
  val paise = toPaise(amount)
  // Same rules as the web app: a source and a payment mode are needed when any exist.
  val blocker = when {
    paise <= 0 -> "Enter an amount"
    cat == null -> "Pick a category"
    sources.isNotEmpty() && sources.none { it.id == src } -> "Pick where"
    data.modes.isNotEmpty() && mode == null -> "Pick how you paid"
    else -> null
  }

  fun save() {
    if (saving || blocker != null) return
    saving = true
    val at = whenMs ?: System.currentTimeMillis()
    scope.safeLaunch(toast, finally = { saving = false }) {
      run {
        val id = f.saveExpense(null, paise, cat!!, src, mode, note, kotlinx.datetime.Instant.fromEpochMilliseconds(at), acct)
        val saved = paise
        amount = ""; note = ""; whenMs = null; copy = null
        toast.show("Saved ${money(saved)}", "Undo" to { f.deleteExpense(id) })
      }
    }
  }

  // Three parts: the amount stays fixed on top, only the options scroll, the keypad stays at the bottom.
  Column(Modifier.fillMaxSize().padding(contentPadding)) {
      AnimatedContent(
        targetState = if (amount.isEmpty()) "₹0" else "₹" + amount, label = "amount",
        transitionSpec = { (slideInVertically(tween(Motion.SMALL, easing = Motion.EaseOut)) { it / 3 } + fadeIn()) togetherWith fadeOut(tween(Motion.PRESS)) },
        modifier = Modifier.fillMaxWidth().padding(vertical = Space.md),
      ) { Text(it, style = RupiType.entry, color = if (amount.isEmpty()) c.text3 else c.text1, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
    Box(Modifier.weight(1f)) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
      FieldLabel("Category", required = true)
      ChipRail(data.categories, { it.id == cat }, { it.name }, { cat = it.id; src = null })
      if (sources.isNotEmpty()) {
        FieldLabel("Where", required = true)
        ChipRail(sources, { it.id == src }, { it.name }, { src = if (src == it.id) null else it.id })
      }
      if (data.modes.isNotEmpty()) {
        FieldLabel("Paid via", required = true)
        ChipRail(data.modes, { it.id == mode }, { it.name }, { mode = if (mode == it.id) null else it.id })
      }
      FieldLabel("Paid from")
      ChipRail(data.accounts.map<AccountEntity, AccountEntity?> { it } + null, { it != null && it.id == acct }, { it?.name ?: "+ Add account" }, {
        if (it == null) onAddAccount() else acct = if (acct == it.id) null else it.id
      })
      Box(Modifier.padding(Space.lg).fillMaxWidth().clip(RoundedCornerShape(Radius.control)).background(c.surface).padding(Space.lg)) {
        if (note.isEmpty()) Text("Add a note, #tags become tags", style = RupiType.body, color = c.text3)
        BasicTextField(note, { note = it }, textStyle = RupiType.body.copy(color = c.text1), cursorBrush = SolidColor(c.brand), modifier = Modifier.fillMaxWidth())
      }
      // Room under the floating time pill, so the note can scroll clear of it.
      Spacer(Modifier.height(Space.xxxl))
    }
    WhenPicker(whenMs, { whenMs = it }, Modifier.align(Alignment.BottomEnd).padding(Space.lg), floating = true)
    }
    Keypad { amount = typeKey(amount, it) }
    PrimaryButton(
      blocker ?: "Save ${money(paise)}",
      enabled = blocker == null && !saving, loading = saving,
      modifier = Modifier.padding(horizontal = Space.lg, vertical = Space.md),
      onClick = {
        if (saving) return@PrimaryButton
        saving = true
        val at = whenMs ?: System.currentTimeMillis()
        scope.safeLaunch(toast) {
          // Unlock only around the check. save() locks again for the real write.
          val found = try { f.likelyCopy(DupFacts(paise, at, cat, mode, src, acct), null) } finally { saving = false }
          if (found == null) save() else copy = found
        }
      },
    )
  }
  copy?.let { (e, score) -> DuplicateDialog(e, score, data, onSave = { save() }, onCancel = { copy = null }) }
}

/** Shown when a new expense looks like one already saved. The user decides, the app never blocks. */
@Composable
fun DuplicateDialog(e: ExpenseEntity, score: Int, data: BookData, onSave: () -> Unit, onCancel: () -> Unit) {
  val c = rupi
  androidx.compose.material3.AlertDialog(
    onDismissRequest = onCancel, containerColor = c.surface,
    title = { Text("This looks like a copy", style = RupiType.title, color = c.text1) },
    text = {
      Column {
        Text("$score% match with an expense you already saved:", style = RupiType.body, color = c.text2)
        Spacer(Modifier.height(Space.md))
        Text("${money(e.amount)} on ${data.category(e.categoryId)?.name ?: "Other"}", style = RupiType.bodyStrong, color = c.text1)
        Text(com.rupibook.app.ui.components.whenLabel(e.spentAt.toEpochMilliseconds()) +
          listOfNotNull(data.source(e.sourceId)?.name, data.mode(e.paymentModeId)?.name).joinToString("") { ", $it" },
          style = RupiType.caption, color = c.text2)
      }
    },
    confirmButton = { androidx.compose.material3.TextButton(onSave) { Text("Save anyway", color = c.brand) } },
    dismissButton = { androidx.compose.material3.TextButton(onCancel) { Text("Don't save", color = c.text2) } },
  )
}

@Composable
private fun Keypad(onKey: (String) -> Unit) {
  val c = rupi
  val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf(".", "0", "back"))
  Column(Modifier.padding(horizontal = Space.lg), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
    rows.forEach { row ->
      Row(horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
        row.forEach { k ->
          Box(
            Modifier.weight(1f).height(48.dp).pressable({ onKey(k) }, haptic = true)
              .clip(RoundedCornerShape(Radius.control)).background(c.surface),
            contentAlignment = Alignment.Center,
          ) { Text(if (k == "back") "⌫" else k, style = RupiType.keypad, color = c.text1) }
        }
      }
    }
  }
}
