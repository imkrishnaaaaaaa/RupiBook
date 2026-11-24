package com.rupibook.app.ui.screens.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.size
import com.rupibook.app.ui.components.BudgetAddEditDialog
import com.rupibook.app.ui.components.BudgetListItem
import com.rupibook.app.ui.components.CategoryListItem
import com.rupibook.app.ui.theme.RupiBookTheme
import java.util.UUID
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    budgets: List<BudgetListItem>,
    overallBudget: Long,
    overallSpent: Long,
    isLoading: Boolean = false,
    onAddClick: (UUID?, Long, Int) -> Unit,
    onEditClick: (BudgetListItem, UUID?, Long, Int) -> Unit,
    onDeleteClick: (UUID) -> Unit,
    onBack: () -> Unit,
    categories: List<CategoryListItem> = emptyList()
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetListItem?>(null) }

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
                            text = "Budgets",
                            fontSize = 20.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add budget",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Overall budget progress
                if (overallBudget > 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Overall Budget", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = "${formatAmount(overallSpent)} / ${formatAmount(overallBudget)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.padding(8.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            progress = (overallSpent.toFloat() / overallBudget).coerceIn(0f, 1f),
                            color = if (overallSpent > overallBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text(
                            text = if (overallSpent > overallBudget) "Over budget by ${formatAmount(overallSpent - overallBudget)}" else "Remaining: ${formatAmount(overallBudget - overallSpent)}",
                            fontSize = 12.sp,
                            color = if (overallSpent > overallBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.padding(vertical = 8.dp))

                // Category budgets
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp, horizontal = 16.dp)
                    ) {
                        items(budgets, key = { it.id }) { budget ->
                            BudgetItemCard(
                                budget = budget,
                                onEditClick = { editingBudget = budget },
                                onDeleteClick = { onDeleteClick(budget.id) }
                            )
                        }
                    }
                }
            }
        }

        // Add dialog
        if (showAddDialog) {
            BudgetAddEditDialog(
                title = "Add Budget",
                categories = categories,
                onConfirm = { categoryId, monthlyLimit, alertThreshold ->
                    onAddClick(categoryId, monthlyLimit, alertThreshold)
                    showAddDialog = false
                },
                onDismiss = { showAddDialog = false },
                confirmText = "Add"
            )
        }

        // Edit dialog
        editingBudget?.let { budget ->
            BudgetAddEditDialog(
                title = "Edit Budget",
                categories = categories,
                onConfirm = { categoryId, monthlyLimit, alertThreshold ->
                    onEditClick(budget, categoryId, monthlyLimit, alertThreshold)
                    editingBudget = null
                },
                onDismiss = { editingBudget = null },
                initialCategoryId = budget.categoryId,
                initialMonthlyLimit = budget.monthlyLimit,
                initialAlertThreshold = budget.alertThresholdPct,
                confirmText = "Update"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetItemCard(
    budget: BudgetListItem,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val progress = (budget.spentAmount.toFloat() / budget.monthlyLimit).coerceIn(0f, 1f)
    val isOverBudget = budget.spentAmount > budget.monthlyLimit
    val isNearThreshold = progress >= (budget.alertThresholdPct / 100f) && !isOverBudget

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (budget.categoryIcon != null) {
                            Text(text = budget.categoryIcon, fontSize = 20.sp)
                        }
                        Text(
                            text = budget.categoryName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = "${formatAmount(budget.spentAmount)} / ${formatAmount(budget.monthlyLimit)}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isOverBudget) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Over budget",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                    } else if (isNearThreshold) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Near threshold",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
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
            Spacer(modifier = Modifier.padding(8.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(8.dp),
                progress = progress,
                color = if (isOverBudget) MaterialTheme.colorScheme.error
                else if (isNearThreshold) MaterialTheme.colorScheme.tertiary
                else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        }
    }
}

fun formatAmount(paise: Long): String {
    val sign = if (paise < 0) "-" else ""
    val absPaise = kotlin.math.abs(paise)
    val rupees = absPaise / 100
    val paiseRemainder = absPaise % 100
    return "$sign₹${String.format(java.util.Locale.getDefault(), "%d.%02d", rupees, paiseRemainder)}"
}