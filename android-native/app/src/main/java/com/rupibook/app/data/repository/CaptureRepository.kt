package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.CaptureEventEntity
import com.rupibook.app.data.local.entity.ExpenseEntity
import com.rupibook.app.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface CaptureRepository {
  /**
   * Saves a raw capture (SMS/OCR/notification) for review. Returns null if a
   * duplicate (same dedupHash) already exists.
   */
  suspend fun saveCapture(
    bookId: UUID,
    rawText: String,
    source: String,
    sender: String?,
    parsed: String,
    confidence: Float,
    dedupHash: String
  ): CaptureEventEntity?

  /** Converts a reviewed capture into a real expense and marks it reviewed. */
  suspend fun convertToExpense(
    captureId: UUID,
    amount: Long,
    categoryId: UUID,
    merchant: String,
    notes: String,
    type: String,
    sourceId: UUID?,
    paymentModeId: UUID?,
    accountId: UUID?
  ): ExpenseEntity?

  /** Marks a capture as duplicate and updates its status. */
  suspend fun markAsDuplicate(captureId: UUID, dedupHash: String)

  /** Gets auto-confirm threshold from settings. */
  suspend fun getAutoConfirmThreshold(): Float

  /** Gets enabled capture sources from settings. */
  suspend fun getEnabledSources(): Set<String>

  fun observePending(bookId: UUID): Flow<List<CaptureEventEntity>>
  suspend fun markReviewed(captureId: UUID)
}

class RoomCaptureRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : CaptureRepository {

  override suspend fun saveCapture(
    bookId: UUID,
    rawText: String,
    source: String,
    sender: String?,
    parsed: String,
    confidence: Float,
    dedupHash: String
  ): CaptureEventEntity? {
    // Ignore if already captured (unique index on dedup_hash catches races too).
    if (db.captureEventDao().getByDedupHash(dedupHash) != null) return null

    val event = CaptureEventEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      rawText = rawText,
      source = source,
      sender = sender,
      parsed = parsed,
      confidence = confidence,
      status = "pending",
      dedupHash = dedupHash,
      createdAt = Clock.System.now(),
      reviewedAt = null
    )
    val rowId = db.captureEventDao().insert(event)
    if (rowId == -1L) return null // dedup collision, already exists

    outboxWriter.enqueue("capture_event", event.id, "INSERT", captureToJson(event))
    return event
  }

  override suspend fun convertToExpense(
    captureId: UUID,
    amount: Long,
    categoryId: UUID,
    merchant: String,
    notes: String,
    type: String,
    sourceId: UUID?,
    paymentModeId: UUID?,
    accountId: UUID?
  ): ExpenseEntity? {
    val capture = db.captureEventDao().getById(captureId) ?: return null
    val now = Clock.System.now()
    val expense = ExpenseEntity(
      id = UUID.randomUUID(),
      bookId = capture.bookId,
      amount = amount,
      type = if (type == "income") TransactionType.INCOME else TransactionType.EXPENSE,
      categoryId = categoryId,
      sourceId = sourceId,
      paymentModeId = paymentModeId,
      accountId = accountId,
      notes = notes.ifBlank { capture.rawText.take(120) },
      tags = listOf(capture.source),
      spentAt = capture.createdAt,
      createdAt = now,
      updatedAt = now,
      deletedAt = null
    )
    db.expenseDao().insert(expense)
    outboxWriter.enqueue("expense", expense.id, "INSERT", expenseToJson(expense))
    db.captureEventDao().updateStatus(captureId, "confirmed", now)
    return expense
  }

  override suspend fun markAsDuplicate(captureId: UUID, dedupHash: String) {
    val now = Clock.System.now()
    db.captureEventDao().updateStatus(captureId, "duplicate", now)
  }

  override suspend fun getAutoConfirmThreshold(): Float {
    // TODO: Read from settings DataStore
    return 0.9f // 90% confidence threshold
  }

  override suspend fun getEnabledSources(): Set<String> {
    // TODO: Read from settings DataStore
    return setOf("sms", "notification", "share", "ocr")
  }

  override fun observePending(bookId: UUID): Flow<List<CaptureEventEntity>> =
    db.captureEventDao().getByBookIdAndStatus(bookId, "pending")

  override suspend fun markReviewed(captureId: UUID) {
    db.captureEventDao().updateStatus(captureId, "reviewed", Clock.System.now())
  }

  private fun captureToJson(event: CaptureEventEntity): String {
    return """{"id":"${event.id}","book_id":"${event.bookId}","raw_text":"${event.rawText}","source":"${event.source}","sender":"${event.sender ?: ""}","parsed":"${event.parsed}","confidence":${event.confidence},"status":"${event.status}","dedup_hash":"${event.dedupHash}"}"""
  }

  private fun expenseToJson(expense: ExpenseEntity): String {
    return """{"id":"${expense.id}","book_id":"${expense.bookId}","amount":${expense.amount},"type":"${expense.type.name}","category_id":"${expense.categoryId}","notes":"${expense.notes}","tags":["${expense.tags.firstOrNull() ?: ""}"],"spent_at":"${expense.spentAt}"}"""
  }
}
