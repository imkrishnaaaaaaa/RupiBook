package com.rupibook.app.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.data.SyncState
import com.rupibook.app.data.remote.str
import com.rupibook.app.data.session.Session
import com.rupibook.app.ui.components.BackBar
import com.rupibook.app.ui.components.ChipRail
import com.rupibook.app.ui.components.FieldLabel
import com.rupibook.app.ui.components.IconButton
import com.rupibook.app.ui.components.InputBox
import com.rupibook.app.ui.components.NavRow
import com.rupibook.app.ui.components.PrimaryButton
import com.rupibook.app.ui.components.RCard
import com.rupibook.app.ui.components.ToastState
import com.rupibook.app.ui.components.during
import com.rupibook.app.ui.components.money
import com.rupibook.app.ui.components.pressable
import com.rupibook.app.ui.theme.Radius
import com.rupibook.app.ui.theme.RupiType
import com.rupibook.app.ui.theme.Space
import com.rupibook.app.ui.theme.ThemeMode
import com.rupibook.app.ui.theme.rupi
import kotlinx.coroutines.launch
import com.rupibook.app.work.ReminderWorker
import java.util.UUID

private enum class Manager { BUDGETS, AUTOPAY, CATEGORIES, SOURCES, MODES }

/** Same sections as the web app's Settings page, plus sync and appearance. */
@Composable
fun SettingsScreen(session: Session, data: BookData, theme: ThemeMode, onTheme: (ThemeMode) -> Unit, toast: ToastState, onBack: () -> Unit) {
  val c = rupi
  val f = RupiBookApplication.instance.container.finance
  val sync by f.syncState.collectAsStateWithLifecycle()
  val scope = rememberCoroutineScope()
  var open by remember { mutableStateOf<Manager?>(null) }
  var books by remember { mutableStateOf<List<Pair<UUID, String>>>(emptyList()) }
  var newBook by remember { mutableStateOf("") }
  LaunchedEffect(Unit) { books = runCatching { f.books() }.getOrDefault(emptyList()) }
  fun run(block: suspend () -> Unit) = scope.launch { runCatching { block() }.onFailure { toast.show(it.message ?: "Something went wrong") } }
  // Asked when the user turns on something that notifies, so the reason is clear. Android 13 and newer only.
  val context = androidx.compose.ui.platform.LocalContext.current
  val askNotify = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) {}
  val ensureNotify = {
    if (android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
      askNotify.launch(android.Manifest.permission.POST_NOTIFICATIONS)
  }

  Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().verticalScroll(rememberScrollState())) {
    BackBar("Settings", onBack)
    RCard(Modifier.padding(horizontal = Space.lg).fillMaxWidth()) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(c.brandTint), contentAlignment = Alignment.Center) {
          Text((session.name ?: session.email).take(1).uppercase(), style = RupiType.title, color = c.brand)
        }
        Column(Modifier.padding(start = Space.lg)) {
          Text(session.name ?: "Your account", style = RupiType.bodyStrong, color = c.text1)
          Text(session.email, style = RupiType.caption, color = c.text2)
          when (session.provider) {
            "google" -> Text("Signed in with Google", style = RupiType.caption, color = c.text3)
            "email" -> Text("Signed in with email", style = RupiType.caption, color = c.text3)
          }
        }
      }
    }

    FieldLabel("Books")
    RCard(Modifier.padding(horizontal = Space.lg).fillMaxWidth()) {
      ChipRail(books, { it.first.toString() == session.bookId }, { it.second }, { b -> run { f.switchBook(b.first); toast.show("Switched to ${b.second}") } }, edge = 0.dp)
      Row(Modifier.padding(top = Space.md), verticalAlignment = Alignment.CenterVertically) {
        InputBox(newBook, { newBook = it }, "New book name", Modifier.weight(1f))
        IconButton(Icons.Rounded.Add, "Create book", {
          if (newBook.isNotBlank()) run { f.createBook(newBook); newBook = ""; books = f.books(); toast.show("Book created") }
        }, tint = c.brand)
      }
      Text("Categories and sources belong to each book.", style = RupiType.caption, color = c.text3, modifier = Modifier.padding(top = Space.sm))
    }

    FieldLabel("Planning")
    RCard(Modifier.padding(horizontal = Space.lg).fillMaxWidth(), padding = PaddingValues(horizontal = Space.lg, vertical = Space.xs)) {
      NavRow("Budgets", "Monthly limit and per category limits") { open = Manager.BUDGETS }
      NavRow("Autopay", "Rent, SIPs and bills that repeat each month") { open = Manager.AUTOPAY }
      NavRow("Categories", "${data.categories.size} categories") { open = Manager.CATEGORIES }
      NavRow("Sources", "Like Online and Offline inside Food") { open = Manager.SOURCES }
      NavRow("Payment modes", "UPI, Card, Cash and more") { open = Manager.MODES }
    }

    FieldLabel("Reminders")
    RCard(Modifier.padding(horizontal = Space.lg).fillMaxWidth()) {
      val money = RupiBookApplication.instance.container.money
      val flow = remember { money.settings() }
      val settings by flow.collectAsStateWithLifecycle(emptyList())
      val day = settings.firstOrNull { it.key == ReminderWorker.KEY_DAY }?.value?.toIntOrNull() ?: ReminderWorker.DEFAULT_DAY
      Text("Credit score check", style = RupiType.bodyStrong, color = c.text1)
      Text(if (day == 0) "Off. Pick a day to get a monthly reminder." else "On day $day of each month, a reminder to add your new score.",
        style = RupiType.caption, color = c.text2, modifier = Modifier.padding(bottom = Space.md))
      // Bureaus now refresh several times a month, so one check a month is enough to see the trend.
      ChipRail(listOf(0, 1, 5, 10, 15, 20, 25), { it == day }, { if (it == 0) "Off" else it.toString() }, { d ->
        if (d != 0) ensureNotify()
        scope.launch { money.setSetting(ReminderWorker.KEY_DAY, d.toString()) }
      }, edge = 0.dp)
    }

    FieldLabel("Sync")
    RCard(Modifier.padding(horizontal = Space.lg).fillMaxWidth(), onClick = { scope.launch { toast.during("Syncing…", "Synced") { f.syncOrThrow() } } }) {
      Text(
        when (val s = sync) {
          SyncState.Idle -> "Not synced yet. Tap to sync."
          SyncState.Running -> "Syncing…"
          is SyncState.Done -> "Synced. Tap to sync again."
          is SyncState.Failed -> "Sync failed: ${s.message}. Tap to retry."
        },
        style = RupiType.body, color = if (sync is SyncState.Failed) c.danger else c.text1,
      )
    }

    FieldLabel("Appearance")
    ChipRail(ThemeMode.entries, { it == theme }, { it.name.lowercase().replaceFirstChar(Char::uppercase) }, onTheme)

    Spacer(Modifier.height(Space.xxl))
    // Sign out wipes this phone, so it first uploads what it can and asks if anything is left.
    var checking by remember { mutableStateOf(false) }
    var unsent by remember { mutableStateOf<Int?>(null) }
    Row(Modifier.padding(horizontal = Space.lg).pressable({
      if (!checking) { checking = true; scope.launch {
        val n = runCatching { f.unsentCount() }.getOrDefault(-1); checking = false
        if (n == 0) { f.signOut(); onBack() } else unsent = n
      } }
    }).padding(vertical = Space.md), verticalAlignment = Alignment.CenterVertically) {
      Text("Sign out", style = RupiType.bodyStrong, color = c.danger)
      if (checking) Box(Modifier.padding(start = Space.md)) { com.rupibook.app.ui.components.Spinner(c.danger, 16.dp) }
    }
    unsent?.let { n ->
      com.rupibook.app.ui.components.ConfirmDialog(
        "Sign out and delete unsent items?",
        if (n > 0) "$n ${if (n == 1) "item on this phone is" else "items on this phone are"} not uploaded yet. Signing out deletes them for good."
        else "Could not check for items that are not uploaded yet. Signing out may delete some for good.",
        "Sign out anyway", { f.signOut(); onBack() }, { unsent = null },
      )
    }
    Text("Version ${com.rupibook.app.BuildConfig.VERSION_NAME}", style = RupiType.caption, color = c.text3, modifier = Modifier.padding(Space.lg).navigationBarsPadding())
  }

  when (open) {
    Manager.BUDGETS -> BudgetsSheet(data, toast, ensureNotify) { open = null }
    Manager.AUTOPAY -> AutopaySheet(data, toast) { open = null }
    Manager.CATEGORIES, Manager.SOURCES, Manager.MODES -> CatalogSheet(open!!, data, toast) { open = null }
    null -> Unit
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Sheet(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
  val c = rupi
  ModalBottomSheet(onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = c.surface,
    shape = RoundedCornerShape(topStart = Radius.sheet, topEnd = Radius.sheet)) {
    Column(Modifier.navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(bottom = Space.lg)) {
      Text(title, style = RupiType.title, color = c.text1, modifier = Modifier.padding(horizontal = Space.lg))
      content()
    }
  }
}

@Composable
private fun BudgetsSheet(data: BookData, toast: ToastState, ensureNotify: () -> Unit, onClose: () -> Unit) {
  val f = RupiBookApplication.instance.container.finance
  val scope = rememberCoroutineScope()
  fun rupees(p: Long?) = p?.let { (it / 100).toString() } ?: ""
  val drafts = remember { mutableStateMapOf<UUID?, String>().apply { put(null, rupees(data.overallBudget)); data.budgets.forEach { put(it.categoryId, rupees(it.monthlyLimit)) } } }
  var threshold by remember { mutableStateOf(data.budgets.firstOrNull()?.alertThresholdPct ?: 80) }
  var busy by remember { mutableStateOf(false) }
  Sheet("Budgets", onClose) {
    FieldLabel("Monthly limit for everything")
    InputBox(drafts[null] ?: "", { drafts[null] = it.filter(Char::isDigit) }, "Like 40000", Modifier.padding(horizontal = Space.lg), number = true)
    FieldLabel("Alert me at")
    ChipRail(listOf(50, 70, 80, 90), { it == threshold }, { "$it%" }, { threshold = it })
    FieldLabel("Per category, leave empty for no limit")
    Column(Modifier.padding(horizontal = Space.lg), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
      data.categories.forEach { cat ->
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(cat.name, style = RupiType.body, color = rupi.text1, modifier = Modifier.weight(1f))
          InputBox(drafts[cat.id] ?: "", { drafts[cat.id] = it.filter(Char::isDigit) }, "No limit", Modifier.weight(1f), number = true)
        }
      }
      Spacer(Modifier.height(Space.sm))
      PrimaryButton("Save budgets", enabled = !busy, loading = busy, onClick = {
        if (busy) return@PrimaryButton
        busy = true
        ensureNotify()
        scope.launch {
          runCatching { f.saveBudgets(drafts.mapValues { it.value.toLongOrNull()?.times(100) }, threshold) }
            .onSuccess { toast.show("Budgets saved"); onClose() }.onFailure { busy = false; toast.show(it.message ?: "Save failed") }
        }
      })
    }
  }
}

@Composable
private fun AutopaySheet(data: BookData, toast: ToastState, onClose: () -> Unit) {
  val c = rupi
  val f = RupiBookApplication.instance.container.finance
  val scope = rememberCoroutineScope()
  var items by remember { mutableStateOf<List<kotlinx.serialization.json.JsonObject>>(emptyList()) }
  var name by remember { mutableStateOf("") }
  var amount by remember { mutableStateOf("") }
  var cat by remember { mutableStateOf(data.categories.firstOrNull()?.id) }
  var day by remember { mutableStateOf("1") }
  var failed by remember { mutableStateOf(false) }
  var loading by remember { mutableStateOf(true) }
  var adding by remember { mutableStateOf(false) }
  var askDelete by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
  askDelete?.let { (what, go) -> com.rupibook.app.ui.components.ConfirmDialog("Delete $what?", "It stops being logged each month. Expenses already logged stay.", "Delete", go) { askDelete = null } }
  suspend fun reload() { runCatching { f.autopay() }.onSuccess { items = it; failed = false }.onFailure { failed = true }; loading = false }
  LaunchedEffect(Unit) { reload() }
  fun run(block: suspend () -> Unit) = scope.launch { runCatching { block(); reload() }.onFailure { toast.show(it.message ?: "Needs internet") } }
  Sheet("Autopay", onClose) {
    Text("These are logged as expenses on their day each month, by the web app.", style = RupiType.caption, color = c.text3, modifier = Modifier.padding(horizontal = Space.lg))
    if (loading) Box(Modifier.fillMaxWidth().padding(Space.xl), contentAlignment = Alignment.Center) { com.rupibook.app.ui.components.Spinner() }
    if (failed) Text("Could not load autopay. It needs the internet. Close and open again to retry.", style = RupiType.body, color = c.danger, modifier = Modifier.padding(Space.lg))
    items.forEach { i ->
      val active = i.str("active") == "true"
      Row(Modifier.fillMaxWidth().padding(start = Space.lg, top = Space.sm), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).pressable({ run { f.saveAutopay(i.str("id"), i.str("name") ?: "", com.rupibook.app.data.FinanceRepository.paise(i.str("amount")),
          UUID.fromString(i.str("category_id")), i.str("day_of_month")?.toIntOrNull() ?: 1, !active) } })) {
          Text(i.str("name") ?: "", style = RupiType.bodyStrong, color = if (active) c.text1 else c.text3)
          Text("${money(com.rupibook.app.data.FinanceRepository.paise(i.str("amount")))} on day ${i.str("day_of_month")}, ${if (active) "on" else "paused, tap to resume"}",
            style = RupiType.caption, color = c.text2)
        }
        IconButton(Icons.Rounded.Close, "Delete ${i.str("name")}", { askDelete = (i.str("name") ?: "this autopay") to { run { f.deleteAutopay(i.str("id")!!) } } }, tint = c.text3)
      }
    }
    FieldLabel("New autopay", required = true)
    Column(Modifier.padding(horizontal = Space.lg), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
      InputBox(name, { name = it }, "Name, like Rent")
      Row(horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
        InputBox(amount, { amount = it.filter { ch -> ch.isDigit() || ch == '.' } }, "Amount", Modifier.weight(1f), number = true)
        InputBox(day, { day = it.filter(Char::isDigit).take(2) }, "Day", Modifier.weight(1f), number = true)
      }
    }
    Spacer(Modifier.height(Space.sm))
    ChipRail(data.categories, { it.id == cat }, { it.name }, { cat = it.id })
    val paise = toPaise(amount)
    val d = day.toIntOrNull()?.takeIf { it in 1..28 }
    PrimaryButton(
      when { name.isBlank() -> "Enter a name"; paise <= 0 -> "Enter an amount"; d == null -> "Day must be 1 to 28"; else -> "Add autopay" },
      enabled = name.isNotBlank() && paise > 0 && d != null && cat != null, modifier = Modifier.padding(Space.lg),
      loading = adding,
      onClick = {
        // One tap is one autopay: a second tap while saving would log the bill twice a month.
        if (!adding) { adding = true; scope.launch {
          runCatching { f.saveAutopay(null, name, paise, cat!!, d!!, true); name = ""; amount = ""; reload(); toast.show("Autopay added") }
            .onFailure { toast.show(it.message ?: "Needs internet") }
          adding = false
        } }
      },
    )
  }
}

@Composable
private fun CatalogSheet(kind: Manager, data: BookData, toast: ToastState, onClose: () -> Unit) {
  val c = rupi
  val f = RupiBookApplication.instance.container.finance
  val scope = rememberCoroutineScope()
  var name by remember { mutableStateOf("") }
  var cat by remember { mutableStateOf(data.categories.firstOrNull()?.id) }
  val table = when (kind) { Manager.CATEGORIES -> "categories"; Manager.SOURCES -> "sources"; else -> "payment_modes" }
  val rows: List<Pair<UUID, String>> = when (kind) {
    Manager.CATEGORIES -> data.categories.map { it.id to it.name }
    Manager.SOURCES -> data.sources.filter { it.categoryId == cat }.map { it.id to it.name }
    else -> data.modes.map { it.id to it.name }
  }
  fun run(block: suspend () -> Unit) = scope.launch { runCatching { block() }.onFailure { toast.show(it.message ?: "Needs internet") } }
  var askDelete by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
  askDelete?.let { (what, go) -> com.rupibook.app.ui.components.ConfirmDialog("Delete $what?", "This also removes it from the web app.", "Delete", go) { askDelete = null } }
  Sheet(when (kind) { Manager.CATEGORIES -> "Categories"; Manager.SOURCES -> "Sources"; else -> "Payment modes" }, onClose) {
    if (kind == Manager.SOURCES) {
      FieldLabel("Inside category")
      ChipRail(data.categories, { it.id == cat }, { it.name }, { cat = it.id })
    }
    Spacer(Modifier.height(Space.sm))
    rows.forEach { (id, n) ->
      Row(Modifier.fillMaxWidth().padding(start = Space.lg), verticalAlignment = Alignment.CenterVertically) {
        Text(n, style = RupiType.body, color = c.text1, modifier = Modifier.weight(1f))
        IconButton(Icons.Rounded.Close, "Delete $n", { askDelete = n to { run { f.deleteCatalog(table, id); toast.show("Deleted $n") } } }, tint = c.text3)
      }
    }
    Row(Modifier.padding(start = Space.lg, end = Space.sm, top = Space.md), verticalAlignment = Alignment.CenterVertically) {
      InputBox(name, { name = it }, "Add new", Modifier.weight(1f))
      IconButton(Icons.Rounded.Add, "Add", {
        if (name.isNotBlank() && rows.none { it.second.equals(name.trim(), true) }) run { f.addCatalog(table, name, cat); name = "" }
      }, tint = c.brand)
    }
  }
}
