package com.rupibook.app.data.remote

import com.rupibook.app.data.local.entity.OutboxEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant
import java.util.*

interface RemoteDatabase {
  suspend fun applyOutboxEntry(entry: OutboxEntry): Result<Unit>
  suspend fun getTableChanges(table: String, since: Instant): Result<List<Map<String, Any>>>
  suspend fun getCurrentUser(): Result<User?>
  val authState: Flow<User?>
}

data class User(
  val id: UUID,
  val email: String,
  val userMetadata: Map<String, Any>
)