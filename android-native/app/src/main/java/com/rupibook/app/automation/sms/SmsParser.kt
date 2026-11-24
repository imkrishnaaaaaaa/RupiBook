package com.rupibook.app.automation.sms

import java.security.MessageDigest

/**
 * Parses a bank or UPI SMS into a possible expense entry.
 * Returns a SmsParseResult with amount in paise (Long?), merchant, and confidence.
 */
object SmsParser {

  private val amountRegex = Regex("(?:Rs\\.?|\\u20B9|INR)\\s*([0-9,]+(?:\\.[0-9]+)?)", RegexOption.IGNORE_CASE)
  private val merchantRegex = Regex("(?:at|from|to|@|paid to)\\s+([A-Za-z0-9\\s&'-]+)", RegexOption.IGNORE_CASE)
  private val dateRegex = Regex("(\\d{2}/\\d{2}/\\d{4})")

  private val knownSenders = listOf(
    "HDFC", "ICICI", "SBI", "AXIS", "KOTAK", "IDFC", "INDUSIND",
    "YES", "RBL", "FEDERAL", "GPAY", "GOOGLEPAY", "PHONEPE", "PAYTM",
    "AMAZONPAY", "UPI"
  )

  fun parse(sender: String, body: String): SmsParseResult {
    val isKnownSender = knownSenders.any { sender.uppercase().contains(it) }

    val amountPaise = extractAmount(body)
    if (amountPaise == null) {
      return SmsParseResult(amount = null, merchant = null, date = null, confidence = 0f)
    }

    val merchant = extractMerchant(body)
    val date = dateRegex.find(body)?.groupValues?.get(1)
    // Known bank/UPI sender is trustworthy. Unknown sender is a guess.
    val confidence = if (isKnownSender) 0.8f else 0.3f

    return SmsParseResult(amount = amountPaise, merchant = merchant, date = date, confidence = confidence)
  }

  private fun extractAmount(body: String): Long? {
    val match = amountRegex.find(body) ?: return null
    val raw = match.groupValues[1].replace(",", "")
    val value = raw.toDoubleOrNull() ?: return null
    // Amount in rupees -> paise, rounded to nearest whole paise
    return (value * 100).toLong()
  }

  private fun extractMerchant(body: String): String? {
    val match = merchantRegex.find(body) ?: return null
    var merchant = match.groupValues[1].trim()
    // Stop at a period, " via ", or " Transaction " so we don't capture the tail of the message
    val stopIndex = listOf(
      merchant.indexOf('.'),
      merchant.lowercase().indexOf(" via "),
      merchant.lowercase().indexOf(" transaction ")
    ).filter { it > 0 }.minOrNull()
    if (stopIndex != null) merchant = merchant.substring(0, stopIndex)
    return merchant.trim().takeIf { it.isNotBlank() }
  }
}

data class SmsParseResult(
  val amount: Long?,
  val merchant: String?,
  val date: String?,
  val confidence: Float
)

/**
 * Deduplication hash. Same sender + text + minute -> same hash.
 * Prevents the same SMS from being captured twice.
 */
fun generateDedupHash(source: String, sender: String, text: String, timestampMillis: Long): String {
  val input = "$source|$sender|$text|${timestampMillis / 60000}"
  return MessageDigest.getInstance("SHA-256")
    .digest(input.toByteArray())
    .joinToString("") { "%02x".format(it) }
}
