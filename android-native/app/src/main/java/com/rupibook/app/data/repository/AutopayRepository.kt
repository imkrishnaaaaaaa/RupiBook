package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.AutopayEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface AutopayRepository {
  suspend fun create(bookId: UUID, categoryId: UUID, amount: Long, dayOfMonth: Int): AutopayEntity
  suspend fun softDelete(id: UUID)
  fun observeByBook(bookId: UUID): Flow<List<AutopayEntity>>
  fun getActiveAutopay(bookId: UUID): Flow<List<AutopayEntity>>
}

class RoomAutopayRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : AutopayRepository {

  override suspend fun create(bookId: UUID, categoryId: UUID, amount: Long, dayOfMonth: Int): AutopayEntity {
    val autopay = AutopayEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      name = "Autopay ${java.util.Calendar.getInstance().time}",
      amount = amount,
      categoryId = categoryId,
      dayOfMonth = dayOfMonth,
      active = true,
      lastLoggedYm = null,
      createdAt = Clock.System.now(),
      updatedAt = Clock.System.now(),
      deletedAt = null
    )
    db.autopayDao().insert(autopay)
    outboxWriter.enqueue("autopay", autopay.id, "INSERT", autopayToJson(autopay))
    return autopay
  }

  override suspend fun softDelete(id: UUID) {
    val now = Clock.System.now()
    db.autopayDao().softDelete(id, now)
    outboxWriter.enqueue("autopay", id, "DELETE", "{}", baseRemoteVersion = now.toEpochMilliseconds())
  }

  override fun observeByBook(bookId: UUID): Flow<List<AutopayEntity>> = db.autopayDao().getAllByBookId(bookId)

  override fun getActiveAutopay(bookId: UUID): Flow<List<AutopayEntity>> = db.autopayDao().getActiveByBookId(bookId)

  private fun autopayToJson(autopay: AutopayEntity): String {
    return """{"id":"${autopay.id}","book_id":"${autopay.bookId}","name":"${autopay.name}","amount":${autopay.amount},"category_id":"${autopay.categoryId}","day_of_month":${autopay.dayOfMonth},"active":${autopay.active},"last_logged_ym":"${autopay.lastLoggedYm}"}"""
  }
}