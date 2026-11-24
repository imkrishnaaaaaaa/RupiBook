package com.rupibook.app.domain.model

import kotlinx.datetime.Instant
import java.util.UUID

// Enums stored as strings in Room via TypeConverters
enum class AccountType { CASH, BANK, UPI, CREDIT_CARD, WALLET, OTHER }
enum class TransactionType { EXPENSE, INCOME, TRANSFER }
enum class SyncStatus { LOCAL, PENDING, SYNCED, CONFLICT, FAILED }

// Domain models (used by repositories and UI)
data class Book(
  val id: UUID,
  val userId: UUID,
  val name: String,
  val createdAt: Instant,
  val updatedAt: Instant
)

data class Account(
  val id: UUID,
  val bookId: UUID,
  val name: String,
  val type: AccountType,
  val currency: String,
  val openingBalance: Long,
  val archived: Boolean
)

data class Category(
  val id: UUID,
  val bookId: UUID,
  val name: String,
  val icon: String?,
  val sort: Int
)

data class Source(
  val id: UUID,
  val bookId: UUID,
  val categoryId: UUID?,
  val name: String,
  val sort: Int
)

data class PaymentMode(
  val id: UUID,
  val bookId: UUID,
  val name: String,
  val sort: Int
)

data class Expense(
  val id: UUID,
  val bookId: UUID,
  val amount: Long,
  val type: TransactionType,
  val categoryId: UUID,
  val sourceId: UUID?,
  val paymentModeId: UUID?,
  val accountId: UUID?,
  val notes: String,
  val tags: List<String>,
  val spentAt: Instant,
  val createdAt: Instant,
  val updatedAt: Instant
)

data class Budget(
  val id: UUID,
  val bookId: UUID,
  val categoryId: UUID?,
  val monthlyLimit: Long,
  val alertThresholdPct: Int
)

data class Autopay(
  val id: UUID,
  val bookId: UUID,
  val name: String,
  val amount: Long,
  val categoryId: UUID,
  val dayOfMonth: Int,
  val active: Boolean
)

data class CaptureEvent(
  val id: UUID,
  val bookId: UUID,
  val rawText: String,
  val source: String,
  val sender: String?,
  val parsed: String,
  val confidence: Float,
  val status: String,
  val dedupHash: String,
  val createdAt: Instant
)
