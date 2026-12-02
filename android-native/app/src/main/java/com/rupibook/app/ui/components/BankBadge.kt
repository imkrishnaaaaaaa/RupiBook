package com.rupibook.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rupibook.app.ui.theme.RupiType
import com.rupibook.app.ui.theme.rupi

// Brand colour and short letters per bank or wallet. No logo files: logos are the banks' trademarks
// and this repo is public. First keyword found in the account or bank name wins.
private val BRANDS: List<Triple<List<String>, Long, String>> = listOf(
  Triple(listOf("hdfc"), 0xFF004C8F, "HD"),
  Triple(listOf("icici"), 0xFFAE282E, "IC"),
  Triple(listOf("sbi", "state bank"), 0xFF22409A, "SBI"),
  Triple(listOf("axis"), 0xFF97144D, "AX"),
  Triple(listOf("kotak"), 0xFFED1C24, "KO"),
  Triple(listOf("idfc"), 0xFF9C1D26, "ID"),
  Triple(listOf("yes bank"), 0xFF0060AE, "YES"),
  Triple(listOf("indusind"), 0xFF8B1A1A, "IN"),
  Triple(listOf("pnb", "punjab national"), 0xFFA20A3A, "PNB"),
  Triple(listOf("bank of baroda", "bob"), 0xFFF15A22, "BOB"),
  Triple(listOf("canara"), 0xFF0072BC, "CA"),
  Triple(listOf("union bank"), 0xFFE31E24, "UB"),
  Triple(listOf("federal"), 0xFF004B8D, "FE"),
  Triple(listOf("rbl"), 0xFF21409A, "RBL"),
  Triple(listOf("au small", "au bank"), 0xFF6D2077, "AU"),
  Triple(listOf("paytm"), 0xFF00BAF2, "PT"),
  Triple(listOf("phonepe"), 0xFF5F259F, "PE"),
  Triple(listOf("amazon"), 0xFFFF9900, "AP"),
  Triple(listOf("gpay", "google pay"), 0xFF4285F4, "G"),
  Triple(listOf("mobikwik"), 0xFF232C65, "MK"),
  Triple(listOf("onecard"), 0xFF111111, "1C"),
)

/** The bank's brand colour for an account, or null when the name matches no known bank. */
fun bankColor(name: String, bankName: String?): Color? {
  val hay = "${bankName ?: ""} $name".lowercase()
  return BRANDS.firstOrNull { (keys, _, _) -> keys.any { hay.contains(it) } }?.let { Color(it.second) }
}

/** Round badge for an account: the bank's colour and letters, or the account's first letters in the app colour. */
@Composable
fun BankBadge(name: String, bankName: String?, size: Dp = 40.dp, modifier: Modifier = Modifier) {
  val c = rupi
  val hay = "${bankName ?: ""} $name".lowercase()
  val brand = BRANDS.firstOrNull { (keys, _, _) -> keys.any { hay.contains(it) } }
  val bg = brand?.let { Color(it.second) } ?: c.brandTint
  // Picks white or near-black letters, whichever has more contrast on the brand colour (WCAG formula).
  val l = bg.luminance()
  val fg = when { brand == null -> c.brand; (l + 0.05f) / 0.05f > 1.05f / (l + 0.05f) -> Color(0xFF111111); else -> Color.White }
  val letters = brand?.third ?: name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) }.uppercase().ifEmpty { "?" }
  Box(modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
    Text(letters, style = if (letters.length > 2) RupiType.micro else RupiType.caption, color = fg)
  }
}
