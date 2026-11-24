package com.rupibook.app.di

import android.content.Context
import com.rupibook.app.BuildConfig
import com.rupibook.app.auth.AuthProvider
import com.rupibook.app.auth.LocalAuthProvider
import com.rupibook.app.auth.SupabaseAuthProvider
import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.dao.OutboxDao
import com.rupibook.app.data.remote.RemoteDatabase
import com.rupibook.app.data.remote.KtorRemoteDatabase
import com.rupibook.app.data.repository.AccountRepository
import com.rupibook.app.data.repository.AutopayRepository
import com.rupibook.app.data.repository.BookRepository
import com.rupibook.app.data.repository.BudgetRepository
import com.rupibook.app.data.repository.CaptureRepository
import com.rupibook.app.data.repository.CategoryRepository
import com.rupibook.app.data.repository.ExpenseRepository
import com.rupibook.app.data.repository.IngestKeyRepository
import com.rupibook.app.data.repository.NotificationRepository
import com.rupibook.app.data.repository.OutboxWriter
import com.rupibook.app.data.repository.PaymentModeRepository
import com.rupibook.app.data.repository.RoomAccountRepository
import com.rupibook.app.data.repository.RoomAutopayRepository
import com.rupibook.app.data.repository.RoomBookRepository
import com.rupibook.app.data.repository.RoomBudgetRepository
import com.rupibook.app.data.repository.RoomCaptureRepository
import com.rupibook.app.data.repository.RoomCategoryRepository
import com.rupibook.app.data.repository.RoomExpenseRepository
import com.rupibook.app.data.repository.RoomIngestKeyRepository
import com.rupibook.app.data.repository.RoomNotificationRepository
import com.rupibook.app.data.repository.RoomPaymentModeRepository
import com.rupibook.app.data.repository.RoomSourceRepository
import com.rupibook.app.data.repository.SourceRepository
import com.rupibook.app.data.sync.ConflictResolver
import com.rupibook.app.data.sync.LastWriteWinsResolver
import com.rupibook.app.data.sync.SupabaseSyncEngine
import com.rupibook.app.data.sync.SyncEngine
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Manual dependency injection container. Every dependency is created lazily so
 * the app starts fast and only builds what it uses.
 */
class AppContainer(
  private val context: Context,
  private val lifecycleOwner: androidx.lifecycle.LifecycleOwner
) {

  val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  val localDatabase: AppDatabase by lazy { AppDatabase.getInstance(context) }

  val outboxDao: OutboxDao by lazy { localDatabase.outboxDao() }

  val httpClient: HttpClient by lazy { createHttpClient() }

  val remoteDatabase: RemoteDatabase by lazy {
    KtorRemoteDatabase(
      httpClient = httpClient,
      baseUrl = BuildConfig.SUPABASE_URL,
      anonKey = BuildConfig.SUPABASE_ANON_KEY
    )
  }

  val conflictResolver: ConflictResolver by lazy { LastWriteWinsResolver() }

  val syncEngine: SyncEngine by lazy {
    SupabaseSyncEngine(
      db = localDatabase,
      outboxDao = outboxDao,
      remoteDb = remoteDatabase,
      conflictResolver = conflictResolver
    )
  }

  val outboxWriter: OutboxWriter by lazy { OutboxWriter(outboxDao) }

  val authProvider: AuthProvider by lazy {
    SupabaseAuthProvider(
      context = context,
      httpClient = httpClient,
      scope = scope
    )
  }

  val bookRepository: BookRepository by lazy {
    RoomBookRepository(localDatabase, syncEngine, outboxWriter)
  }

  val accountRepository: AccountRepository by lazy {
    RoomAccountRepository(localDatabase, outboxWriter)
  }

  val categoryRepository: CategoryRepository by lazy {
    RoomCategoryRepository(localDatabase, outboxWriter)
  }

  val expenseRepository: ExpenseRepository by lazy {
    RoomExpenseRepository(localDatabase, outboxWriter)
  }

  val captureRepository: CaptureRepository by lazy {
    RoomCaptureRepository(localDatabase, outboxWriter)
  }

  val sourceRepository: SourceRepository by lazy {
    RoomSourceRepository(localDatabase, outboxWriter)
  }

  val paymentModeRepository: PaymentModeRepository by lazy {
    RoomPaymentModeRepository(localDatabase, outboxWriter)
  }

  val budgetRepository: BudgetRepository by lazy {
    RoomBudgetRepository(localDatabase, outboxWriter)
  }

  val autopayRepository: AutopayRepository by lazy {
    RoomAutopayRepository(localDatabase, outboxWriter)
  }

  val ingestKeyRepository: IngestKeyRepository by lazy {
    RoomIngestKeyRepository(localDatabase, outboxWriter)
  }

  val notificationRepository: NotificationRepository by lazy {
    RoomNotificationRepository(localDatabase, outboxWriter)
  }

  private fun createHttpClient(): HttpClient {
    return HttpClient(OkHttp) {
      // Configure as needed. ContentNegotiation with JSON is set up by KtorRemoteDatabase.
    }
  }
}