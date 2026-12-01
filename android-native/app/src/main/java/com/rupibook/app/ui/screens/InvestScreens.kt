package com.rupibook.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.data.local.entity.HoldingEntity
import com.rupibook.app.finance.Holdings
import com.rupibook.app.finance.Holdings.Kind
import com.rupibook.app.ui.components.ChipRail
import com.rupibook.app.ui.components.FieldLabel
import com.rupibook.app.ui.components.IconButton
import com.rupibook.app.ui.components.InputBox
import com.rupibook.app.ui.components.PrimaryButton
import com.rupibook.app.ui.components.RCard
import com.rupibook.app.ui.components.SectionTitle
import com.rupibook.app.ui.components.ToastState
import com.rupibook.app.ui.components.money
import com.rupibook.app.ui.components.pressable
import com.rupibook.app.ui.components.safeLaunch
import com.rupibook.app.ui.theme.Radius
import com.rupibook.app.ui.theme.RupiType
import com.rupibook.app.ui.theme.Space
import com.rupibook.app.ui.theme.rupi
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID

private val dayFmt = DateTimeFormatter.ofPattern("d MMM yyyy")
private fun termsOf(h: HoldingEntity) = runCatching { Json.parseToJsonElement(h.terms).jsonObject }.getOrElse { JsonObject(emptyMap()) }

/** The Investments part of Money: totals, then one row per holding. */
@Composable
fun HoldingsCard(holdings: List<HoldingEntity>, onOpen: (HoldingEntity?) -> Unit) {
  val c = rupi
  val today = LocalDate.now()
  val views = holdings.mapNotNull { h -> Kind.of(h.type)?.let { k -> Triple(h, k, Holdings.view(k, termsOf(h), today)) } }
  Row(Modifier.padding(top = Space.lg, end = Space.sm), verticalAlignment = Alignment.CenterVertically) {
    SectionTitle("Investments", Modifier.weight(1f))
    IconButton(Icons.Rounded.Add, "Add investment", { onOpen(null) }, tint = c.brand)
  }
  RCard(Modifier.padding(horizontal = Space.lg).fillMaxWidth()) {
    if (views.isEmpty()) {
      Text("Add an FD, RD, bond or SIP", style = RupiType.bodyStrong, color = c.text1)
      Text("See what each one pays, when, and what it will be worth.", style = RupiType.caption, color = c.text2)
      return@RCard
    }
    Text("Invested ${money(views.sumOf { it.third.invested })}", style = RupiType.bodyStrong, color = c.text1)
    Text("Worth ${money(views.sumOf { it.third.value })} at maturity or today", style = RupiType.caption, color = c.text2)
    views.forEach { (h, k, v) ->
      Row(Modifier.fillMaxWidth().pressable({ onOpen(h) }).padding(top = Space.md), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
          Text(h.name, style = RupiType.bodyStrong, color = c.text1)
          Text(listOfNotNull(k.label, h.institution).joinToString(", "), style = RupiType.caption, color = c.text2)
          val next = v.next?.let { "Next ${money(it.interestPaise + it.principalPaise)} on ${it.date.format(dayFmt)}" }
            ?: v.nextSip?.let { "Next SIP on ${it.format(dayFmt)}" }
          if (next != null) Text(next, style = RupiType.caption, color = c.brand)
        }
        Column(Modifier.padding(start = Space.sm), horizontalAlignment = Alignment.End) {
          Text(money(v.value), style = RupiType.money, color = c.text1)
          Text("${money(v.invested)} in", style = RupiType.caption, color = c.text3)
        }
      }
    }
  }
}

private fun rupeeText(p: Long) = if (p <= 0) "" else BigDecimal.valueOf(p, 2).stripTrailingZeros().toPlainString()

/** Add or edit one holding. The preview at the top updates as you type, from the same math the list uses. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoldingSheet(existing: HoldingEntity?, toast: ToastState, onClose: () -> Unit) {
  val c = rupi
  val store = RupiBookApplication.instance.container.money
  val scope = rememberCoroutineScope()
  val t = existing?.let(::termsOf) ?: JsonObject(emptyMap())
  fun s(k: String) = t[k]?.jsonPrimitive?.content ?: ""
  fun p(k: String) = rupeeText(t[k]?.jsonPrimitive?.content?.toLongOrNull() ?: 0)
  var kind by rememberSaveable { mutableStateOf(Kind.of(existing?.type) ?: Kind.FD) }
  var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
  var place by rememberSaveable { mutableStateOf(existing?.institution ?: "") }
  var amount by rememberSaveable { mutableStateOf(p(when (kind) { Kind.FD -> "principal"; Kind.RD -> "instalment"; Kind.BOND -> "face_value"; Kind.MF -> "sip_amount" })) }
  var rate by rememberSaveable { mutableStateOf(p(if (kind == Kind.BOND) "coupon_bps" else "rate_bps")) }
  var start by rememberSaveable { mutableStateOf(s(when (kind) { Kind.BOND -> "first_coupon_date"; Kind.MF -> "sip_start_date"; else -> "start_date" })) }
  var end by rememberSaveable { mutableStateOf(s("maturity_date")) }
  var perYear by rememberSaveable { mutableStateOf((t[if (kind == Kind.BOND) "coupon_per_year" else "payout_per_year"]?.jsonPrimitive?.content?.toIntOrNull()) ?: if (kind == Kind.BOND) 12 else 0) }
  var count by rememberSaveable { mutableStateOf(s(if (kind == Kind.RD) "months" else "units")) }
  var extra by rememberSaveable { mutableStateOf(p(if (kind == Kind.BOND) "purchase_price" else "current_value")) }
  var busy by remember { mutableStateOf(false) }
  val newId = remember { UUID.randomUUID() }

  fun terms() = buildJsonObject {
    put("version", 1)
    val a = toPaise(amount); val r = toPaise(rate)
    when (kind) {
      Kind.FD -> { put("principal", a); put("rate_bps", r); put("compounding", 4); put("payout_per_year", perYear); put("start_date", start); put("maturity_date", end) }
      Kind.RD -> { put("instalment", a); put("rate_bps", r); put("start_date", start); put("months", count.toIntOrNull() ?: 0) }
      Kind.BOND -> {
        put("face_value", a); put("units", count.toIntOrNull() ?: 0); put("coupon_bps", r); put("coupon_per_year", perYear)
        put("first_coupon_date", start); put("maturity_date", end); if (toPaise(extra) > 0) put("purchase_price", toPaise(extra))
      }
      Kind.MF -> {
        put("sip_amount", a); put("sip_start_date", start)
        start.takeIf { it.isNotEmpty() }?.let { put("sip_day", LocalDate.parse(it).dayOfMonth) }
        if (toPaise(extra) > 0) put("current_value", toPaise(extra))
      }
    }
  }
  val problem = when {
    name.isBlank() -> "Enter a name"
    toPaise(amount) <= 0 -> "Enter the amount"
    kind != Kind.MF && toPaise(rate) <= 0 -> "Enter the rate"
    start.isEmpty() -> "Pick the start date"
    (kind == Kind.FD || kind == Kind.BOND) && end.isEmpty() -> "Pick the maturity date"
    (kind == Kind.FD || kind == Kind.BOND) && end <= start -> "Maturity must be after the start"
    kind == Kind.RD && (count.toIntOrNull() ?: 0) <= 0 -> "Enter the months"
    kind == Kind.BOND && (count.toIntOrNull() ?: 0) <= 0 -> "Enter the units"
    else -> null
  }
  val view = Holdings.view(kind, terms(), LocalDate.now())

  val startState = remember { listOf(kind, name, place, amount, rate, start, end, perYear, count, extra) }
  val dirty by rememberUpdatedState(listOf(kind, name, place, amount, rate, start, end, perYear, count, extra) != startState)
  var askDiscard by remember { mutableStateOf(false) }
  // Swipe down, a tap outside and Back all ask first when there are edits. Only "Discard" throws them away.
  val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { v ->
    if (v == SheetValue.Hidden && dirty) { askDiscard = true; false } else true
  })
  if (askDiscard) AlertDialog(
    onDismissRequest = { askDiscard = false; scope.launch { sheet.show() } }, containerColor = c.surface,
    title = { Text("Discard changes?", style = RupiType.title, color = c.text1) },
    text = { Text("Your edits will be lost.", style = RupiType.body, color = c.text2) },
    confirmButton = { TextButton({ askDiscard = false; onClose() }) { Text("Discard", color = c.danger) } },
    dismissButton = { TextButton({ askDiscard = false; scope.launch { sheet.show() } }) { Text("Keep editing", color = c.brand) } },
  )

  ModalBottomSheet({ if (dirty) askDiscard = true else onClose() }, sheetState = sheet, containerColor = c.surface,
    shape = RoundedCornerShape(topStart = Radius.sheet, topEnd = Radius.sheet)) {
    Column(Modifier.navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(bottom = Space.lg)) {
      Text(if (existing == null) "Add investment" else "Edit investment", style = RupiType.title, color = c.text1, modifier = Modifier.padding(horizontal = Space.lg))
      if (existing == null) {
        FieldLabel("Type", required = true)
        ChipRail(Kind.entries, { it == kind }, { it.label }, { kind = it; perYear = if (it == Kind.BOND) 12 else 0 })
      }
      Column(Modifier.padding(horizontal = Space.lg), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        // Preview first, so every change shows its effect right away.
        if (problem == null) RCard(Modifier.fillMaxWidth().padding(top = Space.md)) {
          Text("${money(view.invested)} in, worth ${money(view.value)}${if (kind == Kind.MF) " now" else " at maturity"}", style = RupiType.bodyStrong, color = c.text1)
          view.next?.let { Text("Next ${money(it.interestPaise + it.principalPaise)} on ${it.date.format(dayFmt)}", style = RupiType.caption, color = c.brand) }
          view.nextSip?.let { Text("Next SIP on ${it.format(dayFmt)}", style = RupiType.caption, color = c.brand) }
        }
        FieldLabel("Name", required = true, edge = 0.dp)
        InputBox(name, { name = it }, when (kind) { Kind.FD -> "Like HDFC 1 year FD"; Kind.RD -> "Like SBI RD"; Kind.BOND -> "Like Muthoot bond"; Kind.MF -> "Like Parag Parikh Flexi Cap" })
        InputBox(place, { place = it }, "Bank, fund house or platform (optional)")
        FieldLabel(when (kind) { Kind.FD -> "Amount deposited"; Kind.RD -> "Monthly instalment"; Kind.BOND -> "Face value of one unit"; Kind.MF -> "SIP amount each month" }, required = true, edge = 0.dp)
        InputBox(amount, { amount = cleanAmount(it, amount) }, "Rupees", number = true)
        if (kind != Kind.MF) InputBox(rate, { rate = cleanAmount(it, rate) }, if (kind == Kind.BOND) "Coupon rate, % a year" else "Interest rate, % a year", number = true)
        if (kind == Kind.RD) InputBox(count, { count = it.filter(Char::isDigit).take(3) }, "Number of months", number = true)
        if (kind == Kind.BOND) {
          InputBox(count, { count = it.filter(Char::isDigit).take(6) }, "Units bought", number = true)
          InputBox(extra, { extra = cleanAmount(it, extra) }, "Total price paid (optional)", number = true)
        }
        if (kind == Kind.MF) InputBox(extra, { extra = cleanAmount(it, extra) }, "Current value from your app (optional)", number = true)
      }
      DateField(if (kind == Kind.BOND) "First coupon date" else if (kind == Kind.MF) "First SIP date" else "Start date", start) { start = it }
      if (kind == Kind.FD || kind == Kind.BOND) DateField("Maturity date", end) { end = it }
      if (kind == Kind.FD) {
        FieldLabel("Interest paid")
        ChipRail(listOf(0, 12, 4, 1), { it == perYear }, { mapOf(0 to "At maturity", 12 to "Monthly", 4 to "Quarterly", 1 to "Yearly")[it]!! }, { perYear = it })
      }
      if (kind == Kind.BOND) {
        FieldLabel("Coupon paid")
        ChipRail(listOf(12, 4, 2, 1), { it == perYear }, { mapOf(12 to "Monthly", 4 to "Quarterly", 2 to "Half-yearly", 1 to "Yearly")[it]!! }, { perYear = it })
      }
      val upcoming = view.schedule.filter { !it.date.isBefore(LocalDate.now()) }
      if (problem == null && upcoming.isNotEmpty()) {
        FieldLabel("Payouts ahead")
        Column(Modifier.padding(horizontal = Space.lg)) {
          upcoming.take(12).forEach { r ->
            Row(Modifier.fillMaxWidth().padding(vertical = Space.xs)) {
              Text(r.date.format(dayFmt), style = RupiType.body, color = c.text2, modifier = Modifier.weight(1f))
              Text(money(r.interestPaise + r.principalPaise), style = RupiType.body, color = c.text1)
            }
          }
          if (upcoming.size > 12) Text("and ${upcoming.size - 12} more", style = RupiType.caption, color = c.text3)
        }
      }
      Spacer(Modifier.height(Space.md))
      Row(Modifier.padding(horizontal = Space.lg), horizontalArrangement = Arrangement.spacedBy(Space.md), verticalAlignment = Alignment.CenterVertically) {
        if (existing != null) Text("Delete", style = RupiType.bodyStrong, color = c.danger, modifier = Modifier.pressable({
          scope.safeLaunch(toast) {
            store.deleteHolding(existing)
            toast.show("Deleted ${existing.name}", "Undo" to { store.restoreHolding(existing) })
            RupiBookApplication.instance.container.finance.syncInBackground()
            onClose()
          }
        }).padding(Space.md))
        PrimaryButton(problem ?: "Save", enabled = problem == null && !busy, loading = busy, modifier = Modifier.weight(1f), onClick = {
          if (busy) return@PrimaryButton
          busy = true
          scope.safeLaunch(toast, finally = { busy = false }) {
            val now = Clock.System.now()
            val base = existing ?: HoldingEntity(newId, UUID.randomUUID(), kind.server, "", createdAt = now, updatedAt = now)
            store.saveHolding(base.copy(type = kind.server, name = name.trim(), institution = place.trim().ifEmpty { null }, terms = terms().toString()))
            RupiBookApplication.instance.container.finance.syncInBackground()
            toast.show("Saved ${name.trim()}")
            onClose()
          }
        })
      }
    }
  }
}

/** A tap opens a calendar. Dates are ISO text, the same as the terms store them. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(label: String, iso: String, onPick: (String) -> Unit) {
  val c = rupi
  var open by remember { mutableStateOf(false) }
  FieldLabel(label, required = true)
  Text(
    iso.takeIf { it.isNotEmpty() }?.let { LocalDate.parse(it).format(dayFmt) } ?: "Pick a date",
    style = RupiType.bodyStrong, color = if (iso.isEmpty()) c.text3 else c.text1,
    modifier = Modifier.padding(horizontal = Space.lg).fillMaxWidth().pressable({ open = true }).padding(vertical = Space.md),
  )
  if (open) {
    val state = rememberDatePickerState(initialSelectedDateMillis = iso.takeIf { it.isNotEmpty() }?.let {
      LocalDate.parse(it).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    })
    DatePickerDialog(
      onDismissRequest = { open = false },
      confirmButton = { TextButton({
        state.selectedDateMillis?.let { onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()) }
        open = false
      }) { Text("Done") } },
      dismissButton = { TextButton({ open = false }) { Text("Cancel") } },
    ) { DatePicker(state) }
  }
}
