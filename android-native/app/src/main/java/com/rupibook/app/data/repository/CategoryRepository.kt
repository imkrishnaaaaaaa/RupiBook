package com.rupibook.app.data.repository

import com.rupibook.app.data.local.AppDatabase
import com.rupibook.app.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import java.util.UUID

interface CategoryRepository {
  suspend fun create(bookId: UUID, name: String, icon: String?, sort: Int): CategoryEntity
  suspend fun update(category: CategoryEntity)
  suspend fun softDelete(id: UUID)
  fun observeByBook(bookId: UUID): Flow<List<CategoryEntity>>
}

class RoomCategoryRepository(
  private val db: AppDatabase,
  private val outboxWriter: OutboxWriter
) : CategoryRepository {

  override suspend fun create(bookId: UUID, name: String, icon: String?, sort: Int): CategoryEntity {
    val category = CategoryEntity(
      id = UUID.randomUUID(),
      bookId = bookId,
      name = name,
      icon = icon,
      sort = sort,
      createdAt = Clock.System.now(),
      updatedAt = Clock.System.now(),
      deletedAt = null
    )
    db.categoryDao().insert(category)
    outboxWriter.enqueue("category", category.id, "INSERT", categoryToJson(category))
    return category
  }

  override suspend fun update(category: CategoryEntity) {
    val updated = category.copy(updatedAt = Clock.System.now())
    db.categoryDao().update(updated)
    outboxWriter.enqueue("category", category.id, "UPDATE", categoryToJson(updated))
  }

  override suspend fun softDelete(id: UUID) {
    val now = Clock.System.now()
    db.categoryDao().softDelete(id, now)
    outboxWriter.enqueue("category", id, "DELETE", "{}", baseRemoteVersion = now.toEpochMilliseconds())
  }

  override fun observeByBook(bookId: UUID): Flow<List<CategoryEntity>> = db.categoryDao().getByBookId(bookId)

  private fun categoryToJson(category: CategoryEntity): String {
    return """{"id":"${category.id}","book_id":"${category.bookId}","name":"${category.name}","icon":"${category.icon ?: ""}","sort":${category.sort}}"""
  }
}
