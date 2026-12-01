package com.rupibook.app.finance

import com.rupibook.app.finance.InvestmentMath.Payout
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * What a holding is worth and when it pays, worked out from its terms each time. Nothing projected is stored.
 * Terms come from a JSON field that the web or an old app version may fill differently, so every key is optional.
 */
object Holdings {
  /** server is the value of holdings.type in migration 003. */
  enum class Kind(val server: String, val label: String) {
    FD("fd", "Fixed deposit"), RD("rd", "Recurring deposit"), BOND("bond", "Bond"), MF("mutual_fund", "Mutual fund SIP");
    companion object { fun of(server: String?) = entries.firstOrNull { it.server == server } }
  }

  /** invested and value in paise. value is the amount at maturity, or the current value for a fund. */
  data class View(
    val invested: Long, val value: Long, val schedule: List<Payout>, val next: Payout?, val nextSip: LocalDate? = null,
  )

  private fun JsonObject.long(k: String) = (this[k] as? JsonPrimitive)?.longOrNull ?: 0L
  private fun JsonObject.int(k: String, default: Int = 0) = (this[k] as? JsonPrimitive)?.intOrNull ?: default
  private fun JsonObject.date(k: String) = (this[k] as? JsonPrimitive)?.content?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

  fun view(kind: Kind, t: JsonObject, today: LocalDate): View {
    val schedule: List<Payout>
    val invested: Long
    var value: Long
    var nextSip: LocalDate? = null
    when (kind) {
      Kind.FD -> {
        invested = t.long("principal")
        val start = t.date("start_date"); val end = t.date("maturity_date")
        val perYear = t.int("payout_per_year")
        schedule = when {
          start == null || end == null || invested <= 0 -> emptyList()
          perYear in listOf(1, 2, 4, 12) -> InvestmentMath.fdPayouts(invested, t.int("rate_bps"), perYear, start, end)
          else -> {
            val atEnd = InvestmentMath.fdMaturity(invested, t.int("rate_bps"), t.int("compounding", 4), start, end)
            listOf(Payout(end, atEnd - invested, invested))
          }
        }
        value = invested + schedule.sumOf { it.interestPaise }
      }
      Kind.RD -> {
        val each = t.long("instalment"); val months = t.int("months"); val start = t.date("start_date")
        val paid = if (start == null) 0 else (ChronoUnit.MONTHS.between(start, today) + 1).coerceIn(0, months.toLong()).toInt()
        invested = each * paid
        schedule = if (start == null || months <= 0 || each <= 0) emptyList() else {
          val atEnd = InvestmentMath.rdMaturity(each, t.int("rate_bps"), months)
          listOf(Payout(start.plusMonths(months.toLong()), atEnd - each * months, each * months))
        }
        value = schedule.sumOf { it.interestPaise + it.principalPaise }
      }
      Kind.BOND -> {
        val face = t.long("face_value"); val units = t.int("units"); val perYear = t.int("coupon_per_year", 12)
        val first = t.date("first_coupon_date"); val end = t.date("maturity_date")
        invested = t.long("purchase_price").takeIf { it > 0 } ?: (face * units)
        schedule = if (first == null || end == null || face <= 0 || units <= 0 || perYear !in listOf(1, 2, 4, 12)) emptyList()
          else InvestmentMath.bondPayouts(face, units, t.int("coupon_bps"), perYear, first, end)
        value = schedule.sumOf { it.interestPaise + it.principalPaise }
      }
      Kind.MF -> {
        val each = t.long("sip_amount"); val start = t.date("sip_start_date")
        // Count from the start each time, so a 31st start day does not drift to the 28th after February.
        val debits = if (start == null || each <= 0) emptyList()
          else generateSequence(0L) { it + 1 }.map { start.plusMonths(it) }.takeWhile { !it.isAfter(today) }.toList()
        invested = t.long("invested_before") + each * debits.size
        if (start != null && each > 0) nextSip = start.plusMonths(debits.size.toLong())
        schedule = emptyList()
        // Until a fund price feed exists, the owner types the current value. Without one, show what went in.
        value = t.long("current_value").takeIf { it > 0 } ?: invested
      }
    }
    return View(invested, value, schedule, schedule.firstOrNull { !it.date.isBefore(today) }, nextSip)
  }
}
