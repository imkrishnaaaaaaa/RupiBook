package com.rupibook.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.data.local.entity.ExpenseEntity
import com.rupibook.app.ui.components.ChipRail
import com.rupibook.app.ui.components.safeLaunch
import androidx.compose.runtime.saveable.rememberSaveable
import com.rupibook.app.ui.components.FieldLabel
import com.rupibook.app.ui.components.WhenPicker
import com.rupibook.app.ui.components.PrimaryButton
import com.rupibook.app.ui.components.ToastState
import com.rupibook.app.ui.components.money
import com.rupibook.app.ui.components.pressable
import com.rupibook.app.ui.theme.Radius
import com.rupibook.app.ui.theme.RupiType
import com.rupibook.app.ui.theme.Space
import com.rupibook.app.ui.theme.rupi
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Composable
fun ExpenseRow(e: ExpenseEntity, data: BookData, onClick: () -> Unit, showDate: Boolean = true, modifier: Modifier = Modifier) {
  val c = rupi
  val cat = data.category(e.categoryId)?.name ?: "Other"
  val sub = listOfNotNull(data.source(e.sourceId)?.name, data.mode(e.paymentModeId)?.name, e.notes.takeIf { it.isNotBlank() }).joinToString(", ")
  Row(
    modifier.fillMaxWidth().pressable(onClick).padding(horizontal = Space.lg, vertical = Space.md),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    com.rupibook.app.ui.components.CategoryBadge(cat)
    Column(Modifier.weight(1f).padding(horizontal = Space.md)) {
      Text(cat, style = RupiType.bodyStrong, color = c.text1, maxLines = 1)
      if (sub.isNotEmpty()) Text(sub, style = RupiType.caption, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    Column(horizontalAlignment = Alignment.End) {
      Text(money(e.amount), style = RupiType.money, color = c.text1)
      if (showDate) Text(dayLabel(e.spentAt.localDate()), style = RupiType.caption, color = c.text3)
    }
  }
}

/** Edit or delete one expense. Opens from any list, like ExpenseSheet.tsx in the web app. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseSheet(e: ExpenseEntity, data: BookData, toast: ToastState, onClose: () -> Unit) {
  val c = rupi
  val f = RupiBookApplication.instance.container.finance
  val scope = rememberCoroutineScope()
  val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  // rememberSaveable keeps the edit through a rotation or when Android stops the app in the background.
  var amount by rememberSaveable { mutableStateOf(BigDecimal.valueOf(e.amount, 2).stripTrailingZeros().toPlainString()) }
  var cat by rememberSaveable { mutableStateOf(e.categoryId) }
  var mode by rememberSaveable { mutableStateOf(e.paymentModeId) }
  var src by rememberSaveable { mutableStateOf(e.sourceId) }
  var acct by rememberSaveable { mutableStateOf(e.accountId) }
  var whenMs by rememberSaveable { mutableStateOf<Long?>(e.spentAt.toEpochMilliseconds()) }
  var notes by rememberSaveable { mutableStateOf(e.notes) }
  val paise = toPaise(amount)
  ModalBottomSheet(
    onDismissRequest = onClose, sheetState = sheet, containerColor = c.surface,
    shape = RoundedCornerShape(topStart = Radius.sheet, topEnd = Radius.sheet),
  ) {
    Column(Modifier.navigationBarsPadding().imePadding().padding(bottom = Space.lg)) {
      Text("Edit expense", style = RupiType.title, color = c.text1, modifier = Modifier.padding(horizontal = Space.lg))
      val fieldColors = OutlinedTextFieldDefaults.colors(focusedBorderColor = c.brand, unfocusedBorderColor = c.line, cursorColor = c.brand)
      OutlinedTextField(
        amount, { amount = cleanAmount(it, amount) }, label = { Text("Amount") },
        textStyle = RupiType.amount, singleLine = true, colors = fieldColors,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth().padding(Space.lg),
      )
      WhenPicker(whenMs, { whenMs = it ?: System.currentTimeMillis() })
      FieldLabel("Category", required = true)
      ChipRail(data.categories, { it.id == cat }, { it.name }, { cat = it.id; src = null })
      val sources = data.sources.filter { it.categoryId == null || it.categoryId == cat }
      if (sources.isNotEmpty()) {
        FieldLabel("Where")
        ChipRail(sources, { it.id == src }, { it.name }, { src = if (src == it.id) null else it.id })
      }
      FieldLabel("Paid via")
      ChipRail(data.modes, { it.id == mode }, { it.name }, { mode = if (mode == it.id) null else it.id })
      if (data.accounts.isNotEmpty()) {
        FieldLabel("Paid from")
        ChipRail(data.accounts, { it.id == acct }, { it.name }, { acct = if (acct == it.id) null else it.id })
      }
      OutlinedTextField(
        notes, { notes = it }, label = { Text("Note") }, colors = fieldColors, textStyle = RupiType.body,
        modifier = Modifier.fillMaxWidth().padding(Space.lg),
      )
      Row(Modifier.padding(horizontal = Space.lg), horizontalArrangement = Arrangement.spacedBy(Space.md), verticalAlignment = Alignment.CenterVertically) {
        Text(
          "Delete", style = RupiType.bodyStrong, color = c.danger,
          modifier = Modifier.pressable({
            scope.safeLaunch(toast) {
              f.deleteExpense(e.id)
              toast.show("Deleted ${money(e.amount)}", "Undo" to { f.restoreExpense(e) })
              onClose()
            }
          }).clip(RoundedCornerShape(Radius.control)).background(c.dangerTint).padding(horizontal = Space.xl, vertical = 18.dp),
        )
        PrimaryButton("Save changes", enabled = paise > 0, modifier = Modifier.weight(1f), onClick = {
          scope.safeLaunch(toast) {
            f.saveExpense(e.id, paise, cat, src, mode, notes, whenMs?.let { kotlinx.datetime.Instant.fromEpochMilliseconds(it) } ?: e.spentAt, acct)
            toast.show("Saved changes")
            onClose()
          }
        })
      }
    }
  }
}
