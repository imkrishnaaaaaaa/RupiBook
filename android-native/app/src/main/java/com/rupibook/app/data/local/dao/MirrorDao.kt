package com.rupibook.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.rupibook.app.data.local.entity.BookEntity
import com.rupibook.app.data.local.entity.BudgetEntity
import com.rupibook.app.data.local.entity.CategoryEntity
import com.rupibook.app.data.local.entity.ExpenseEntity
import com.rupibook.app.data.local.entity.PaymentModeEntity
import com.rupibook.app.data.local.entity.SourceEntity
import com.rupibook.app.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import java.util.UUID

// Local copy of the server rows for one book. The sync keeps it equal to Supabase.
@Dao
interface MirrorDao {
  @Upsert suspend fun upsertBooks(rows: List<BookEntity>)
  @Upsert suspend fun upsertCategories(rows: List<CategoryEntity>)
  @Upsert suspend fun upsertSources(rows: List<SourceEntity>)
  @Upsert suspend fun upsertModes(rows: List<PaymentModeEntity>)
  @Upsert suspend fun upsertBudgets(rows: List<BudgetEntity>)
  @Upsert suspend fun upsertExpenses(rows: List<ExpenseEntity>)

  @Query("SELECT * FROM books WHERE user_id = :userId ORDER BY created_at")
  suspend fun booksFor(userId: UUID): List<BookEntity>

  @Query("SELECT * FROM categories WHERE book_id = :bookId AND deleted_at IS NULL ORDER BY sort, name")
  fun categories(bookId: UUID): Flow<List<CategoryEntity>>

  @Query("SELECT * FROM sources WHERE book_id = :bookId AND deleted_at IS NULL ORDER BY sort, name")
  fun sources(bookId: UUID): Flow<List<SourceEntity>>

  @Query("SELECT * FROM payment_modes WHERE book_id = :bookId AND deleted_at IS NULL ORDER BY sort, name")
  fun modes(bookId: UUID): Flow<List<PaymentModeEntity>>

  @Query("SELECT * FROM budgets WHERE book_id = :bookId AND deleted_at IS NULL")
  fun budgets(bookId: UUID): Flow<List<BudgetEntity>>

  @Query("SELECT * FROM expenses WHERE book_id = :bookId AND deleted_at IS NULL ORDER BY spent_at DESC")
  fun expenses(bookId: UUID): Flow<List<ExpenseEntity>>

  @Query("SELECT * FROM expenses WHERE book_id = :bookId AND sync_status = :status")
  suspend fun expensesWithStatus(bookId: UUID, status: SyncStatus): List<ExpenseEntity>

  @Query("SELECT id FROM expenses WHERE book_id = :bookId AND sync_status = :status")
  suspend fun expenseIdsWithStatus(bookId: UUID, status: SyncStatus): List<UUID>

  @Query("SELECT * FROM expenses WHERE id = :id")
  suspend fun expense(id: UUID): ExpenseEntity?

  // Marks a row uploaded only if nobody edited it while the upload ran.
  @Query("UPDATE expenses SET sync_status = 'SYNCED' WHERE id = :id AND updated_at = :updatedAt AND sync_status IN ('PENDING', 'FAILED')")
  suspend fun markSynced(id: UUID, updatedAt: kotlinx.datetime.Instant)

  @Query("UPDATE expenses SET sync_status = 'FAILED' WHERE id = :id AND updated_at = :updatedAt")
  suspend fun markFailed(id: UUID, updatedAt: kotlinx.datetime.Instant)

  // Removes a deleted row after the server delete, unless Undo brought it back meanwhile.
  @Query("DELETE FROM expenses WHERE id = :id AND deleted_at IS NOT NULL")
  suspend fun dropDeleted(id: UUID)

  @Query("SELECT COUNT(*) FROM expenses WHERE book_id = :bookId AND sync_status IN ('PENDING', 'FAILED')")
  suspend fun unsentCount(bookId: UUID): Int

  @Query("SELECT COUNT(*) FROM expenses WHERE book_id = :bookId AND sync_status = 'FAILED'")
  fun failedCount(bookId: UUID): kotlinx.coroutines.flow.Flow<Int>

  @Query("DELETE FROM expenses WHERE id IN (:ids)")
  suspend fun deleteExpenses(ids: List<UUID>)

  @Query("SELECT id, account_id FROM expenses WHERE book_id = :bookId AND account_id IS NOT NULL")
  suspend fun accountLinks(bookId: UUID): List<AccountLink>

  @Query("DELETE FROM categories WHERE book_id = :bookId AND id NOT IN (:keep)")
  suspend fun pruneCategories(bookId: UUID, keep: List<UUID>)

  @Query("DELETE FROM sources WHERE book_id = :bookId AND id NOT IN (:keep)")
  suspend fun pruneSources(bookId: UUID, keep: List<UUID>)

  @Query("DELETE FROM payment_modes WHERE book_id = :bookId AND id NOT IN (:keep)")
  suspend fun pruneModes(bookId: UUID, keep: List<UUID>)

  @Query("DELETE FROM budgets WHERE book_id = :bookId AND id NOT IN (:keep)")
  suspend fun pruneBudgets(bookId: UUID, keep: List<UUID>)
}

data class AccountLink(val id: UUID, @androidx.room.ColumnInfo(name = "account_id") val accountId: UUID)
