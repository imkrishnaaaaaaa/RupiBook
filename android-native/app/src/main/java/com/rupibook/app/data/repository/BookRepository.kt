package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.BookEntity
import com.rupibook.app.data.sync.SyncEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface BookRepository {
  suspend fun create(name: String, userId: UUID): BookEntity
  suspend fun softDelete(id: UUID)
  fun observeByUser(userId: UUID): Flow<List<BookEntity>>
  suspend fun getLatest(userId: UUID): BookEntity?
}

class RoomBookRepository(
  private val db: AppDatabase,
  private val syncEngine: SyncEngine,
  private val outboxWriter: OutboxWriter
) : BookRepository {

  override suspend fun create(name: String, userId: UUID): BookEntity {
    val book = BookEntity(
      id = UUID.randomUUID(),
      userId = userId,
      name = name,
      createdAt = Clock.System.now(),
      updatedAt = Clock.System.now(),
      deletedAt = null
    )
    db.bookDao().insert(book)
    outboxWriter.enqueue("book", book.id, "INSERT", bookToJson(book))
    return book
  }

  override suspend fun softDelete(id: UUID) {
    val now = Clock.System.now()
    db.bookDao().softDelete(id, now)
    outboxWriter.enqueue("book", id, "DELETE", "{}", baseRemoteVersion = now.toEpochMilliseconds())
  }

  override fun observeByUser(userId: UUID): Flow<List<BookEntity>> = db.bookDao().getByUserId(userId)

  override suspend fun getLatest(userId: UUID): BookEntity? = db.bookDao().getLatestByUserId(userId)

  private fun bookToJson(book: BookEntity): String {
    return """{"id":"${book.id}","user_id":"${book.userId}","name":"${book.name}","created_at":"${book.createdAt}","updated_at":"${book.updatedAt}"}"""
  }
}
