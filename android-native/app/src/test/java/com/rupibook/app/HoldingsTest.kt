package com.rupibook.app

import com.rupibook.app.finance.Holdings
import com.rupibook.app.finance.Holdings.Kind
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class HoldingsTest {
  private fun terms(vararg p: Pair<String, Any>) = JsonObject(p.associate { (k, v) -> k to if (v is Number) JsonPrimitive(v) else JsonPrimitive(v.toString()) })
  private val today = LocalDate.of(2026, 3, 10)

  @Test fun fdCumulativeMatchesWorkedExample() {
    // 1,00,000 at 7.5% quarterly for one year is 1,07,713.59 (PRD 13.8).
    val v = Holdings.view(Kind.FD, terms("principal" to 10_000_000, "rate_bps" to 750, "compounding" to 4, "payout_per_year" to 0,
      "start_date" to "2026-01-01", "maturity_date" to "2027-01-01"), today)
    assertEquals(10_000_000, v.invested)
    assertEquals(10_771_359, v.value)
    assertEquals(LocalDate.of(2027, 1, 1), v.next!!.date)
  }

  @Test fun fdQuarterlyPayoutPaysEachQuarter() {
    val v = Holdings.view(Kind.FD, terms("principal" to 10_000_000, "rate_bps" to 750, "compounding" to 4, "payout_per_year" to 4,
      "start_date" to "2026-01-01", "maturity_date" to "2027-01-01"), today)
    assertEquals(listOf(187_500L, 187_500, 187_500, 187_500), v.schedule.map { it.interestPaise })
    assertEquals(LocalDate.of(2026, 4, 1), v.next!!.date)
    assertEquals(10_750_000, v.value)
  }

  @Test fun bondMonthlyCouponMatchesWorkedExample() {
    val v = Holdings.view(Kind.BOND, terms("face_value" to 1_000_000, "units" to 10, "coupon_bps" to 1050, "coupon_per_year" to 12,
      "first_coupon_date" to "2026-04-01", "maturity_date" to "2027-03-01", "purchase_price" to 9_900_000), today)
    assertEquals(87_500, v.schedule.first().interestPaise)
    assertEquals(9_900_000, v.invested)
  }

  @Test fun sipCountsDebitsUpToToday() {
    val v = Holdings.view(Kind.MF, terms("sip_amount" to 500_000, "sip_day" to 5, "sip_start_date" to "2026-01-05", "current_value" to 1_600_000), today)
    assertEquals(1_500_000, v.invested)
    assertEquals(1_600_000, v.value)
    assertEquals(LocalDate.of(2026, 4, 5), v.nextSip)
  }

  @Test fun missingTermsShowZeroInsteadOfCrashing() {
    val v = Holdings.view(Kind.FD, JsonObject(emptyMap()), today)
    assertEquals(0, v.invested)
    assertNull(v.next)
  }
}
