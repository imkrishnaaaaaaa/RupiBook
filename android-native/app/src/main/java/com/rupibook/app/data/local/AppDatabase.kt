package com.rupibook.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.rupibook.app.data.local.converters.Converters
import com.rupibook.app.data.local.dao.*
import com.rupibook.app.data.local.entity.*

@Database(
  entities = [
    BookEntity::class,
    AccountEntity::class,
    CategoryEntity::class,
    SourceEntity::class,
    PaymentModeEntity::class,
    ExpenseEntity::class,
    BudgetEntity::class,
    AutopayEntity::class,
    IngestKeyEntity::class,
    NotificationEntity::class,
    CaptureEventEntity::class,
    OutboxEntry::class
  ],
  version = 1,
  exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

  abstract fun bookDao(): BookDao
  abstract fun accountDao(): AccountDao
  abstract fun categoryDao(): CategoryDao
  abstract fun sourceDao(): SourceDao
  abstract fun paymentModeDao(): PaymentModeDao
  abstract fun expenseDao(): ExpenseDao
  abstract fun budgetDao(): BudgetDao
  abstract fun autopayDao(): AutopayDao
  abstract fun ingestKeyDao(): IngestKeyDao
  abstract fun notificationDao(): NotificationDao
  abstract fun captureEventDao(): CaptureEventDao
  abstract fun outboxDao(): OutboxDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "rupibook.db"
        )
          .fallbackToDestructiveMigration()
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}