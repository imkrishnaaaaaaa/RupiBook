package com.rupibook.app

import com.rupibook.app.data.FinanceRepository
import com.rupibook.app.ui.components.money
import com.rupibook.app.ui.screens.cleanAmount
import org.junit.Assert.assertEquals
import org.junit.Test

/** The money paths that would cost the most if they broke: the server edge, typed input, and display. */
class MoneyFormatTest {
  @Test fun paiseToServerRupees() {
    assertEquals("123.45", FinanceRepository.rupees(12_345))
    assertEquals("0.05", FinanceRepository.rupees(5))
    assertEquals("100000.00", FinanceRepository.rupees(10_000_000))
  }

  @Test fun serverRupeesToPaise() {
    assertEquals(12_340L, FinanceRepository.paise("123.4"))
    assertEquals(12_345L, FinanceRepository.paise("123.45"))
    assertEquals(0L, FinanceRepository.paise(null))
  }

  @Test fun typedAmountFollowsTheKeypadRule() {
    assertEquals("1.99", cleanAmount("1.99", "1.9"))
    assertEquals("1.99", cleanAmount("1.999", "1.99"))          // a third paise digit is refused
    assertEquals("1234567", cleanAmount("1234567", "123456"))
    assertEquals("1234567", cleanAmount("12345678", "1234567"))  // an 8th rupee digit is refused
    assertEquals("12", cleanAmount("12a", "12"))
  }

  @Test fun displayUsesIndianGrouping() {
    assertEquals("₹1,07,713.59", money(10_771_359))
    assertEquals("₹500", money(50_000))
    assertEquals("-₹20", money(-2_000))
  }
}
