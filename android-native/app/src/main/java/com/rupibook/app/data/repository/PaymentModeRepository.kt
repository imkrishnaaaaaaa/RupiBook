package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.PaymentModeEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface PaymentModeRepository {
  suspend fun create(bookId: UUID, name: String, sort: Int): PaymentModeEntity
  suspend fun update(mode: PaymentModeEntity)
  suspend fun softDelete(id: UUID)
  fun observeByBook(bookId: UUID): Flow<List<PaymentModeEntity>>
}

class RoomPaymentModeRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : PaymentModeRepository {

  override suspend fun create(bookId: UUID, name: String, sort: Int): PaymentModeEntity {
    val mode = PaymentModeEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      name = name,
      sort = sort,
      createdAt = Clock.System.now(),
      updatedAt = Clock.System.now(),
      deletedAt = null
    )
    db.paymentModeDao().insert(mode)
    outboxWriter.enqueue("payment_mode", mode.id, "INSERT", paymentModeToJson(mode))
    return mode
  }

  override suspend fun update(mode: PaymentModeEntity) {
    val updated = mode.copy(updatedAt = Clock.System.now())
    db.paymentModeDao().update(updated)
    outboxWriter.enqueue("payment_mode", mode.id, "UPDATE", paymentModeToJson(updated))
  }

  override suspend fun softDelete(id: UUID) {
    val now = Clock.System.now()
    db.paymentModeDao().softDelete(id, now)
    outboxWriter.enqueue("payment_mode", id, "DELETE", "{}", baseRemoteVersion = now.toEpochMilliseconds())
  }

  override fun observeByBook(bookId: UUID): Flow<List<PaymentModeEntity>> = db.paymentModeDao().getByBookId(bookId)

  private fun paymentModeToJson(mode: PaymentModeEntity): String {
    return """{"id":"${mode.id}","book_id":"${mode.bookId}","name":"${mode.name}","sort":${mode.sort}}"""
  }
}