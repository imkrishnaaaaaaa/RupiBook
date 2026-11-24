package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.SourceEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface SourceRepository {
  suspend fun create(bookId: UUID, categoryId: UUID?, name: String, sort: Int): SourceEntity
  suspend fun update(source: SourceEntity)
  suspend fun softDelete(id: UUID)
  fun observeByBook(bookId: UUID): Flow<List<SourceEntity>>
}

class RoomSourceRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : SourceRepository {

  override suspend fun create(bookId: UUID, categoryId: UUID?, name: String, sort: Int): SourceEntity {
    val source = SourceEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      categoryId = categoryId,
      name = name,
      sort = sort,
      createdAt = Clock.System.now(),
      updatedAt = Clock.System.now(),
      deletedAt = null
    )
    db.sourceDao().insert(source)
    outboxWriter.enqueue("source", source.id, "INSERT", sourceToJson(source))
    return source
  }

  override suspend fun update(source: SourceEntity) {
    val updated = source.copy(updatedAt = Clock.System.now())
    db.sourceDao().update(updated)
    outboxWriter.enqueue("source", source.id, "UPDATE", sourceToJson(updated))
  }

  override suspend fun softDelete(id: UUID) {
    val now = Clock.System.now()
    db.sourceDao().softDelete(id, now)
    outboxWriter.enqueue("source", id, "DELETE", "{}", baseRemoteVersion = now.toEpochMilliseconds())
  }

  override fun observeByBook(bookId: UUID): Flow<List<SourceEntity>> = db.sourceDao().getByBookId(bookId)

  private fun sourceToJson(source: SourceEntity): String {
    return """{"id":"${source.id}","book_id":"${source.bookId}","category_id":"${source.categoryId}","name":"${source.name}","sort":${source.sort}}"""
  }
}