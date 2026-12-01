package com.rupibook.app.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.data.Backup

/** Saves the weekly backup file. Skipped while signed out, since the phone then holds no data. */
class BackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
  override suspend fun doWork(): Result {
    val c = RupiBookApplication.instance.container
    if (c.finance.session.value == null) return Result.success()
    return try {
      Backup.run(applicationContext, c.localDatabase)
      Result.success()
    } catch (e: kotlinx.coroutines.CancellationException) {
      throw e
    } catch (e: Exception) {
      if (runAttemptCount < 3) Result.retry() else Result.failure()
    }
  }
}
