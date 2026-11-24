package com.rupibook.app.ui.screens.capturereview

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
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
import com.rupibook.app.data.local.entity.CaptureEventEntity
import com.rupibook.app.ui.components.CategoryListItem
import com.rupibook.app.domain.model.AccountType
import com.rupibook.app.ui.theme.RupiBookTheme
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import java.util.UUID
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureReviewScreen(
  captures: List<CaptureEventEntity>,
  categories: List<CategoryListItem> = emptyList(),
  sources: List<SourceListItem> = emptyList(),
  paymentModes: List<PaymentModeListItem> = emptyList(),
  accounts: List<AccountListItem> = emptyList(),
  onConvert: (CaptureEventEntity, Long, UUID, String, String, String, UUID?, UUID?, UUID?) -> Unit,
  onDismiss: (CaptureEventEntity) -> Unit,
  onMarkDuplicate: (CaptureEventEntity) -> Unit,
  onBack: () -> Unit
) {
  RupiBookTheme {
    Surface(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "Review Captures", fontSize = 24.sp, fontWeight = FontWeight.Bold)
          TextButton(onClick = onBack) {
            Text(text = "← Back", fontSize = 16.sp)
          }
        }

        if (captures.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(text = "No pending captures", fontSize = 18.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            items(captures) { capture ->
              CaptureCard(
                capture = capture,
                categories = categories,
                sources = sources,
                paymentModes = paymentModes,
                accounts = accounts,
                onConvert = onConvert,
                onDismiss = onDismiss,
                onMarkDuplicate = onMarkDuplicate
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureCard(
  capture: CaptureEventEntity,
  categories: List<CategoryListItem>,
  sources: List<SourceListItem>,
  paymentModes: List<PaymentModeListItem>,
  accounts: List<AccountListItem>,
  onConvert: (CaptureEventEntity, Long, UUID, String, String, String, UUID?, UUID?, UUID?) -> Unit,
  onDismiss: (CaptureEventEntity) -> Unit,
  onMarkDuplicate: (CaptureEventEntity) -> Unit
) {
  var showEdit by remember { mutableStateOf(false) }
  var amountText by remember { mutableStateOf("") }
  var merchantText by remember { mutableStateOf("") }
  var notesText by remember { mutableStateOf("") }
  var typeText by remember { mutableStateOf("expense") }
  var selectedCategoryId by remember { mutableStateOf<UUID?>(null) }
  var selectedSourceId by remember { mutableStateOf<UUID?>(null) }
  var selectedPaymentModeId by remember { mutableStateOf<UUID?>(null) }
  var selectedAccountId by remember { mutableStateOf<UUID?>(null) }
  var showCategoryPicker by remember { mutableStateOf(false) }
  var showSourcePicker by remember { mutableStateOf(false) }
  var showPaymentModePicker by remember { mutableStateOf(false) }
  var showAccountPicker by remember { mutableStateOf(false) }

  // Parse the JSON parsed field
  val parsedData = remember(capture.parsed) {
    try {
      Json { ignoreUnknownKeys = true }.decodeFromString<ParsedData>(capture.parsed)
    } catch (e: Exception) {
      ParsedData(amount = null, merchant = null, date = null, categoryHint = null, currency = "INR")
    }
  }

  // Initialize edit fields from parsed data
  androidx.compose.runtime.LaunchedEffect(capture.id) {
    if (showEdit && amountText.isEmpty()) {
      amountText = parsedData.amount?.let { formatPaiseToRupees(it) } ?: ""
      merchantText = parsedData.merchant ?: ""
      notesText = capture.rawText.take(200)
    }
  }

  // Check for duplicate
  val isDuplicate by remember {
    mutableStateOf(capture.status == "duplicate")
  }

  Card(
    modifier = Modifier.fillMaxWidth(),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    colors = if (isDuplicate) CardDefaults.cardColors(
      containerColor = androidx.compose.material3.MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
    ) else CardDefaults.cardColors()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Header with source, confidence, and duplicate badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(text = capture.source.uppercase(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = "${(capture.confidence * 100).toInt()}%", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
        if (isDuplicate) {
          Text(
            text = "⚠️ Duplicate",
            fontSize = 12.sp,
            color = androidx.compose.material3.MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
          )
        }
      }

      Spacer(modifier = Modifier.padding(8.dp))

      // Raw text preview
      Text(text = capture.rawText.take(200), fontSize = 14.sp, maxLines = 3, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

      if (showEdit) {
        Spacer(modifier = Modifier.padding(16.dp))

        // Edit form
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          // Amount
          OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Amount (₹)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
          )

          // Merchant
          OutlinedTextField(
            value = merchantText,
            onValueChange = { merchantText = it },
            label = { Text("Merchant") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
          )

          // Notes
          OutlinedTextField(
            value = notesText,
            onValueChange = { notesText = it },
            label = { Text("Notes (optional)") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
            singleLine = false
          )

          // Category picker
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
              Text(text = "Category", fontSize = 14.sp, fontWeight = FontWeight.Medium)
              // Compute category display name
              val categoryName = (selectedCategoryId?.let { id ->
                categories.find { it.id == id }?.name
              } ?: parsedData.categoryHint?.let { UUID.fromString(it) }?.let { id ->
                categories.find { it.id == id }?.name
              }) ?: "Select Category ▼"
              OutlinedButton(
                onClick = { showCategoryPicker = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
              ) {
                Text(categoryName)
              }
            }

          // Source picker
          if (sources.isNotEmpty()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(text = "Source", fontSize = 14.sp, fontWeight = FontWeight.Medium)
              OutlinedButton(
                onClick = { showSourcePicker = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
              ) {
                Text(
                  selectedSourceId?.let { id ->
                    sources.find { it.id == id }?.name
                  } ?: "Select Source ▼"
                )
              }
            }
          }

          // Payment Mode picker
          if (paymentModes.isNotEmpty()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(text = "Payment Mode", fontSize = 14.sp, fontWeight = FontWeight.Medium)
              OutlinedButton(
                onClick = { showPaymentModePicker = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
              ) {
                Text(
                  selectedPaymentModeId?.let { id ->
                    paymentModes.find { it.id == id }?.name
                  } ?: "Select Payment Mode ▼"
                )
              }
            }
          }

          // Account picker
          if (accounts.isNotEmpty()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(text = "Account", fontSize = 14.sp, fontWeight = FontWeight.Medium)
              OutlinedButton(
                onClick = { showAccountPicker = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
              ) {
                Text(
                  selectedAccountId?.let { id ->
                    accounts.find { it.id == id }?.name
                  } ?: "Select Account ▼"
                )
              }
            }
          }

          // Type selector
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(text = "Type", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedButton(
                onClick = { typeText = "expense" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = if (typeText == "expense") androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer else androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
              ) {
                Text("Expense")
              }
              OutlinedButton(
                onClick = { typeText = "income" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = if (typeText == "income") androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer else androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
              ) {
                Text("Income")
              }
            }
          }

          // Actions
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            TextButton(onClick = { showEdit = false }) {
              Text(text = "Cancel", fontSize = 16.sp)
            }
            Button(
              onClick = {
                val amountPaise = amountText.replace(",", "").toDoubleOrNull()?.let { (it * 100).toLong() } ?: 0L
                onConvert(capture, amountPaise, selectedCategoryId ?: parsedData.categoryHint?.let { UUID.fromString(it) } ?: UUID.randomUUID(), merchantText.ifBlank { "Unknown" }, notesText, typeText, selectedSourceId, selectedPaymentModeId, selectedAccountId)
                showEdit = false
              },
              modifier = Modifier.weight(1f).height(48.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
              )
            ) {
              Text(text = "Confirm", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
          }
        }

        // Category picker dialog
        if (showCategoryPicker) {
          PickerDialog(
            title = "Select Category",
            isOpen = showCategoryPicker,
            onDismiss = { showCategoryPicker = false },
            items = categories.map { it.name },
            selectedIndex = selectedCategoryId?.let { categories.indexOfFirst { item -> item.id == it } } ?: -1,
            onItemClick = { index ->
              selectedCategoryId = categories[index].id
              showCategoryPicker = false
            }
          )
        }

        // Source picker dialog
        if (showSourcePicker) {
          PickerDialog(
            title = "Select Source",
            isOpen = showSourcePicker,
            onDismiss = { showSourcePicker = false },
            items = sources.map { it.name },
            selectedIndex = selectedSourceId?.let { sources.indexOfFirst { item -> item.id == it } } ?: -1,
            onItemClick = { index ->
              selectedSourceId = sources[index].id
              showSourcePicker = false
            }
          )
        }

        // Payment Mode picker dialog
        if (showPaymentModePicker) {
          PickerDialog(
            title = "Select Payment Mode",
            isOpen = showPaymentModePicker,
            onDismiss = { showPaymentModePicker = false },
            items = paymentModes.map { it.name },
            selectedIndex = selectedPaymentModeId?.let { paymentModes.indexOfFirst { item -> item.id == it } } ?: -1,
            onItemClick = { index ->
              selectedPaymentModeId = paymentModes[index].id
              showPaymentModePicker = false
            }
          )
        }

        // Account picker dialog
        if (showAccountPicker) {
          PickerDialog(
            title = "Select Account",
            isOpen = showAccountPicker,
            onDismiss = { showAccountPicker = false },
            items = accounts.map { "${it.name} (${it.type.name.replace("_", " ").lowercase().replaceFirstChar { it.titlecase() }})" },
            selectedIndex = selectedAccountId?.let { accounts.indexOfFirst { item -> item.id == it } } ?: -1,
            onItemClick = { index ->
              selectedAccountId = accounts[index].id
              showAccountPicker = false
            }
          )
        }

      } else {
        Spacer(modifier = Modifier.padding(16.dp))

        // Quick actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          TextButton(onClick = { onDismiss(capture) }) {
            Text(text = "Dismiss", fontSize = 16.sp)
          }
          TextButton(onClick = { showEdit = true }) {
            Text(text = "Edit & Convert", fontSize = 16.sp)
          }
          Spacer(modifier = Modifier.weight(1f))
          if (isDuplicate) {
            Text(
              text = "⚠️ Duplicate",
              fontSize = 14.sp,
              color = androidx.compose.material3.MaterialTheme.colorScheme.error,
              fontWeight = FontWeight.Bold
            )
          } else {
            TextButton(onClick = { onMarkDuplicate(capture) }) {
              Text(text = "Mark Duplicate", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerDialog(
  title: String,
  isOpen: Boolean,
  onDismiss: () -> Unit,
  items: List<String>,
  selectedIndex: Int,
  onItemClick: (Int) -> Unit
) {
  if (!isOpen) return
  
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.fillMaxWidth().padding(8.dp).height(300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyColumn(
          modifier = Modifier.fillMaxWidth(),
          contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp)
        ) {
          items(items.size) { index ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .fillMaxWidth()
                .clickable { onItemClick(index) },
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = items[index], fontSize = 16.sp)
              if (index == selectedIndex) {
                Text(
                  text = "✓",
                  fontSize = 20.sp,
                  color = MaterialTheme.colorScheme.primary
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(text = "Cancel", fontSize = 16.sp)
      }
    }
  )
}

// Parsed data class matching the JSON structure
@kotlinx.serialization.Serializable
data class ParsedData(
  val amount: Long?,
  val merchant: String?,
  val date: String?,
  val categoryHint: String?,
  val currency: String = "INR"
)

// Data classes for pickers
data class SourceListItem(
  val id: UUID,
  val name: String,
  val icon: String? = null
)

data class PaymentModeListItem(
  val id: UUID,
  val name: String,
  val icon: String? = null
)

data class AccountListItem(
  val id: UUID,
  val name: String,
  val type: AccountType,
  val currency: String,
  val openingBalance: Long,
  val currentBalance: Long?
)

// Helper to format paise to rupees string
fun formatPaiseToRupees(paise: Long): String {
  val rupees = paise / 100
  val paiseRemainder = paise % 100
  return String.format(java.util.Locale.getDefault(), "%d.%02d", rupees, paiseRemainder)
}