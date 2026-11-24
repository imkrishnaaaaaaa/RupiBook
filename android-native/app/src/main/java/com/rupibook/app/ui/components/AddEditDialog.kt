package com.rupibook.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

@Composable
fun AddEditDialog(
  title: String,
  onConfirm: (String, String?) -> Unit,
  onDismiss: () -> Unit,
  initialName: String = "",
  initialIcon: String? = null,
  showIconField: Boolean = false,
  nameHint: String = "Name",
  iconHint: String = "Icon (emoji or leave blank)",
  confirmText: String = "Save",
  isLoading: Boolean = false
) {
  var name by remember { mutableStateOf(initialName) }
  var icon by remember { mutableStateOf(initialIcon) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(nameHint) },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )
        if (showIconField) {
          TextField(
            value = icon.orEmpty(),
            onValueChange = { icon = it.ifBlank { null } },
            label = { Text(iconHint) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.isNotBlank()) {
            onConfirm(name.trim(), icon?.trim()?.ifBlank { null })
          }
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = name.isNotBlank() && !isLoading,
        colors = ButtonDefaults.buttonColors(
          containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
        )
      ) {
        if (isLoading) {
          androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
          )
        } else {
          Text(text = confirmText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(text = "Cancel", fontSize = 16.sp)
      }
    }
  )
}

@Composable
fun BudgetAddEditDialog(
  title: String,
  categories: List<CategoryListItem>,
  onConfirm: (UUID?, Long, Int) -> Unit,
  onDismiss: () -> Unit,
  initialCategoryId: UUID? = null,
  initialMonthlyLimit: Long = 0,
  initialAlertThreshold: Int = 80,
  confirmText: String = "Save",
  isLoading: Boolean = false
) {
  var selectedCategoryId by remember { mutableStateOf<UUID?>(initialCategoryId) }
  var monthlyLimitText by remember { mutableStateOf(if (initialMonthlyLimit > 0) formatPaiseToRupees(initialMonthlyLimit) else "") }
  var alertThreshold by remember { mutableStateOf(initialAlertThreshold) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Category picker
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = "Category", fontSize = 16.sp, fontWeight = FontWeight.Medium)
          androidx.compose.material3.OutlinedButton(
            onClick = { /* TODO: show category picker */ },
            modifier = Modifier.weight(1f).padding(start = 12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            )
          ) {
            Text(
              selectedCategoryId?.let { id ->
                categories.find { it.id == id }?.name ?: "Select Category"
              } ?: "Select Category (Overall)"
            )
          }
        }

        // Monthly limit
        androidx.compose.material3.TextField(
          value = monthlyLimitText,
          onValueChange = { monthlyLimitText = it },
          label = { Text("Monthly Limit (₹)") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )

        // Alert threshold
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = "Alert at ${alertThreshold}%", fontSize = 16.sp)
          androidx.compose.material3.Slider(
            modifier = Modifier.weight(1f),
            value = alertThreshold.toFloat(),
            onValueChange = { alertThreshold = it.toInt() },
            valueRange = 10f..100f,
            steps = 9
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val monthlyLimit = monthlyLimitText.replace(",", "").toDoubleOrNull()?.let { (it * 100).toLong() } ?: 0L
          if (monthlyLimit > 0) {
            onConfirm(selectedCategoryId, monthlyLimit, alertThreshold)
          }
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = monthlyLimitText.isNotBlank() && !isLoading,
        colors = ButtonDefaults.buttonColors(
          containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
        )
      ) {
        if (isLoading) {
          androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
          )
        } else {
          Text(text = confirmText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(text = "Cancel", fontSize = 16.sp)
      }
    }
  )
}

data class CategoryListItem(
  val id: UUID,
  val name: String,
  val icon: String? = null,
  val color: String? = null
)

data class BudgetListItem(
  val id: UUID,
  val categoryName: String,
  val categoryIcon: String?,
  val categoryId: UUID?,
  val monthlyLimit: Long,
  val spentAmount: Long,
  val alertThresholdPct: Int
)

fun formatPaiseToRupees(paise: Long): String {
  val rupees = paise / 100
  val paiseRemainder = paise % 100
  return String.format(java.util.Locale.getDefault(), "%d.%02d", rupees, paiseRemainder)
}