package com.rupibook.app

import android.app.Application
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.rupibook.app.di.AppContainer
import com.rupibook.app.work.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.concurrent.TimeUnit

class RupiBookApplication : Application() {

  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    instance = this
    container = AppContainer(this)
    schedulePeriodicSync()
  }

  private fun schedulePeriodicSync() {
    val constraints = Constraints.Builder()
      .setRequiredNetworkType(NetworkType.CONNECTED)
      .build()

    val request = PeriodicWorkRequestBuilder<SyncWorker>(30, TimeUnit.MINUTES)
      .setConstraints(constraints)
      .build()

    WorkManager.getInstance(this).enqueueUniquePeriodicWork(
      "rupibook_reminders", ExistingPeriodicWorkPolicy.KEEP,
      PeriodicWorkRequestBuilder<com.rupibook.app.work.ReminderWorker>(1, TimeUnit.DAYS).build(),
    )
    WorkManager.getInstance(this).enqueueUniquePeriodicWork(
      "rupibook_backup", ExistingPeriodicWorkPolicy.KEEP,
      PeriodicWorkRequestBuilder<com.rupibook.app.work.BackupWorker>(7, TimeUnit.DAYS).build(),
    )
    WorkManager.getInstance(this).enqueueUniquePeriodicWork(
      "rupibook_sync",
      ExistingPeriodicWorkPolicy.KEEP,
      request
    )
  }

  companion object {
    @JvmStatic
    lateinit var instance: RupiBookApplication
      private set

    val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  }
}