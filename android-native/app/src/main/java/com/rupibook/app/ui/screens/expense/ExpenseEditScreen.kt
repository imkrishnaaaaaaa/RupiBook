package com.rupibook.app.ui.screens.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rupibook.app.ui.components.PremiumAmountDisplay
import com.rupibook.app.ui.components.PremiumButton
import com.rupibook.app.ui.components.PremiumCard
import com.rupibook.app.ui.components.PremiumCategoryIcon
import com.rupibook.app.ui.components.PremiumNumpad
import com.rupibook.app.ui.components.PremiumOutlinedButton
import com.rupibook.app.ui.components.PremiumScreen
import com.rupibook.app.ui.theme.RupiBookTheme
import com.rupibook.app.utils.formatPaiseToRupees

@Composable
fun ExpenseEditScreen(
  onSave: (amountPaise: Long, categoryId: String, accountId: String?, notes: String, type: String, spentAt: Long) -> Unit,
  onCancel: () -> Unit,
  initialAmount: Long = 0,
  initialCategory: String = "Food & Dining",
  initialAccount: String? = null,
  initialNotes: String = "",
  initialType: String = "expense",
  initialSpentAt: Long = System.currentTimeMillis()
) {
  var amountPaise by remember { mutableStateOf(initialAmount) }
  var amountText by remember { mutableStateOf(if (initialAmount > 0) formatPaiseToRupees(initialAmount) else "") }
  var category by remember { mutableStateOf(initialCategory) }
  var account by remember { mutableStateOf(initialAccount) }
  var notes by remember { mutableStateOf(initialNotes) }
  var type by remember { mutableStateOf(initialType) }
  var spentAtMillis by remember { mutableStateOf(initialSpentAt) }
  var showDatePicker by remember { mutableStateOf(false) }
  var showCategoryPicker by remember { mutableStateOf(false) }
  var showAccountPicker by remember { mutableStateOf(false) }

  val categories = listOf("Food & Dining", "Transport", "Shopping", "Bills & Utilities", "Entertainment", "Healthcare", "Education", "Travel", "Other")
  val accounts = listOf("Cash", "HDFC Bank", "ICICI Bank", "Credit Card", "UPI")

  PremiumScreen {
    Column(modifier = Modifier.fillMaxSize()) {
      // Top bar
      Box(
        modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
        contentAlignment = Alignment.Center
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onCancel) {
            Icon(
              imageVector = Icons.Default.ArrowBack,
              contentDescription = "Back",
              tint = MaterialTheme.colorScheme.onSurface
            )
          }
          Text(
            text = if (type == "income") "Add Income" else "Add Expense",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
      }

      // Amount display with premium styling
      PremiumCard(
        elevation = 2
      ) {
        Column(modifier = Modifier.padding(24.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = if (type == "income") "Income" else "Expense",
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = { type = if (type == "income") "expense" else "income" }) {
              Text(
                text = if (type == "income") "Switch to Expense" else "Switch to Income",
                fontSize = 14.sp
              )
            }
          }
          PremiumAmountDisplay(
            amount = amountPaise,
            isIncome = type == "income",
            fontSize = 56,
            showSign = true
          )
        }
      }

      // Details section
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Category row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = "Category", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
          TextButton(onClick = { showCategoryPicker = true }) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PremiumCategoryIcon(category = category, size = 20)
              Text(text = category, fontSize = 16.sp, fontWeight = FontWeight.Medium)
              Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Select category"
              )
            }
          }
        }

        // Account row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = "Account", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
          TextButton(onClick = { showAccountPicker = true }) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(
                text = account ?: "Select account",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = if (account != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
              )
              Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Select account"
              )
            }
          }
        }

        // Date row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = "Date & Time", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
          TextButton(onClick = { showDatePicker = true }) {
            val dateText = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(spentAtMillis))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(text = dateText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
              Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = "Select date"
              )
            }
          }
        }

        // Notes field
        androidx.compose.material3.TextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Notes (optional)") },
          modifier = Modifier.fillMaxWidth(),
          maxLines = 3,
          singleLine = false
        )
      }

      // Premium Numpad
      PremiumNumpad(
        onNumberClick = { key ->
          val newText = (amountText + key).replace(",", "")
          val value = newText.toDoubleOrNull()
          if (value != null && value <= 999999.99) {
            amountText = newText
            amountPaise = (value * 100).toLong()
          }
        },
        onClear = {
          amountPaise = 0
          amountText = ""
        },
        onBackspace = {
          if (amountText.isNotEmpty()) {
            amountText = amountText.dropLast(1)
            val newValue = amountText.replace(",", "").toDoubleOrNull() ?: 0.0
            amountPaise = (newValue * 100).toLong()
          }
        }
      )

      // Bottom save button
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          PremiumOutlinedButton(
            onClick = onCancel,
            modifier = Modifier.weight(1f)
          ) {
            Text("Cancel")
          }
          PremiumButton(
            onClick = { onSave(amountPaise, category, account, notes, type, spentAtMillis) },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (type == "income")
                MaterialTheme.colorScheme.primary
              else
                MaterialTheme.colorScheme.error
            )
          ) {
            Text(
              text = if (type == "income") "Save Income" else "Save Expense",
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimary
            )
          }
        }
      }
    }
  }
}