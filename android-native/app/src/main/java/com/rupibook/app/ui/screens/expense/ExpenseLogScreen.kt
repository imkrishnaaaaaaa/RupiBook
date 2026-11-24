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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ReceiptLong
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
import com.rupibook.app.ui.components.PremiumCard
import com.rupibook.app.ui.components.PremiumCategoryIcon
import com.rupibook.app.ui.components.PremiumChip
import com.rupibook.app.ui.components.PremiumEmptyState
import com.rupibook.app.ui.components.PremiumScreen
import com.rupibook.app.ui.components.PremiumSectionHeader
import com.rupibook.app.ui.theme.RupiBookTheme
import com.rupibook.app.utils.formatPaiseToRupees

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ExpenseLogScreen(
  onAddClick: () -> Unit,
  onEditClick: (amount: Long, category: String, account: String?, notes: String, type: String, spentAt: Long) -> Unit,
  onCancel: () -> Unit
) {
  val expenses = remember {
    listOf(
      ExpenseItem(1, 12500, "Food & Dining", "Cash", "Lunch", "expense", System.currentTimeMillis() - 86400000),
      ExpenseItem(2, 45000, "Transport", "HDFC Bank", "Uber to office", "expense", System.currentTimeMillis() - 172800000),
      ExpenseItem(3, 250000, "Shopping", "Credit Card", "New headphones", "expense", System.currentTimeMillis() - 259200000),
      ExpenseItem(4, 500000, "Salary", "ICICI Bank", "Monthly salary", "income", System.currentTimeMillis() - 345600000)
    )
  }

  var selectedFilter by remember { mutableStateOf("All") }
  val filters = listOf("All", "Food & Dining", "Transport", "Shopping", "Income")

  PremiumScreen {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
      // Top bar
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .height(56.dp),
        contentAlignment = Alignment.Center
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          IconButton(onClick = onCancel) {
            Icon(
              imageVector = Icons.Default.ArrowBack,
              contentDescription = "Back",
              tint = MaterialTheme.colorScheme.onSurface
            )
          }
          Text(
            text = "Expenses",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          IconButton(onClick = onAddClick) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Add expense",
              tint = MaterialTheme.colorScheme.primary
            )
          }
        }
      }

      // Filter chips
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          filters.forEach { filter ->
            PremiumChip(
              label = filter,
              selected = selectedFilter == filter,
              onClick = { selectedFilter = filter }
            )
          }
        }
      }

      // Expense list
      val filteredExpenses = expenses.filter { it.category == selectedFilter || selectedFilter == "All" }
      
      if (filteredExpenses.isEmpty()) {
        PremiumEmptyState(
          icon = Icons.Default.ReceiptLong,
          title = "No expenses yet",
          subtitle = "Tap the + button to add your first expense",
          actionLabel = "Add Expense",
          onAction = onAddClick
        )
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
          contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(filteredExpenses) { expense ->
            ExpenseItemCard(
              expense = expense,
              onClick = { onEditClick(expense.amount, expense.category, expense.account, expense.notes, expense.type, expense.spentAt) }
            )
          }
        }
      }
    }
  }
}

data class ExpenseItem(
  val id: Int,
  val amount: Long,
  val category: String,
  val account: String,
  val notes: String,
  val type: String,
  val spentAt: Long
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ExpenseItemCard(
  expense: ExpenseItem,
  onClick: () -> Unit
) {
  val isIncome = expense.type == "income"

  PremiumCard(
    onClick = onClick,
    elevation = 0
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Left side - category & notes
        Column {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            PremiumCategoryIcon(category = expense.category, size = 40)
            Text(
              text = expense.category,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
          Text(
            text = expense.notes,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
          )
        }

        // Right side - amount & date
        Column(
          horizontalAlignment = Alignment.End
        ) {
          PremiumAmountDisplay(
            amount = expense.amount,
            isIncome = isIncome,
            fontSize = 18,
            showSign = true
          )
          Text(
            text = java.text.SimpleDateFormat("dd MMM, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(expense.spentAt)),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}