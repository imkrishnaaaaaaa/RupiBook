package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.AccountEntity
import com.rupibook.app.domain.model.AccountType
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface AccountRepository {
  suspend fun create(bookId: UUID, name: String, type: AccountType, currency: String, openingBalance: Long): AccountEntity
  suspend fun softDelete(id: UUID)
  fun observeByBook(bookId: UUID): Flow<List<AccountEntity>>
  suspend fun getBalance(id: UUID): Long
  suspend fun getOpeningBalance(id: UUID): Long
}

class RoomAccountRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : AccountRepository {

  override suspend fun create(bookId: UUID, name: String, type: AccountType, currency: String, openingBalance: Long): AccountEntity {
    val account = AccountEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      name = name,
      type = type,
      currency = currency,
      openingBalance = openingBalance,
      archived = false,
      createdAt = Clock.System.now(),
      updatedAt = Clock.System.now(),
      deletedAt = null
    )
    db.accountDao().insert(account)
    outboxWriter.enqueue("account", account.id, "INSERT", accountToJson(account))
    return account
  }

  override suspend fun softDelete(id: UUID) {
    val now = Clock.System.now()
    db.accountDao().softDelete(id, now)
    outboxWriter.enqueue("account", id, "DELETE", "{}", baseRemoteVersion = now.toEpochMilliseconds())
  }

  override fun observeByBook(bookId: UUID): Flow<List<AccountEntity>> = db.accountDao().getByBookId(bookId)

  override suspend fun getBalance(id: UUID): Long {
    return db.expenseDao().getAccountBalance(id) ?: 0L
  }

  override suspend fun getOpeningBalance(id: UUID): Long {
    return db.accountDao().getById(id)?.openingBalance ?: 0L
  }

  private fun accountToJson(account: AccountEntity): String {
    return """{"id":"${account.id}","book_id":"${account.bookId}","name":"${account.name}","type":"${account.type.name}","currency":"${account.currency}","opening_balance":${account.openingBalance},"archived":${account.archived}}"""
  }
}
