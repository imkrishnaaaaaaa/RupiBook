package com.rupibook.app.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.json.Json
import java.util.*

class KtorRemoteDatabase(
  private val httpClient: HttpClient,
  private val baseUrl: String,
  private val anonKey: String
) : RemoteDatabase {

  private val json = Json { ignoreUnknownKeys = true }

  override suspend fun applyOutboxEntry(entry: com.rupibook.app.data.local.entity.OutboxEntry): Result<Unit> {
    return try {
      val table = when (entry.entityType) {
        "book" -> "books"
        "account" -> "accounts"
        "category" -> "categories"
        "source" -> "sources"
        "payment_mode" -> "payment_modes"
        "expense" -> "expenses"
        "budget" -> "budgets"
        "autopay" -> "autopay"
        "capture_event" -> "capture_events"
        else -> throw IllegalArgumentException("Unknown entity type: ${entry.entityType}")
      }

      val fullUrl = "$baseUrl/rest/v1/$table"
      val response = when (entry.operation) {
        "INSERT" -> httpClient.post(fullUrl) {
          authHeaders()
          contentType(ContentType.Application.Json)
          setBody(entry.payload)
        }
        "UPDATE" -> httpClient.patch("$fullUrl?id=eq.${entry.entityId}") {
          authHeaders()
          contentType(ContentType.Application.Json)
          setBody(entry.payload)
        }
        "DELETE" -> httpClient.delete("$fullUrl?id=eq.${entry.entityId}") {
          authHeaders()
        }
        else -> throw IllegalArgumentException("Unknown operation: ${entry.operation}")
      }

      if (response.status.isSuccess()) {
        Result.success(Unit)
      } else {
        Result.failure(Exception("Failed to apply outbox entry: ${response.status} ${response.bodyAsText()}"))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun getTableChanges(table: String, since: Instant): Result<List<Map<String, Any>>> {
    return try {
      val fullUrl = "$baseUrl/rest/v1/$table"
      val response = httpClient.get("$fullUrl?updated_at=gt.${since.toString()}") {
        authHeaders()
        contentType(ContentType.Application.Json)
      }
      if (response.status.isSuccess()) {
        val data = json.decodeFromString<List<Map<String, Any>>>(response.bodyAsText())
        Result.success(data)
      } else {
        Result.failure(Exception("Failed to get table changes: ${response.status} ${response.bodyAsText()}"))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  @Suppress("UNCHECKED_CAST")
  override suspend fun getCurrentUser(): Result<User?> {
    return try {
      val url = "$baseUrl/auth/v1/user"
      val response = httpClient.get(url) { authHeaders() }
      if (response.status.isSuccess()) {
        val jsonData = json.decodeFromString<Map<String, Any>>(response.bodyAsText())
        val email = (jsonData["email"] as? String) ?: ""
        val userMetadata = (jsonData["user_metadata"] as? Map<String, Any>) ?: emptyMap()
        val user = User(
          id = UUID.fromString(jsonData["id"] as String),
          email = email,
          userMetadata = userMetadata
        )
        Result.success(user)
      } else if (response.status.value == 401) {
        Result.success(null)
      } else {
        Result.failure(Exception("Failed to get current user: ${response.status} ${response.bodyAsText()}"))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override val authState: Flow<User?> = flow {
    while (true) {
      val user = getCurrentUser().getOrNull()
      emit(user)
      delay(30_000)
    }
  }

  private fun io.ktor.client.request.HttpRequestBuilder.authHeaders() {
    header(HttpHeaders.Authorization, "Bearer $anonKey")
    header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
    header("apikey", anonKey)
  }
}