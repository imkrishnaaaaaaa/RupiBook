package com.rupibook.app.automation.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.rupibook.app.RupiBookApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Listens for incoming SMS and queues a capture for review if it looks like a
 * bank or UPI transaction. Requires READ_SMS and RECEIVE_SMS.
 */
class SmsCaptureReceiver : BroadcastReceiver() {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

    val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
    val sender = messages.firstOrNull()?.originatingAddress ?: return
    val body = messages.joinToString("") { it.messageBody ?: "" }

    val result = SmsParser.parse(sender, body)
    if (result.amount == null) return // Not a transaction SMS, ignore

    val timestamp = System.currentTimeMillis()
    val hash = generateDedupHash("sms", sender, body, timestamp)

    val parsed = mapOf(
      "amount" to result.amount,
      "merchant" to result.merchant,
      "date" to result.date
    ).toString()

    scope.launch {
      val container = RupiBookApplication.instance.container
      val captureRepo = container.captureRepository
      val bookRepo = container.bookRepository
      // Placeholder user id until auth exists. Replaced by real login later.
      val user = java.util.UUID.fromString("00000000-0000-0000-0000-000000000000")
      val book = bookRepo.getLatest(user) ?: return@launch
      captureRepo.saveCapture(
        bookId = book.id,
        rawText = body,
        source = "sms",
        sender = sender,
        parsed = parsed,
        confidence = result.confidence,
        dedupHash = hash
      )
    }
  }
}
