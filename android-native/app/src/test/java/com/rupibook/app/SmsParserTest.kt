package com.rupibook.app

import com.rupibook.app.automation.sms.SmsParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SmsParserTest {

  @Test
  fun testHdfcSmsParsing() {
    val sender = "HDFCBK"
    val body = "INR 500.00 debited from your A/c XX1234 on 15/01/2024 at SWIGGY BANGALORE. Avl Bal: INR 10,000.00"

    val result = SmsParser.parse(sender, body)

    assertNotNull(result.amount)
    assertEquals(50000L, result.amount!!) // 500.00 * 100 = 50000 paise
    assertTrue(result.confidence > 0.5f)
  }

  @Test
  fun testGpaySmsParsing() {
    val sender = "GPay"
    val body = "You paid ₹250.00 to Zomato via Google Pay. Transaction ID: 1234567890"

    val result = SmsParser.parse(sender, body)

    assertNotNull(result.amount)
    assertEquals(25000L, result.amount!!)
    assertNotNull(result.merchant)
    assertTrue(result.merchant!!.contains("Zomato"))
  }

  @Test
  fun testPhonePeSmsParsing() {
    val sender = "PHONEPE"
    val body = "Rs. 1500.00 sent to Amazon Pay via PhonePe. Ref: 9876543210"

    val result = SmsParser.parse(sender, body)

    assertNotNull(result.amount)
    assertEquals(150000L, result.amount!!)
  }

  @Test
  fun testGenericAmountExtraction() {
    val sender = "UNKNOWN"
    val body = "Your account was charged Rs. 100.50 for Netflix subscription"

    val result = SmsParser.parse(sender, body)

    assertNotNull(result.amount)
    assertEquals(10050L, result.amount!!)
    // Low confidence for unknown sender
    assertTrue(result.confidence < 0.5f)
  }

  @Test
  fun testNoAmountReturnsNull() {
    val sender = "HDFCBK"
    val body = "Welcome to HDFC Bank! Your account is now active."

    val result = SmsParser.parse(sender, body)

    assertNull(result.amount)
    assertEquals(0f, result.confidence, 0.001f)
  }

  @Test
  fun testDedupHashGeneration() {
    val hash1 = generateDedupHash("sms", "HDFCBK", "INR 500 at Swiggy", 1705320000000)
    val hash2 = generateDedupHash("sms", "HDFCBK", "INR 500 at Swiggy", 1705320059000) // Same minute
    val hash3 = generateDedupHash("sms", "HDFCBK", "INR 500 at Swiggy", 1705320060000) // Next minute

    assertEquals(hash1, hash2)
    assertNotEquals(hash1, hash3)
  }

  private fun generateDedupHash(source: String, sender: String, text: String, timestamp: Long): String {
    val input = "$source|$sender|$text|${timestamp / 60000}"
    return java.security.MessageDigest.getInstance("SHA-256").digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
  }
}