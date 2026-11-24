package com.rupibook.app.ui.screens.categories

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
fun CategoriesScreen(
  categories: List<CategoryListItem>,
  isLoading: Boolean = false,
  onAddClick: (String, String?) -> Unit,
  onEditClick: (CategoryListItem, String, String?) -> Unit,
  onDeleteClick: (UUID) -> Unit,
  onBack: () -> Unit
) {
  var showAddDialog by remember { mutableStateOf(false) }
  var editingCategory by remember { mutableStateOf<CategoryListItem?>(null) }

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
              text = "Categories",
              fontSize = 20.sp,
              fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { showAddDialog = true }) {
              Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add category",
                tint = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }

        // Category list
        if (isLoading) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
          ) {
            items(categories, key = { it.id }) { category ->
              CategoryItemCard(
                category = category,
                onEditClick = {
                  editingCategory = category
                },
                onDeleteClick = { onDeleteClick(category.id) }
              )
            }
          }
        }
      }
    }

    // Add dialog
    if (showAddDialog) {
      AddEditDialog(
        title = "Add Category",
        onConfirm = { name, icon ->
          onAddClick(name, icon)
          showAddDialog = false
        },
        onDismiss = { showAddDialog = false },
        showIconField = true,
        confirmText = "Add"
      )
    }

    // Edit dialog
    editingCategory?.let { category ->
      AddEditDialog(
        title = "Edit Category",
        onConfirm = { name, icon ->
          onEditClick(category, name, icon)
          editingCategory = null
        },
        onDismiss = { editingCategory = null },
        initialName = category.name,
        initialIcon = category.icon,
        showIconField = true,
        confirmText = "Update"
      )
    }
  }
}

data class CategoryListItem(
  val id: UUID,
  val name: String,
  val icon: String? = null,
  val color: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryItemCard(
  category: CategoryListItem,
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
            text = category.name,
            fontSize = 18.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
          )
          if (category.icon != null) {
            Text(
              text = category.icon,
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