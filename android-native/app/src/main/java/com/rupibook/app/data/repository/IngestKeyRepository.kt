package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.IngestKeyEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface IngestKeyRepository {
  suspend fun create(bookId: UUID, keyHash: String, label: String): IngestKeyEntity
  suspend fun softDelete(id: UUID)
  fun observeByBook(bookId: UUID): Flow<List<IngestKeyEntity>>
  suspend fun getByKeyHash(keyHash: String): IngestKeyEntity?
  suspend fun updateLastUsed(id: UUID)
}

class RoomIngestKeyRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : IngestKeyRepository {

  override suspend fun create(bookId: UUID, keyHash: String, label: String): IngestKeyEntity {
    val key = IngestKeyEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      keyHash = keyHash,
      label = label,
      createdAt = Clock.System.now(),
      lastUsedAt = null
    )
    db.ingestKeyDao().insert(key)
    outboxWriter.enqueue("ingest_key", key.id, "INSERT", ingestKeyToJson(key))
    return key
  }

  override suspend fun softDelete(id: UUID) {
    val now = Clock.System.now()
    db.ingestKeyDao().insert(IngestKeyEntity(
      id = id,
      bookId = UUID.randomUUID(),
      keyHash = "",
      label = "",
      createdAt = now,
      lastUsedAt = now
    ))
    outboxWriter.enqueue("ingest_key", id, "DELETE", "{}", baseRemoteVersion = now.toEpochMilliseconds())
  }

  override fun observeByBook(bookId: UUID): Flow<List<IngestKeyEntity>> = db.ingestKeyDao().getByBookId(bookId)

  override suspend fun getByKeyHash(keyHash: String): IngestKeyEntity? {
    val all = db.ingestKeyDao().getByBookId(UUID.randomUUID()) // We'll need to iterate
    // For now, return null - can be implemented with a proper query later
    return null
  }

  override suspend fun updateLastUsed(id: UUID) {
    val now = Clock.System.now()
    val key = IngestKeyEntity(
      id = id,
      bookId = UUID.randomUUID(),
      keyHash = "",
      label = "",
      createdAt = now,
      lastUsedAt = now
    )
    db.ingestKeyDao().insert(key)
    outboxWriter.enqueue("ingest_key", id, "UPDATE", """{"id":"$id","last_used_at":"$now"}""")
  }

  private fun ingestKeyToJson(key: IngestKeyEntity): String {
    return """{"id":"${key.id}","book_id":"${key.bookId}","key_hash":"${key.keyHash}","label":"${key.label}","last_used_at":"${key.lastUsedAt}"}"""
  }
}