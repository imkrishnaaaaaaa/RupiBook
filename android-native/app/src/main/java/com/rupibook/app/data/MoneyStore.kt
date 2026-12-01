package com.rupibook.app.data

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.AccountEntity
import com.rupibook.app.data.local.entity.CreditScoreEntity
import com.rupibook.app.data.local.entity.NotificationEntity
import com.rupibook.app.data.local.entity.SettingEntity
import com.rupibook.app.data.remote.Supabase
import com.rupibook.app.data.remote.str
import com.rupibook.app.data.session.SessionStore
import com.rupibook.app.domain.model.AccountType
import com.rupibook.app.domain.model.SyncStatus
import com.rupibook.app.work.Notifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import java.math.BigDecimal
import java.util.UUID

/**
 * Accounts, credit scores, notifications and settings.
 * The phone writes them first, then sync uploads them. Until the server tables exist
 * (migrations 001 and 002), rows wait on the phone as PENDING and nothing is lost.
 */
class MoneyStore(db: AppDatabase, private val api: Supabase, private val store: SessionStore, private val notifier: Notifier) {
  private val dao = db.localDao()
  private fun book(): UUID? = store.session.value?.bookId?.let(UUID::fromString)
  private fun now() = Clock.System.now()

  /** True once the server has the accounts table, so expenses may carry account_id. */
  @Volatile var serverHasAccounts = false; private set

  fun accounts(): Flow<List<AccountEntity>> = book()?.let(dao::accounts) ?: emptyFlow()
  fun scores(): Flow<List<CreditScoreEntity>> = book()?.let(dao::scores) ?: emptyFlow()
  fun notes(): Flow<List<NotificationEntity>> = book()?.let(dao::notes) ?: emptyFlow()
  fun settings(): Flow<List<SettingEntity>> = book()?.let(dao::settings) ?: emptyFlow()

  suspend fun saveAccount(a: AccountEntity) = dao.upsertAccounts(listOf(a.copy(bookId = book()!!, updatedAt = now(), syncStatus = SyncStatus.PENDING)))
  suspend fun deleteAccount(a: AccountEntity) = dao.upsertAccounts(listOf(a.copy(deletedAt = now(), syncStatus = SyncStatus.PENDING)))

  suspend fun addScore(score: Int, bureau: String, at: Instant, note: String) =
    dao.upsertScores(listOf(CreditScoreEntity(UUID.randomUUID(), book()!!, score, bureau, at, note)))
  suspend fun updateScore(s: CreditScoreEntity) = dao.upsertScores(listOf(s.copy(syncStatus = SyncStatus.PENDING)))
  suspend fun restoreScore(s: CreditScoreEntity) = dao.upsertScores(listOf(s.copy(deletedAt = null, syncStatus = SyncStatus.PENDING)))
  suspend fun deleteScore(s: CreditScoreEntity) = dao.upsertScores(listOf(s.copy(deletedAt = now(), syncStatus = SyncStatus.PENDING)))

  suspend fun setting(key: String): String? = book()?.let { dao.setting(it, key)?.value }
  suspend fun setSetting(key: String, value: String) { book()?.let { dao.upsertSettings(listOf(SettingEntity(it, key, value))) } }

  /** Saves to the bell list and, if asked, also shows a phone notification. */
  suspend fun notify(type: String, title: String, body: String, push: Boolean = false) {
    val b = book() ?: return
    dao.upsertNotes(listOf(NotificationEntity(UUID.randomUUID(), b, type, "{}", null, now(), title, body)))
    if (push) notifier.show(title, body)
  }
  suspend fun markRead(n: NotificationEntity) = dao.upsertNotes(listOf(n.copy(readAt = now(), syncStatus = SyncStatus.PENDING)))
  suspend fun readAll() { book()?.let { dao.readAll(it, now().toEpochMilliseconds()) } }
  suspend fun restoreNote(n: NotificationEntity) = dao.upsertNotes(listOf(n.copy(deletedAt = null, syncStatus = SyncStatus.PENDING)))
  suspend fun deleteNote(n: NotificationEntity) = dao.upsertNotes(listOf(n.copy(deletedAt = now(), syncStatus = SyncStatus.PENDING)))

  /** Rows written on this phone that the server does not have yet. */
  suspend fun unsentCount(b: UUID): Int =
    dao.accountsWith(b, SyncStatus.PENDING).size + dao.scoresWith(b, SyncStatus.PENDING).size + dao.settingsWith(b, SyncStatus.PENDING).size

  /** Demo mode never talks to the server: pending rows just count as uploaded. */
  suspend fun markAllSynced(b: UUID) {
    dao.accountsWith(b, SyncStatus.PENDING).let { r -> dao.upsertAccounts(r.filter { it.deletedAt == null }.map { it.copy(syncStatus = SyncStatus.SYNCED) }); dao.deleteAccounts(r.filter { it.deletedAt != null }.map { it.id }) }
    dao.scoresWith(b, SyncStatus.PENDING).let { r -> dao.upsertScores(r.filter { it.deletedAt == null }.map { it.copy(syncStatus = SyncStatus.SYNCED) }); dao.deleteScores(r.filter { it.deletedAt != null }.map { it.id }) }
    dao.notesWith(b, SyncStatus.PENDING).let { r -> dao.upsertNotes(r.filter { it.deletedAt == null }.map { it.copy(syncStatus = SyncStatus.SYNCED) }); dao.deleteNotes(r.filter { it.deletedAt != null }.map { it.id }) }
    dao.upsertSettings(dao.settingsWith(b, SyncStatus.PENDING).map { it.copy(syncStatus = SyncStatus.SYNCED) })
  }

  /** Each table syncs on its own. A missing server table only skips that table. */
  suspend fun sync(b: UUID) {
    serverHasAccounts = runCatching {
      push("accounts", dao.accountsWith(b, SyncStatus.PENDING), { it.id }, { it.deletedAt != null }, { it.json() },
        { dao.upsertAccounts(listOf(it.copy(syncStatus = SyncStatus.SYNCED))) }, dao::deleteAccounts)
      val remote = pull("accounts", b).map { it.toAccount(b) }
      keepRemote(remote, dao.accountsWith(b, SyncStatus.PENDING).map { it.id }, { it.id }, dao::upsertAccounts)
      dao.deleteAccounts(dao.accountsWith(b, SyncStatus.SYNCED).map { it.id } - remote.map { it.id }.toSet())
    }.isSuccess
    runCatching {
      push("credit_scores", dao.scoresWith(b, SyncStatus.PENDING), { it.id }, { it.deletedAt != null }, { it.json() },
        { dao.upsertScores(listOf(it.copy(syncStatus = SyncStatus.SYNCED))) }, dao::deleteScores)
      val remote = pull("credit_scores", b).map { it.toScore(b) }
      keepRemote(remote, dao.scoresWith(b, SyncStatus.PENDING).map { it.id }, { it.id }, dao::upsertScores)
      dao.deleteScores(dao.scoresWith(b, SyncStatus.SYNCED).map { it.id } - remote.map { it.id }.toSet())
    }
    runCatching {
      push("notifications", dao.notesWith(b, SyncStatus.PENDING), { it.id }, { it.deletedAt != null }, { it.json() },
        { dao.upsertNotes(listOf(it.copy(syncStatus = SyncStatus.SYNCED))) }, dao::deleteNotes)
      val remote = pull("notifications", b).map { it.toNote(b) }
      keepRemote(remote, dao.notesWith(b, SyncStatus.PENDING).map { it.id }, { it.id }, dao::upsertNotes)
      dao.deleteNotes(dao.notesWith(b, SyncStatus.SYNCED).map { it.id } - remote.map { it.id }.toSet())
    }
    runCatching {
      val pending = dao.settingsWith(b, SyncStatus.PENDING)
      if (pending.isNotEmpty()) api.upsert("book_settings", pending.map { buildJsonObject { put("book_id", b.toString()); put("key", it.key); put("value", it.value) } })
      dao.upsertSettings(pending.map { it.copy(syncStatus = SyncStatus.SYNCED) })
      val keep = pending.map { it.key }.toSet()
      dao.upsertSettings(pull("book_settings", b).filter { it.str("key") !in keep }
        .map { SettingEntity(b, it.str("key")!!, it.str("value") ?: "", SyncStatus.SYNCED) })
    }
  }

  private suspend fun <T> push(
    table: String, rows: List<T>, id: (T) -> UUID, gone: (T) -> Boolean, json: (T) -> JsonObject,
    synced: suspend (T) -> Unit, drop: suspend (List<UUID>) -> Unit,
  ) {
    for (r in rows) if (gone(r)) { api.delete(table, id(r).toString()); drop(listOf(id(r))) } else { api.upsert(table, listOf(json(r))); synced(r) }
  }

  private suspend fun pull(table: String, b: UUID): List<JsonObject> =
    api.select(table, "select=*&book_id=eq.$b").map { it.jsonObject }.filter { it.str("deleted_at") == null }

  private suspend fun <T> keepRemote(remote: List<T>, pendingIds: List<UUID>, id: (T) -> UUID, upsert: suspend (List<T>) -> Unit) {
    val skip = pendingIds.toSet()
    upsert(remote.filter { id(it) !in skip })
  }

  private fun AccountEntity.json() = buildJsonObject {
    put("id", id.toString()); put("book_id", bookId.toString()); put("name", name); put("type", type.server())
    put("currency", currency); put("opening_balance", BigDecimal.valueOf(openingBalance, 2).toPlainString()); put("archived", archived)
    put("bank_name", bankName); put("account_number", number); put("ifsc", ifsc); put("customer_id", customerId)
    put("credit_limit", creditLimit?.let { BigDecimal.valueOf(it, 2).toPlainString() }); put("bill_day", billDay); put("due_day", dueDay)
  }
  private fun JsonObject.toAccount(b: UUID): AccountEntity {
    val t = time(str("created_at")) ?: now()
    return AccountEntity(
      UUID.fromString(str("id")), b, str("name") ?: "", accountType(str("type")), str("currency") ?: "INR",
      FinanceRepository.paise(str("opening_balance")), str("archived") == "true", t, time(str("updated_at")) ?: t, null, SyncStatus.SYNCED,
      str("bank_name"), str("account_number"), str("ifsc"), str("customer_id"),
      str("credit_limit")?.let(FinanceRepository::paise), str("bill_day")?.toIntOrNull(), str("due_day")?.toIntOrNull(),
    )
  }
  private fun CreditScoreEntity.json() = buildJsonObject {
    put("id", id.toString()); put("book_id", bookId.toString()); put("score", score); put("bureau", bureau)
    put("checked_at", checkedAt.toString()); put("note", note)
  }
  private fun JsonObject.toScore(b: UUID) = CreditScoreEntity(
    UUID.fromString(str("id")), b, str("score")!!.toInt(), str("bureau") ?: "CIBIL", time(str("checked_at")) ?: now(), str("note") ?: "",
    null, SyncStatus.SYNCED,
  )
  private fun NotificationEntity.json() = buildJsonObject {
    put("id", id.toString()); put("book_id", bookId.toString()); put("type", type); put("title", title); put("body", body)
    put("read_at", readAt?.toString()); put("created_at", createdAt.toString())
  }
  private fun JsonObject.toNote(b: UUID) = NotificationEntity(
    UUID.fromString(str("id")), b, str("type") ?: "", "{}", time(str("read_at")), time(str("created_at")) ?: now(),
    str("title") ?: "", str("body") ?: "", null, SyncStatus.SYNCED,
  )

  private fun time(s: String?): Instant? = s?.let { Instant.fromEpochMilliseconds(java.time.OffsetDateTime.parse(it).toInstant().toEpochMilli()) }

  // Server names from migration 001: lowercase snake_case of the app's names.
  private fun AccountType.server() = when (this) {
    AccountType.CASH -> "cash"; AccountType.BANK -> "bank"; AccountType.CREDIT_CARD -> "credit_card"
    AccountType.UPI, AccountType.WALLET -> "wallet"; AccountType.OTHER -> "other"
  }
  private fun accountType(s: String?) = when (s) {
    "cash" -> AccountType.CASH; "bank" -> AccountType.BANK; "credit_card" -> AccountType.CREDIT_CARD; "wallet" -> AccountType.WALLET
    else -> AccountType.OTHER
  }
}
