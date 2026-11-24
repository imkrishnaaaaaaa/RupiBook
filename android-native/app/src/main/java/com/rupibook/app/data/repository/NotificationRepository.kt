package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface NotificationRepository {
  suspend fun create(bookId: UUID, type: String, payload: String): NotificationEntity
  suspend fun markRead(id: UUID)
  fun observeByBook(bookId: UUID): Flow<List<NotificationEntity>>
  suspend fun getUnreadCount(bookId: UUID): Int
}

class RoomNotificationRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : NotificationRepository {

  override suspend fun create(bookId: UUID, type: String, payload: String): NotificationEntity {
    val notification = NotificationEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      type = type,
      payload = payload,
      readAt = null,
      createdAt = Clock.System.now()
    )
    db.notificationDao().insert(notification)
    outboxWriter.enqueue("notification", notification.id, "INSERT", notificationToJson(notification))
    return notification
  }

  override suspend fun markRead(id: UUID) {
    val now = Clock.System.now()
    val notification = NotificationEntity(
      id = id,
      bookId = UUID.randomUUID(),
      type = "",
      payload = "",
      readAt = now,
      createdAt = now
    )
    db.notificationDao().insert(notification)
    outboxWriter.enqueue("notification", id, "UPDATE", """{"id":"$id","read_at":"$now"}""")
  }

  override fun observeByBook(bookId: UUID): Flow<List<NotificationEntity>> = db.notificationDao().getUnreadByBookId(bookId)

  override suspend fun getUnreadCount(bookId: UUID): Int = db.notificationDao().getRecentByBookId(bookId, 100).size

  private fun notificationToJson(notification: NotificationEntity): String {
    return """{"id":"${notification.id}","book_id":"${notification.bookId}","type":"${notification.type}","payload":"${notification.payload}","read_at":"${notification.readAt}","created_at":"${notification.createdAt}"}"""
  }
}