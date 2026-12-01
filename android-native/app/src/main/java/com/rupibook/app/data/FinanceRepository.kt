package com.rupibook.app.data

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.BookEntity
import com.rupibook.app.data.local.entity.BudgetEntity
import com.rupibook.app.data.local.entity.CategoryEntity
import com.rupibook.app.data.local.entity.ExpenseEntity
import com.rupibook.app.data.local.entity.PaymentModeEntity
import com.rupibook.app.data.local.entity.SourceEntity
import com.rupibook.app.data.remote.Supabase
import com.rupibook.app.data.remote.str
import com.rupibook.app.data.remote.SessionExpiredException
import com.rupibook.app.data.session.Session
import com.rupibook.app.data.session.SessionStore
import com.rupibook.app.domain.model.SyncStatus
import com.rupibook.app.domain.model.TransactionType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import com.rupibook.app.finance.DupFacts
import com.rupibook.app.finance.Duplicates
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

sealed interface SyncState {
  data object Idle : SyncState
  data object Running : SyncState
  data class Done(val at: Long) : SyncState
  data class Failed(val message: String) : SyncState
}

/**
 * One place for the screens to read and write money data.
 * Room is the source the UI reads. Supabase is the source of truth, mirrored by sync().
 * Sync pulls the whole book each time. Fine for one person's data. Switch to updated_at
 * deltas once migration 001 adds updated_at and deleted_at to every table.
 */
class FinanceRepository(
  private val db: AppDatabase,
  private val api: Supabase,
  private val store: SessionStore,
  private val scope: CoroutineScope,
  private val money: MoneyStore,
) {
  private val dao = db.mirrorDao()
  private val lock = Mutex()
  private val _sync = MutableStateFlow<SyncState>(SyncState.Idle)
  val syncState: StateFlow<SyncState> = _sync
  val session: StateFlow<Session?> = store.session

  private fun book(): UUID? = store.session.value?.bookId?.let(UUID::fromString)

  fun expenses(): Flow<List<ExpenseEntity>> = book()?.let(dao::expenses) ?: emptyFlow()
  fun categories(): Flow<List<CategoryEntity>> = book()?.let(dao::categories) ?: emptyFlow()
  fun sources(): Flow<List<SourceEntity>> = book()?.let(dao::sources) ?: emptyFlow()
  fun modes(): Flow<List<PaymentModeEntity>> = book()?.let(dao::modes) ?: emptyFlow()
  fun budgets(): Flow<List<BudgetEntity>> = book()?.let(dao::budgets) ?: emptyFlow()

  /** True after a password reset link signs the user in, until they pick a new password. */
  val needsNewPassword = MutableStateFlow(store.recoveryPending && store.session.value != null)

  suspend fun completeSignIn(code: String) {
    finishSignIn(api.exchangeCode(code))
    if (store.recoveryPending) needsNewPassword.value = true
  }

  suspend fun signInWithPassword(email: String, password: String) {
    val s = api.signInWithPassword(email, password)
    store.recoveryPending = false
    finishSignIn(s)
  }

  /** True when signed in at once. False when Supabase first wants the email confirmed. */
  suspend fun signUp(email: String, password: String): Boolean {
    val s = api.signUp(email, password) ?: return false
    finishSignIn(s); return true
  }

  suspend fun sendPasswordReset(email: String) = api.sendPasswordReset(email)

  suspend fun setNewPassword(password: String) {
    api.updatePassword(password)
    store.recoveryPending = false
    needsNewPassword.value = false
  }

  private suspend fun finishSignIn(s: com.rupibook.app.data.session.Session) {
    // After an expired session the phone kept the old user's rows. Keep them for the same user only.
    val last = store.lastUserId
    if (last != null && last != s.userId) db.clearAllTables()
    store.lastUserId = null
    notice.value = null
    store.save(s)
    store.save(s.copy(bookId = ensureBook(s).toString()))
    sync()
  }

  /** Items on this phone the server does not have. Sign out asks before it deletes them. */
  suspend fun unsentCount(): Int {
    val b = book() ?: return 0
    if (!isDemo()) runCatching { sync() }
    return dao.unsentCount(b) + money.unsentCount(b)
  }

  fun failedCount() = book()?.let(dao::failedCount) ?: emptyFlow()

  /** Shown on the sign-in screen, for example after the session expired. */
  val notice = MutableStateFlow<String?>(null)

  fun signOut() {
    store.recoveryPending = false
    needsNewPassword.value = false
    store.lastUserId = null
    scope.launch {
      if (!isDemo()) api.logout()
      store.save(null)
      db.clearAllTables()
    }
  }

  // Same first-run setup as the web app (app/src/context/AuthContext.tsx).
  private suspend fun ensureBook(s: Session): UUID {
    val books = api.select("books", "select=id,name,user_id,created_at&order=created_at")
    val first = books.firstOrNull()?.jsonObject
    if (first != null) return UUID.fromString(first.str("id"))
    val created = api.upsert("books", listOf(buildJsonObject { put("user_id", s.userId); put("name", "Personal") }))
    val id = created[0].jsonObject.str("id")!!
    api.upsert("categories", DEFAULT_CATEGORIES.mapIndexed { i, n -> buildJsonObject { put("book_id", id); put("name", n); put("sort", i) } })
    api.upsert("payment_modes", DEFAULT_MODES.mapIndexed { i, n -> buildJsonObject { put("book_id", id); put("name", n); put("sort", i) } })
    return UUID.fromString(id)
  }

  /** For buttons that show a result: fails when sync only partly worked, so "Synced" is never shown wrongly. */
  suspend fun syncOrThrow() {
    sync()
    (syncState.value as? SyncState.Failed)?.let { throw IllegalStateException(it.message) }
  }

  fun syncInBackground() { scope.launch { runCatching { sync() } } }

  private fun isDemo() = store.session.value?.accessToken == DEMO_TOKEN

  suspend fun sync() = lock.withLock {
    val bookId = book() ?: return@withLock
    if (isDemo()) { money.markAllSynced(bookId); dao.expensesWithStatus(bookId, SyncStatus.PENDING).forEach { e ->
      if (e.deletedAt != null) dao.deleteExpenses(listOf(e.id)) else dao.upsertExpenses(listOf(e.copy(syncStatus = SyncStatus.SYNCED))) }
      _sync.value = SyncState.Done(System.currentTimeMillis()); return@withLock }
    val userId = UUID.fromString(store.session.value!!.userId)
    _sync.value = SyncState.Running
    try {
      val now = Clock.System.now()
      // The book row first: accounts, scores and expenses point at it in Room.
      dao.upsertBooks(listOf(BookEntity(bookId, userId, "Personal", now, now, null, SyncStatus.SYNCED)))
      // Accounts go up before expenses, because expenses point at them.
      money.sync(bookId)
      val failed = pushPending(bookId)
      val b = "book_id=eq.$bookId"
      val cats = api.select("categories", "select=*&$b").map { it.jsonObject }.map {
        CategoryEntity(it.uuid("id")!!, bookId, it.str("name")!!, it.str("icon"), it.int("sort"), now, now, null, SyncStatus.SYNCED)
      }
      val srcs = api.select("sources", "select=*&$b").map { it.jsonObject }.map {
        SourceEntity(it.uuid("id")!!, bookId, it.uuid("category_id"), it.str("name")!!, it.int("sort"), now, now, null, SyncStatus.SYNCED)
      }
      val modes = api.select("payment_modes", "select=*&$b").map { it.jsonObject }.map {
        PaymentModeEntity(it.uuid("id")!!, bookId, it.str("name")!!, it.int("sort"), now, now, null, SyncStatus.SYNCED)
      }
      val buds = api.select("budgets", "select=*&$b").map { it.jsonObject }.map {
        BudgetEntity(it.uuid("id")!!, bookId, it.uuid("category_id"), paise(it.str("monthly_limit")), it.int("alert_threshold_pct", 80), now, now, null, SyncStatus.SYNCED)
      }
      dao.upsertCategories(cats); dao.upsertSources(srcs); dao.upsertModes(modes); dao.upsertBudgets(buds)

      // Until the server has account_id, the phone keeps the account it already knows.
      val links = if (money.serverHasAccounts) emptyMap() else dao.accountLinks(bookId).associate { it.id to it.accountId }
      val remote = mutableListOf<ExpenseEntity>()
      var offset = 0
      while (true) {
        // Supabase returns at most 1000 rows per request. The id breaks ties so no row falls between pages.
        val page = api.select("expenses", "select=*&$b&order=spent_at.desc,id.desc&limit=1000&offset=$offset")
        page.forEach { j -> remote += j.jsonObject.toExpense(bookId).let { e -> if (e.accountId == null) e.copy(accountId = links[e.id]) else e } }
        if (page.size < 1000) break
        offset += 1000
      }
      val unsent = (dao.expenseIdsWithStatus(bookId, SyncStatus.PENDING) + dao.expenseIdsWithStatus(bookId, SyncStatus.FAILED)).toSet()
      dao.upsertExpenses(remote.filter { it.id !in unsent })
      val remoteIds = remote.map { it.id }.toSet()
      dao.deleteExpenses(dao.expenseIdsWithStatus(bookId, SyncStatus.SYNCED).filter { it !in remoteIds })
      // Children before parents: stale expenses are gone, so unused categories can go now.
      dao.pruneCategories(bookId, cats.map { it.id }); dao.pruneSources(bookId, srcs.map { it.id })
      dao.pruneModes(bookId, modes.map { it.id }); dao.pruneBudgets(bookId, buds.map { it.id })
      _sync.value = if (failed == 0) SyncState.Done(System.currentTimeMillis())
        else SyncState.Failed("$failed ${if (failed == 1) "expense" else "expenses"} could not upload")
    } catch (e: SessionExpiredException) {
      // Keep every row. The sign-in screen shows why, and the same user gets them back after signing in.
      store.lastUserId = store.session.value?.userId
      notice.value = e.message
      store.save(null)
      _sync.value = SyncState.Failed(e.message ?: "Sign-in expired")
    } catch (e: Exception) {
      _sync.value = SyncState.Failed(e.message ?: "Sync failed")
      throw e
    }
  }

  /** Uploads each waiting row on its own, so one bad row does not stop the rest. Returns how many failed. */
  private suspend fun pushPending(bookId: UUID): Int {
    var failed = 0
    val rows = dao.expensesWithStatus(bookId, SyncStatus.PENDING) + dao.expensesWithStatus(bookId, SyncStatus.FAILED)
    for (e in rows) {
      try {
        if (e.deletedAt != null) { api.delete("expenses", e.id.toString()); dao.dropDeleted(e.id) }
        else { api.upsert("expenses", listOf(e.toJson())); dao.markSynced(e.id, e.updatedAt) }
      } catch (ex: SessionExpiredException) {
        throw ex
      } catch (ex: Exception) {
        failed++
        dao.markFailed(e.id, e.updatedAt)
      }
    }
    return failed
  }

  suspend fun saveExpense(
    id: UUID? = null, amountPaise: Long, categoryId: UUID, sourceId: UUID?, modeId: UUID?,
    notes: String, spentAt: Instant, accountId: UUID? = null,
  ): UUID {
    val bookId = book() ?: error("No book")
    val now = Clock.System.now()
    val old = id?.let { dao.expense(it) }
    val e = ExpenseEntity(
      id = id ?: UUID.randomUUID(), bookId = bookId, amount = amountPaise, type = TransactionType.EXPENSE,
      categoryId = categoryId, sourceId = sourceId, paymentModeId = modeId, accountId = accountId,
      notes = notes.trim(), tags = tagsFrom(notes), spentAt = spentAt,
      createdAt = old?.createdAt ?: now, updatedAt = now, deletedAt = null, syncStatus = SyncStatus.PENDING,
    )
    val before = dao.expenses(bookId).first()
    dao.upsertExpenses(listOf(e))
    budgetAlerts(bookId, before, old, e)
    syncInBackground()
    return e.id
  }

  // Settings writes go straight to the server, like the web app, then refresh the phone copy.
  // They need the internet. Demo mode only changes the phone copy.

  suspend fun addCatalog(table: String, name: String, categoryId: UUID? = null) {
    val b = book() ?: return
    val row = buildJsonObject {
      put("id", UUID.randomUUID().toString()); put("book_id", b.toString()); put("name", name.trim()); put("sort", 999)
      if (table == "sources") put("category_id", categoryId?.toString())
    }
    if (isDemo()) {
      val now = Clock.System.now(); val id = UUID.fromString(row.str("id"))
      when (table) {
        "categories" -> dao.upsertCategories(listOf(CategoryEntity(id, b, name.trim(), null, 999, now, now, null, SyncStatus.SYNCED)))
        "sources" -> dao.upsertSources(listOf(SourceEntity(id, b, categoryId, name.trim(), 999, now, now, null, SyncStatus.SYNCED)))
        else -> dao.upsertModes(listOf(PaymentModeEntity(id, b, name.trim(), 999, now, now, null, SyncStatus.SYNCED)))
      }
      return
    }
    api.upsert(table, listOf(row)); sync()
  }

  /** Fails with a plain message when expenses still use the row, the same rule the web app shows. */
  suspend fun deleteCatalog(table: String, id: UUID) {
    val b = book() ?: return
    val used = dao.expenses(b).first().any { it.categoryId == id || it.sourceId == id || it.paymentModeId == id }
    if (used) throw IllegalStateException("Expenses still use this. Move them to another one first.")
    if (!isDemo()) api.delete(table, id.toString())
    when (table) { "categories" -> dao.pruneCategories(b, dao.categories(b).first().map { it.id } - id)
      "sources" -> dao.pruneSources(b, dao.sources(b).first().map { it.id } - id)
      else -> dao.pruneModes(b, dao.modes(b).first().map { it.id } - id) }
    if (!isDemo()) sync()
  }

  /** limits maps a category to its monthly limit in paise. The null key is the overall limit. A null value removes it. */
  suspend fun saveBudgets(limits: Map<UUID?, Long?>, thresholdPct: Int) {
    val b = book() ?: return
    val now = Clock.System.now()
    val existing = dao.budgets(b).first().associateBy { it.categoryId }
    val keep = limits.filterValues { it != null && it > 0 }.map { (cat, limit) ->
      BudgetEntity(existing[cat]?.id ?: UUID.randomUUID(), b, cat, limit!!, thresholdPct, now, now, null, SyncStatus.SYNCED)
    }
    val drop = existing.values.filter { old -> keep.none { it.id == old.id } }
    if (!isDemo()) {
      drop.forEach { api.delete("budgets", it.id.toString()) }
      if (keep.isNotEmpty()) api.upsert("budgets", keep.map { k -> buildJsonObject {
        put("id", k.id.toString()); put("book_id", b.toString()); put("category_id", k.categoryId?.toString())
        put("monthly_limit", BigDecimal.valueOf(k.monthlyLimit, 2).toPlainString()); put("alert_threshold_pct", thresholdPct)
      } })
    }
    dao.upsertBudgets(keep); dao.pruneBudgets(b, keep.map { it.id })
  }

  suspend fun books(): List<Pair<UUID, String>> =
    if (isDemo()) listOf(book()!! to "Personal")
    else api.select("books", "select=id,name&order=created_at").map { it.jsonObject }.map { UUID.fromString(it.str("id")) to (it.str("name") ?: "Book") }

  suspend fun createBook(name: String): UUID {
    val s = store.session.value!!
    val id = api.upsert("books", listOf(buildJsonObject { put("user_id", s.userId); put("name", name.trim()) }))[0].jsonObject.str("id")!!
    api.upsert("categories", DEFAULT_CATEGORIES.mapIndexed { i, n -> buildJsonObject { put("book_id", id); put("name", n); put("sort", i) } })
    api.upsert("payment_modes", DEFAULT_MODES.mapIndexed { i, n -> buildJsonObject { put("book_id", id); put("name", n); put("sort", i) } })
    return UUID.fromString(id)
  }

  suspend fun switchBook(id: UUID) {
    val s = store.session.value ?: return
    store.save(s.copy(bookId = id.toString()))
    sync()
  }

  suspend fun autopay(): List<JsonObject> =
    if (isDemo()) emptyList() else api.select("autopay", "select=*&book_id=eq.${book()}&order=day_of_month").map { it.jsonObject }

  suspend fun saveAutopay(id: String?, name: String, amountPaise: Long, categoryId: UUID, day: Int, active: Boolean) {
    api.upsert("autopay", listOf(buildJsonObject {
      put("id", id ?: UUID.randomUUID().toString()); put("book_id", book().toString()); put("name", name.trim())
      put("amount", BigDecimal.valueOf(amountPaise, 2).toPlainString()); put("category_id", categoryId.toString())
      put("day_of_month", day); put("active", active)
    }))
  }

  suspend fun deleteAutopay(id: String) = api.delete("autopay", id)

  /** Expenses close in amount and time to this one, for the duplicate warning. */
  suspend fun likelyCopy(facts: DupFacts, skipId: UUID?): Pair<ExpenseEntity, Int>? {
    val b = book() ?: return null
    val day = 86_400_000L
    val near = dao.expenses(b).first().filter { it.id != skipId && kotlin.math.abs(it.spentAt.toEpochMilliseconds() - facts.atMs) < day }
    return Duplicates.likelyCopy(facts, near) { DupFacts(it.amount, it.spentAt.toEpochMilliseconds(), it.categoryId, it.paymentModeId, it.sourceId, it.accountId) }
  }

  // Alerts once when a save pushes this month past a budget's alert line or past the full limit.
  private suspend fun budgetAlerts(bookId: UUID, before: List<ExpenseEntity>, old: ExpenseEntity?, e: ExpenseEntity) {
    val zone = java.time.ZoneId.systemDefault()
    fun ym(i: Instant) = java.time.YearMonth.from(java.time.Instant.ofEpochMilli(i.toEpochMilliseconds()).atZone(zone))
    val month = ym(e.spentAt)
    if (month != java.time.YearMonth.now(zone)) return
    val inMonth = before.filter { it.type == TransactionType.EXPENSE && ym(it.spentAt) == month }
    for (b in dao.budgets(bookId).first()) {
      if (b.categoryId != null && b.categoryId != e.categoryId) continue
      val was = inMonth.filter { b.categoryId == null || it.categoryId == b.categoryId }.sumOf { it.amount }
      // An edit swaps the old amount for the new one, so a note change never re-fires an alert.
      val oldPart = old?.takeIf { o -> ym(o.spentAt) == month && (b.categoryId == null || o.categoryId == b.categoryId) }?.amount ?: 0
      val now = was - oldPart + e.amount
      val name = b.categoryId?.let { id -> dao.categories(bookId).first().firstOrNull { it.id == id }?.name } ?: "Monthly"
      val line = b.monthlyLimit * b.alertThresholdPct / 100
      when {
        was <= b.monthlyLimit && now > b.monthlyLimit ->
          money.notify("budget", "$name budget crossed", "You have spent ${rupees(now)} of ${rupees(b.monthlyLimit)} this month.", push = true)
        was < line && now >= line ->
          money.notify("budget", "$name budget at ${b.alertThresholdPct}%", "You have spent ${rupees(now)} of ${rupees(b.monthlyLimit)} this month.", push = true)
      }
    }
  }

  private fun rupees(p: Long) = "₹" + java.text.NumberFormat.getIntegerInstance(java.util.Locale("en", "IN")).format(p / 100)

  suspend fun deleteExpense(id: UUID) {
    val e = dao.expense(id) ?: return
    dao.upsertExpenses(listOf(e.copy(deletedAt = Clock.System.now(), syncStatus = SyncStatus.PENDING)))
    syncInBackground()
  }

  // Undo works even after the server delete: the same id is inserted again.
  suspend fun restoreExpense(e: ExpenseEntity) {
    dao.upsertExpenses(listOf(e.copy(deletedAt = null, syncStatus = SyncStatus.PENDING)))
    syncInBackground()
  }

  private fun ExpenseEntity.toJson(): JsonObject = buildJsonObject {
    put("id", id.toString()); put("book_id", bookId.toString())
    put("amount", rupees(amount))
    put("category_id", categoryId.toString())
    put("source_id", sourceId?.toString()); put("payment_mode_id", paymentModeId?.toString())
    put("notes", notes); put("tags", JsonArray(tags.map(::JsonPrimitive)))
    put("spent_at", spentAt.toString())
    if (money.serverHasAccounts) put("account_id", accountId?.toString())
  }

  private fun JsonObject.toExpense(bookId: UUID): ExpenseEntity {
    val spent = time(str("spent_at")) ?: Clock.System.now()
    return ExpenseEntity(
      id = uuid("id")!!, bookId = bookId, amount = paise(str("amount")),
      type = when (str("type")) { "income" -> TransactionType.INCOME; "transfer" -> TransactionType.TRANSFER; else -> TransactionType.EXPENSE },
      categoryId = uuid("category_id")!!, sourceId = uuid("source_id"), paymentModeId = uuid("payment_mode_id"),
      accountId = uuid("account_id"), notes = str("notes") ?: "",
      tags = (this["tags"] as? JsonArray)?.map { it.jsonPrimitive.content } ?: emptyList(),
      spentAt = spent, createdAt = time(str("created_at")) ?: spent, updatedAt = time(str("updated_at")) ?: spent,
      deletedAt = null, syncStatus = SyncStatus.SYNCED,
    )
  }

  /** Debug builds only: local sample data for screenshots and UI checks. Never touches Supabase. */
  suspend fun startDemo() {
    check(com.rupibook.app.BuildConfig.DEBUG)
    val user = UUID.nameUUIDFromBytes("demo".toByteArray()); val book = UUID.nameUUIDFromBytes("demo-book".toByteArray())
    val now = Clock.System.now()
    dao.upsertBooks(listOf(BookEntity(book, user, "Personal", now, now, null, SyncStatus.SYNCED)))
    val cats = DEFAULT_CATEGORIES.mapIndexed { i, n -> CategoryEntity(UUID.nameUUIDFromBytes(n.toByteArray()), book, n, null, i, now, now, null, SyncStatus.SYNCED) }
    dao.upsertCategories(cats)
    val modes = DEFAULT_MODES.mapIndexed { i, n -> PaymentModeEntity(UUID.nameUUIDFromBytes(("m" + n).toByteArray()), book, n, i, now, now, null, SyncStatus.SYNCED) }
    dao.upsertModes(modes)
    dao.upsertBudgets(listOf(BudgetEntity(UUID.nameUUIDFromBytes("b".toByteArray()), book, null, 4_000_000, 80, now, now, null, SyncStatus.SYNCED)))
    val srcs = listOf("Food" to "Online", "Food" to "Offline", "Shopping" to "Online", "Shopping" to "Offline", "Transport" to "Cab", "Transport" to "Metro")
      .mapIndexed { i, (c, n) -> SourceEntity(UUID.nameUUIDFromBytes((c + n).toByteArray()), book, cats.first { it.name == c }.id, n, i, now, now, null, SyncStatus.SYNCED) }
    dao.upsertSources(srcs)
    val accts = listOf(
      com.rupibook.app.data.local.entity.AccountEntity(UUID.nameUUIDFromBytes("a1".toByteArray()), book, "HDFC Savings", com.rupibook.app.domain.model.AccountType.BANK, "INR", 0, false, now, now, null, SyncStatus.SYNCED, "HDFC Bank", "50100123451234", "HDFC0001234", "98765432"),
      com.rupibook.app.data.local.entity.AccountEntity(UUID.nameUUIDFromBytes("a2".toByteArray()), book, "ICICI Amazon Pay", com.rupibook.app.domain.model.AccountType.CREDIT_CARD, "INR", 0, false, now, now, null, SyncStatus.SYNCED, "ICICI Bank", "4321", null, null, 20_000_000, 18, 5),
      com.rupibook.app.data.local.entity.AccountEntity(UUID.nameUUIDFromBytes("a3".toByteArray()), book, "Paytm Wallet", com.rupibook.app.domain.model.AccountType.WALLET, "INR", 0, false, now, now, null, SyncStatus.SYNCED),
    )
    db.localDao().upsertAccounts(accts)
    db.localDao().upsertScores(listOf(742, 748, 751, 760, 758, 771).mapIndexed { i, sc ->
      com.rupibook.app.data.local.entity.CreditScoreEntity(UUID.nameUUIDFromBytes("s$i".toByteArray()), book, sc, "CIBIL",
        Instant.fromEpochMilliseconds(now.toEpochMilliseconds() - (5 - i) * 30L * 86_400_000), if (i == 3) "Paid off the old card loan" else "", null, SyncStatus.SYNCED)
    })
    val rnd = java.util.Random(7)
    val notes = listOf("Swiggy dinner", "Uber to office", "Amazon order", "Electricity bill", "Pharmacy", "Movie #weekend", "BigBasket", "Chai")
    dao.upsertExpenses((0 until 140).map { i ->
      val at = Instant.fromEpochMilliseconds(now.toEpochMilliseconds() - (i * 31L * 3_600_000) - rnd.nextInt(3_600_000))
      val ci = rnd.nextInt(cats.size)
      val src = srcs.filter { it.categoryId == cats[ci].id }.let { if (it.isEmpty()) null else it[rnd.nextInt(it.size)].id }
      ExpenseEntity(UUID.randomUUID(), book, (rnd.nextInt(180_000) + 4_000).toLong(), TransactionType.EXPENSE, cats[ci].id, src,
        modes[rnd.nextInt(modes.size)].id, accts[rnd.nextInt(accts.size)].id, notes[ci], tagsFrom(notes[ci]), at, at, at, null, SyncStatus.SYNCED)
    })
    store.save(Session(DEMO_TOKEN, "", Long.MAX_VALUE, user.toString(), "demo@rupibook.local", "Demo", null, book.toString()))
  }

  companion object {
    const val DEMO_TOKEN = "demo"
    val DEFAULT_CATEGORIES = listOf("Food", "Transport", "Shopping", "Bills", "Health", "Entertainment", "Groceries", "Others")
    val DEFAULT_MODES = listOf("UPI", "Cash", "Card")

    fun paise(rupees: String?): Long =
      rupees?.let { BigDecimal(it).movePointRight(2).setScale(0, RoundingMode.HALF_EVEN).longValueExact() } ?: 0L

    /** Paise to the server's rupee text: 12345 becomes "123.45". The one place this unit change happens. */
    fun rupees(paise: Long): String = BigDecimal.valueOf(paise, 2).toPlainString()

    fun tagsFrom(notes: String): List<String> =
      Regex("#([\\p{L}\\p{N}_]+)").findAll(notes).map { it.groupValues[1].lowercase() }.distinct().toList()

    private fun time(s: String?): Instant? = s?.let {
      Instant.fromEpochMilliseconds(java.time.OffsetDateTime.parse(it).toInstant().toEpochMilli())
    }
  }
}

private fun JsonObject.uuid(k: String): UUID? = str(k)?.let(UUID::fromString)
private fun JsonObject.int(k: String, def: Int = 0): Int = str(k)?.toIntOrNull() ?: def
