package com.rupibook.app.data.sync

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.dao.OutboxDao
import com.rupibook.app.data.local.entity.OutboxEntry
import com.rupibook.app.data.remote.RemoteDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import java.util.*

interface SyncEngine {
  suspend fun pushLocalChanges(): PushResult
  suspend fun pullRemoteChanges(): PullResult
  suspend fun fullSync(): SyncResult
  val syncStatus: Flow<SyncState>
}

data class PushResult(
  val pushed: Int,
  val failed: Int,
  val conflicts: List<ConflictInfo>
)

data class PullResult(
  val pulled: Int,
  val applied: Int,
  val skipped: Int
)

data class SyncResult(
  val push: PushResult,
  val pull: PullResult
)

data class ConflictInfo(
  val entityType: String,
  val entityId: UUID,
  val localVersion: Long,
  val remoteVersion: Long
)

sealed interface SyncState {
  data class Idle(val lastSync: Instant?) : SyncState
  data class Syncing(val progress: String) : SyncState
  data class Error(val message: String, val retryable: Boolean) : SyncState
  data class Success(val result: SyncResult) : SyncState
}

class SupabaseSyncEngine(
  private val db: AppDatabase,
  private val outboxDao: OutboxDao,
  private val remoteDb: RemoteDatabase,
  private val conflictResolver: ConflictResolver
) : SyncEngine {

  private val _syncStatus = MutableStateFlow<SyncState>(SyncState.Idle(null))
  override val syncStatus: Flow<SyncState> = _syncStatus.asStateFlow()

  override suspend fun pushLocalChanges(): PushResult {
    _syncStatus.value = SyncState.Syncing("Pushing local changes...")
    return try {
      val pending = outboxDao.getPending(100)
      var pushed = 0
      var failed = 0
      val conflicts = mutableListOf<ConflictInfo>()

      for (entry in pending) {
        val result = remoteDb.applyOutboxEntry(entry)
        if (result.isSuccess) {
          outboxDao.delete(entry.id)
          pushed++
        } else {
          val exception = result.exceptionOrNull()
          if (exception is ConflictException) {
            conflicts.add(ConflictInfo(
              entityType = entry.entityType,
              entityId = entry.entityId,
              localVersion = entry.baseRemoteVersion ?: 0,
              remoteVersion = exception.remoteVersion
            ))
          } else {
            outboxDao.incrementRetry(entry.id)
            failed++
          }
        }
      }

      _syncStatus.value = SyncState.Idle(Clock.System.now())
      PushResult(pushed, failed, conflicts)
    } catch (e: Exception) {
      _syncStatus.value = SyncState.Error(e.message ?: "Push failed", true)
      PushResult(0, 0, emptyList())
    }
  }

  override suspend fun pullRemoteChanges(): PullResult {
    _syncStatus.value = SyncState.Syncing("Pulling remote changes...")
    return try {
      // TODO: Implement pull from Supabase
      val pulled = 0
      val applied = 0
      val skipped = 0

      _syncStatus.value = SyncState.Idle(Clock.System.now())
      PullResult(pulled, applied, skipped)
    } catch (e: Exception) {
      _syncStatus.value = SyncState.Error(e.message ?: "Pull failed", true)
      PullResult(0, 0, 0)
    }
  }

  override suspend fun fullSync(): SyncResult {
    val pushResult = pushLocalChanges()
    val pullResult = pullRemoteChanges()
    val result = SyncResult(pushResult, pullResult)
    _syncStatus.value = SyncState.Success(result)
    return result
  }
}

interface ConflictResolver {
  fun resolve(local: Any, remote: Any, base: Any?): Any
}

class LastWriteWinsResolver : ConflictResolver {
  override fun resolve(local: Any, remote: Any, base: Any?): Any {
    return remote
  }
}

class ConflictException(
  val remoteVersion: Long,
  message: String
) : Exception(message)