package com.rupibook.app.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.data.sync.SyncEngine

/**
 * Runs a full sync (push local outbox, then pull remote changes) in the
 * background. Scheduled periodically and after each local write.
 */
class SyncWorker(
  context: Context,
  params: WorkerParameters
) : CoroutineWorker(context, params) {

  override suspend fun doWork(): Result {
    val syncEngine: SyncEngine = RupiBookApplication.instance.container.syncEngine
    return try {
      syncEngine.fullSync()
      Result.success()
    } catch (e: Exception) {
      if (runAttemptCount < 3) Result.retry() else Result.failure()
    }
  }
}
