package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.ExpenseEntity
import com.rupibook.app.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import java.util.UUID

interface ExpenseRepository {
  suspend fun create(
    bookId: UUID,
    amount: Long,
    type: TransactionType,
    categoryId: UUID,
    sourceId: UUID?,
    paymentModeId: UUID?,
    accountId: UUID?,
    notes: String,
    tags: List<String>,
    spentAt: Instant
  ): ExpenseEntity

  suspend fun softDelete(id: UUID)
  fun observeByBook(bookId: UUID): Flow<List<ExpenseEntity>>
  suspend fun totalExpensesInRange(bookId: UUID, start: Instant, end: Instant): Long
  suspend fun totalIncomeInRange(bookId: UUID, start: Instant, end: Instant): Long
}

class RoomExpenseRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : ExpenseRepository {

  override suspend fun create(
    bookId: UUID,
    amount: Long,
    type: TransactionType,
    categoryId: UUID,
    sourceId: UUID?,
    paymentModeId: UUID?,
    accountId: UUID?,
    notes: String,
    tags: List<String>,
    spentAt: Instant
  ): ExpenseEntity {
    val now = Clock.System.now()
    val expense = ExpenseEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      amount = amount,
      type = type,
      categoryId = categoryId,
      sourceId = sourceId,
      paymentModeId = paymentModeId,
      accountId = accountId,
      notes = notes,
      tags = tags,
      spentAt = spentAt,
      createdAt = now,
      updatedAt = now,
      deletedAt = null
    )
    db.expenseDao().insert(expense)
    outboxWriter.enqueue("expense", expense.id, "INSERT", expenseToJson(expense))
    return expense
  }

  override suspend fun softDelete(id: UUID) {
    val now = Clock.System.now()
    db.expenseDao().softDelete(id, now)
    outboxWriter.enqueue("expense", id, "DELETE", "{}", baseRemoteVersion = now.toEpochMilliseconds())
  }

  override fun observeByBook(bookId: UUID): Flow<List<ExpenseEntity>> = db.expenseDao().getAllByBookId(bookId)

  override suspend fun totalExpensesInRange(bookId: UUID, start: Instant, end: Instant): Long =
    db.expenseDao().getTotalExpensesInRange(bookId, start, end) ?: 0L

  override suspend fun totalIncomeInRange(bookId: UUID, start: Instant, end: Instant): Long =
    db.expenseDao().getTotalIncomeInRange(bookId, start, end) ?: 0L

  private fun expenseToJson(expense: ExpenseEntity): String {
    val tagsJson = expense.tags.joinToString(",") { "\"$it\"" }
    return """{"id":"${expense.id}","book_id":"${expense.bookId}","amount":${expense.amount},"type":"${expense.type.name}","category_id":"${expense.categoryId}","source_id":"${expense.sourceId ?: "null"}","payment_mode_id":"${expense.paymentModeId ?: "null"}","account_id":"${expense.accountId ?: "null"}","notes":"${expense.notes}","tags":[${tagsJson}],"spent_at":"${expense.spentAt}"}"""
  }
}
