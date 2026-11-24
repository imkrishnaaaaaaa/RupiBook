package com.rupibook.app.automation.share

import android.app.Activity
import android.content.Context
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.data.local.entity.CaptureEventEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Handles ACTION_SEND share intents. Extracts text and queues a capture.
 */
object ShareCapture {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  fun saveFromShare(activity: Activity, text: String) {
    val timestamp = System.currentTimeMillis()
    val hash = generateDedupHash("share", "share_sheet", text, timestamp)

    scope.launch {
      val container = RupiBookApplication.instance.container
      val captureRepo = container.captureRepository
      val bookRepo = container.bookRepository
      val user = UUID.fromString("00000000-0000-0000-0000-000000000000")
      val book = bookRepo.getLatest(user) ?: return@launch

      val parsed = mapOf("shared_text" to text).toString()

      captureRepo.saveCapture(
        bookId = book.id,
        rawText = text,
        source = "share",
        sender = "share_sheet",
        parsed = parsed,
        confidence = 0.4f,
        dedupHash = hash
      )
    }
  }

  fun generateDedupHash(source: String, sender: String, text: String, timestampMillis: Long): String {
    val input = "$source|$sender|$text|${timestampMillis / 60000}"
    return java.security.MessageDigest.getInstance("SHA-256")
      .digest(input.toByteArray())
      .joinToString("") { "%02x".format(it) }
  }
}
