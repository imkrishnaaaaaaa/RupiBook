package com.rupibook.app.data.repository

import com.rupibook.app.data.local.dao.OutboxDao
import com.rupibook.app.data.local.entity.OutboxEntry
import kotlinx.datetime.Clock
import java.util.UUID

/**
 * Queues a row change into the outbox so the SyncWorker can push it later.
 * Every local write goes through here, keeping offline-first sync simple.
 */
class OutboxWriter(private val outboxDao: OutboxDao) {

  suspend fun enqueue(
    entityType: String,
    entityId: UUID,
    operation: String,
    payloadJson: String,
    baseRemoteVersion: Long? = null
  ) {
    outboxDao.insert(
      OutboxEntry(
        id = UUID.randomUUID(),
        entityType = entityType,
        entityId = entityId,
        operation = operation,
        payload = payloadJson,
        baseRemoteVersion = baseRemoteVersion,
        createdAt = Clock.System.now(),
        retryCount = 0
      )
    )
  }
}
