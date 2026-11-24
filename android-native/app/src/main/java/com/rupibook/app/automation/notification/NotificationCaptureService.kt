package com.rupibook.app.automation.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.rupibook.app.RupiBookApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.UUID

class NotificationCaptureService : NotificationListenerService() {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val watchedPackages = setOf(
    "com.hdfc.bank", "com.icici.bank", "com.sbi", "com.axis.bank",
    "com.kotak.mahindra", "com.idfc.firstbank", "com.indusind", "com.yesbank",
    "com.rbl.bank", "com.federalbank",
    "com.google.android.apps.nbu.paisa.user", // Google Pay
    "com.phonepe.app", "net.one97.paytm", "in.amazon.mShop.shopping"
  )

  override fun onNotificationPosted(sbn: StatusBarNotification) {
    if (!watchedPackages.contains(sbn.packageName)) return
    val text = extractText(sbn) ?: return
    if (!looksLikeTransaction(text)) return

    val hash = generateDedupHash("notification", sbn.packageName, text, System.currentTimeMillis())
    scope.launch {
      val container = RupiBookApplication.instance.container
      val captureRepo = container.captureRepository
      val bookRepo = container.bookRepository
      val book = bookRepo.getLatest(UUID.fromString("00000000-0000-0000-0000-000000000000")) ?: return@launch
      captureRepo.saveCapture(book.id, text, "notification", sbn.packageName, "{\"raw\":\"$text\"}", 0.6f, hash)
    }
  }

  private fun extractText(sbn: StatusBarNotification): String? {
    val b = sbn.notification.extras
    return b.getCharSequence("android.text")?.toString()
      ?: b.getCharSequenceArray("android.textLines")?.joinToString(" ") { it.toString() }
      ?: b.getCharSequence("android.bigText")?.toString()
  }

  private fun looksLikeTransaction(text: String): Boolean {
    val t = text.lowercase()
    return t.contains("rs") || t.contains("₹") || t.contains("inr")
      || t.contains("debited") || t.contains("credited") || t.contains("paid")
  }

  private fun generateDedupHash(src: String, snd: String, txt: String, ts: Long): String {
    val input = "$src|$snd|$txt|${ts / 60000}"
    return java.security.MessageDigest.getInstance("SHA-256").digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
  }
}
