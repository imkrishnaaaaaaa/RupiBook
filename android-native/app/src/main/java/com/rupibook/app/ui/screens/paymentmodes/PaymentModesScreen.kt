package com.rupibook.app.ui.screens.paymentmodes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rupibook.app.ui.components.AddEditDialog
import com.rupibook.app.ui.theme.RupiBookTheme
import java.util.UUID
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentModesScreen(
  paymentModes: List<PaymentModeListItem>,
  isLoading: Boolean = false,
  onAddClick: (String) -> Unit,
  onEditClick: (PaymentModeListItem, String) -> Unit,
  onDeleteClick: (UUID) -> Unit,
  onBack: () -> Unit
) {
  var showAddDialog by remember { mutableStateOf(false) }
  var editingMode by remember { mutableStateOf<PaymentModeListItem?>(null) }

  RupiBookTheme {
    Surface(modifier = Modifier.fillMaxSize()) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Top bar
        Box(
          modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
          contentAlignment = Alignment.Center
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
              Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface
              )
            }
            Text(
              text = "Payment Modes",
              fontSize = 20.sp,
              fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { showAddDialog = true }) {
              Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add payment mode",
                tint = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }

        // Payment mode list
        if (isLoading) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
          ) {
            items(paymentModes, key = { it.id }) { mode ->
              PaymentModeItemCard(
                paymentMode = mode,
                onEditClick = {
                  editingMode = mode
                },
                onDeleteClick = { onDeleteClick(mode.id) }
              )
            }
          }
        }
      }
    }

    // Add dialog
    if (showAddDialog) {
      AddEditDialog(
        title = "Add Payment Mode",
        onConfirm = { name, _ ->
          onAddClick(name)
          showAddDialog = false
        },
        onDismiss = { showAddDialog = false },
        showIconField = false,
        confirmText = "Add"
      )
    }

    // Edit dialog
    editingMode?.let { mode ->
      AddEditDialog(
        title = "Edit Payment Mode",
        onConfirm = { name, _ ->
          onEditClick(mode, name)
          editingMode = null
        },
        onDismiss = { editingMode = null },
        initialName = mode.name,
        showIconField = false,
        confirmText = "Update"
      )
    }
  }
}

data class PaymentModeListItem(
  val id: UUID,
  val name: String,
  val icon: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentModeItemCard(
  paymentMode: PaymentModeListItem,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 4.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = paymentMode.name,
            fontSize = 18.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
          )
          if (paymentMode.icon != null) {
            Text(
              text = paymentMode.icon,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = onEditClick) {
            Icon(
              imageVector = Icons.Default.Edit,
              contentDescription = "Edit",
              tint = MaterialTheme.colorScheme.primary
            )
          }
          IconButton(onClick = onDeleteClick) {
            Icon(
              imageVector = Icons.Default.Delete,
              contentDescription = "Delete",
              tint = MaterialTheme.colorScheme.error
            )
          }
        }
      }
    }
  }
}