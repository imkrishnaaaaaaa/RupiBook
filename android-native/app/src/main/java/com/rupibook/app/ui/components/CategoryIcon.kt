package com.rupibook.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rupibook.app.ui.theme.rupi

// Same picks as the web app (app/src/lib/catIcons.ts) for the 8 default categories.
private val EXACT = mapOf(
  "food" to Icons.Rounded.Restaurant, "transport" to Icons.Rounded.DirectionsCar, "shopping" to Icons.Rounded.ShoppingBag,
  "bills" to Icons.AutoMirrored.Rounded.ReceiptLong, "health" to Icons.Rounded.MonitorHeart, "entertainment" to Icons.Rounded.Movie,
  "groceries" to Icons.Rounded.ShoppingCart, "others" to Icons.Rounded.AccountBalanceWallet,
)

// Categories the user adds later are matched by a word in their name. First match wins.
private val WORDS = listOf(
  listOf("rent", "house", "home") to Icons.Rounded.Home,
  listOf("fuel", "petrol", "diesel") to Icons.Rounded.LocalGasStation,
  listOf("travel", "flight", "trip", "holiday") to Icons.Rounded.Flight,
  listOf("cab", "uber", "ola", "auto", "metro", "bus", "train") to Icons.Rounded.DirectionsCar,
  listOf("coffee", "tea", "chai", "cafe", "snack") to Icons.Rounded.LocalCafe,
  listOf("food", "dining", "restaurant", "lunch", "dinner", "swiggy", "zomato") to Icons.Rounded.Restaurant,
  listOf("grocer", "vegetable", "kirana") to Icons.Rounded.ShoppingCart,
  listOf("movie", "film", "netflix", "entertain", "game") to Icons.Rounded.Movie,
  listOf("subscription", "ott", "prime", "spotify") to Icons.Rounded.Subscriptions,
  listOf("electric", "power", "water", "gas", "utility", "utilities") to Icons.Rounded.Bolt,
  listOf("mobile", "recharge", "phone", "internet", "wifi", "broadband") to Icons.Rounded.PhoneAndroid,
  listOf("medical", "medicine", "doctor", "pharma", "hospital", "health") to Icons.Rounded.MonitorHeart,
  listOf("gym", "fitness", "sport", "yoga") to Icons.Rounded.FitnessCenter,
  listOf("salon", "spa", "beauty", "grooming", "personal") to Icons.Rounded.Spa,
  listOf("cloth", "fashion", "apparel", "shoe") to Icons.Rounded.Checkroom,
  listOf("education", "school", "college", "course", "book", "fees") to Icons.Rounded.School,
  listOf("gift", "donation", "charity") to Icons.Rounded.CardGiftcard,
  listOf("kid", "child", "baby") to Icons.Rounded.ChildCare,
  listOf("pet", "dog", "cat") to Icons.Rounded.Pets,
  listOf("insurance", "policy") to Icons.Rounded.Shield,
  listOf("sip", "invest", "mutual", "stock", "fd", "rd", "bond") to Icons.AutoMirrored.Rounded.TrendingUp,
  listOf("emi", "loan", "bank", "card bill") to Icons.Rounded.AccountBalance,
  listOf("bill", "tax") to Icons.AutoMirrored.Rounded.ReceiptLong,
  listOf("shop", "amazon", "flipkart", "myntra") to Icons.Rounded.ShoppingBag,
)

fun categoryIcon(name: String?): ImageVector {
  val n = name?.trim()?.lowercase() ?: return Icons.Rounded.Payments
  EXACT[n]?.let { return it }
  // Short keys like "fd" or "rd" must match a whole word, or "card" and "Birthday" would match them.
  val parts = n.split(Regex("[^a-z0-9]+")).toSet()
  return WORDS.firstOrNull { (words, _) -> words.any { if (it.length <= 3) it in parts else n.contains(it) } }?.second ?: Icons.Rounded.Payments
}

/** Round badge with the category icon, used in expense lists. */
@Composable
fun CategoryBadge(name: String?, size: Dp = 40.dp, modifier: Modifier = Modifier) {
  val c = rupi
  Box(modifier.size(size).clip(CircleShape).background(c.brandTint), contentAlignment = Alignment.Center) {
    Icon(categoryIcon(name), contentDescription = name, tint = c.brand, modifier = Modifier.size(size * 0.5f))
  }
}
