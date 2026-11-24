package com.rupibook.app.ui.screens.booksetup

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
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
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
import com.rupibook.app.ui.theme.RupiBookTheme
import java.util.UUID
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background

data class SetupCategory(
    val name: String,
    val icon: String,
    val color: String,
    var isSelected: Boolean = true
)

data class SetupSource(
    val name: String,
    var isSelected: Boolean = true
)

data class SetupPaymentMode(
    val name: String,
    var isSelected: Boolean = true
)

@Composable
fun BookSetupScreen(
    onComplete: (bookName: String, currency: String) -> Unit,
    onSkip: () -> Unit = {}
) {
    var bookName by remember { mutableStateOf("") }
    var selectedCurrency by remember { mutableStateOf("INR") }
    var currentStep by remember { mutableStateOf(0) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    val currencies = listOf("INR", "USD", "EUR", "GBP")

    val defaultCategories = remember {
        mutableStateOf(listOf(
            SetupCategory("Food & Dining", "🍔", "#FF6B6B", true),
            SetupCategory("Transport", "🚌", "#4ECDC4", true),
            SetupCategory("Shopping", "🛍️", "#FFE66D", true),
            SetupCategory("Bills & Utilities", "📄", "#A8E6CF", true),
            SetupCategory("Entertainment", "🎮", "#FFB7B2", true),
            SetupCategory("Healthcare", "🏥", "#D4A5A5", true),
            SetupCategory("Education", "📚", "#9BF6FF", true),
            SetupCategory("Travel", "✈️", "#CAFFBF", true),
            SetupCategory("Income", "💰", "#98FF98", true),
            SetupCategory("Other", "📦", "#E0E0E0", true)
        ))
    }

    val defaultSources = remember {
        mutableStateOf(listOf(
            SetupSource("Salary", true),
            SetupSource("Freelance", true),
            SetupSource("Investments", true),
            SetupSource("Gifts", true),
            SetupSource("Refunds", true),
            SetupSource("Other Income", true)
        ))
    }

    val defaultPaymentModes = remember {
        mutableStateOf(listOf(
            SetupPaymentMode("Cash", true),
            SetupPaymentMode("UPI", true),
            SetupPaymentMode("Credit Card", true),
            SetupPaymentMode("Debit Card", true),
            SetupPaymentMode("Net Banking", true),
            SetupPaymentMode("Wallet", true),
        ))
    }

    val stepTitles = listOf(
        "Book Details",
        "Categories",
        "Income Sources",
        "Payment Modes",
        "Complete"
    )

    @Composable
    fun BookDetailsStep() {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Text(text = "What should we call your book?", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = bookName,
                onValueChange = { bookName = it },
                label = { Text("Book Name (e.g., Personal, Family, Business)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.padding(vertical = 16.dp))

            Text(text = "Default Currency", fontSize = 18.sp, fontWeight = FontWeight.Medium)

            // Currency selector using OutlinedTextField with click
            OutlinedTextField(
                value = selectedCurrency,
                onValueChange = { dropdownExpanded = true },
                readOnly = true,
                label = { Text("Currency") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )

            // Dropdown menu
            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                Column {
                    currencies.forEach { currency ->
                        DropdownMenuItem(
                            text = { Text(text = currency, fontSize = 16.sp) },
                            onClick = {
                                selectedCurrency = currency
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun CategoriesStep() {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(text = "Select categories to track", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = "Tap to toggle categories on/off", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(defaultCategories.value) { category ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(text = category.icon, fontSize = 24.sp)
                                Column {
                                    Text(text = category.name, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "Expense", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = category.isSelected,
                                onCheckedChange = { category.isSelected = it }
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun SourcesStep() {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(text = "Income Sources", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = "Add sources of income you want to track", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(defaultSources.value) { source ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = source.name, fontSize = 18.sp)
                            Switch(
                                checked = source.isSelected,
                                onCheckedChange = { source.isSelected = it }
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun PaymentModesStep() {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(text = "Payment Methods", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = "Select payment methods you use", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(defaultPaymentModes.value) { mode ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = mode.name, fontSize = 18.sp)
                            Switch(
                                checked = mode.isSelected,
                                onCheckedChange = { mode.isSelected = it }
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun CompleteStep() {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Complete",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(96.dp)
            )
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            Text(text = "You're All Set!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            Text(text = "Your book is ready to use", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    RupiBookTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Progress indicator
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        stepTitles.forEachIndexed { index, title ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(
                                            if (index < currentStep) MaterialTheme.colorScheme.primary
                                            else if (index == currentStep) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outline
                                            , shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (index <= currentStep) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (index < 4) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(2.dp)
                                            .background(if (index < currentStep) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.padding(vertical = 16.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        progress = (currentStep + 1f) / 5
                    )
                }
                Spacer(modifier = Modifier.padding(vertical = 24.dp))

                // Current step content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                ) {
                    when (currentStep) {
                        0 -> BookDetailsStep()
                        1 -> CategoriesStep()
                        2 -> SourcesStep()
                        3 -> PaymentModesStep()
                        4 -> CompleteStep()
                    }
                }

                // Navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(onClick = { currentStep-- }) {
                            Text(text = "Back", fontSize = 16.sp)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (currentStep < 4) {
                        Button(
                            onClick = {
                                if (currentStep == 0 && bookName.isBlank()) {
                                    return@Button
                                }
                                currentStep++
                            },
                            enabled = currentStep != 0 || bookName.isNotBlank()
                        ) {
                            Text(text = "Next", fontSize = 16.sp)
                        }
                    } else {
                        Button(onClick = { onComplete(bookName, selectedCurrency) }) {
                            Text(text = "Finish Setup", fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}