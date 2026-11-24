package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface BudgetRepository {
  suspend fun create(bookId: UUID, categoryId: UUID?, monthlyLimit: Long, alertThresholdPct: Int): BudgetEntity
  suspend fun update(budget: BudgetEntity)
  suspend fun softDelete(id: UUID)
  fun observeByBook(bookId: UUID): Flow<List<BudgetEntity>>
  suspend fun getOverallBudget(bookId: UUID): BudgetEntity?
}

class RoomBudgetRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : BudgetRepository {

  override suspend fun create(bookId: UUID, categoryId: UUID?, monthlyLimit: Long, alertThresholdPct: Int): BudgetEntity {
    val budget = BudgetEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      categoryId = categoryId,
      monthlyLimit = monthlyLimit,
      alertThresholdPct = alertThresholdPct,
      createdAt = Clock.System.now(),
      updatedAt = Clock.System.now(),
      deletedAt = null
    )
    db.budgetDao().insert(budget)
    outboxWriter.enqueue("budget", budget.id, "INSERT", budgetToJson(budget))
    return budget
  }

  override suspend fun update(budget: BudgetEntity) {
    val updated = budget.copy(updatedAt = Clock.System.now())
    db.budgetDao().update(updated)
    outboxWriter.enqueue("budget", budget.id, "UPDATE", budgetToJson(updated))
  }

  override suspend fun softDelete(id: UUID) {
    val now = Clock.System.now()
    db.budgetDao().softDelete(id, now)
    outboxWriter.enqueue("budget", id, "DELETE", "{}", baseRemoteVersion = now.toEpochMilliseconds())
  }

  override fun observeByBook(bookId: UUID): Flow<List<BudgetEntity>> = db.budgetDao().getByBookId(bookId)

  override suspend fun getOverallBudget(bookId: UUID): BudgetEntity? = db.budgetDao().getOverallBudget(bookId)

  private fun budgetToJson(budget: BudgetEntity): String {
    return """{"id":"${budget.id}","book_id":"${budget.bookId}","category_id":"${budget.categoryId}","monthly_limit":${budget.monthlyLimit},"alert_threshold_pct":${budget.alertThresholdPct}}"""
  }
}