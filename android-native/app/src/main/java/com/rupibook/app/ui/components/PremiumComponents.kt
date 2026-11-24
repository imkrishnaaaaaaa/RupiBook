package com.rupibook.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rupibook.app.ui.theme.CustomShapes
import com.rupibook.app.ui.theme.Motion
import com.rupibook.app.ui.theme.Radius
import com.rupibook.app.ui.theme.RupiBookTheme
import com.rupibook.app.ui.theme.Spacing
import com.rupibook.app.ui.theme.Typography
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.rememberRipple
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberRipple
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberRipple
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.fillMaxHeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    elevation: Int = 0,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed = interactionSource.collectIsPressedAsState()
    val hovered = androidx.compose.foundation.rememberHoverable { pressed.value }
    
    val backgroundColor = if (pressed.value) {
        MaterialTheme.colorScheme.surfaceVariant
    } else if (hovered) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    
    Surface(
        modifier = modifier
            .clip(Radius.Card)
            .shadow(
                elevation = when {
                    pressed.value -> 0.dp
                    hovered -> 8.dp
                    else -> 4.dp
                },
                shape = Radius.Card,
                color = MaterialTheme.colorScheme.shadow
            )
            .fillMaxWidth(),
        color = backgroundColor,
        shape = Radius.Card
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.foundation.rememberRipple(),
                    onClick = onClick
                )
                .padding(Spacing.LG),
            contentAlignment = Alignment.TopStart
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
        disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.38f)
    ),
    shape: androidx.compose.ui.graphics.Shape = Radius.Button,
    content: @Composable () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = enabled,
        colors = colors,
        shape = shape,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        borderColor = MaterialTheme.colorScheme.outline,
        disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
        disabledContentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
        disabledBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)
    ),
    shape: androidx.compose.ui.graphics.Shape = Radius.Button,
    borderWidth: androidx.compose.ui.unit.Dp = 1.5.dp,
    content: @Composable () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = enabled,
        colors = colors,
        shape = shape,
        border = androidx.compose.foundation.BorderStroke(borderWidth, MaterialTheme.colorScheme.outline),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation? = null,
    keyboardOptions: androidx.compose.ui.text.input.KeyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default,
    keyboardActions: androidx.compose.ui.text.input.KeyboardActions = androidx.compose.ui.text.input.KeyboardActions.Default
) {
    var showError by remember { mutableStateOf(isError && value.isNotEmpty()) }
    
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, style = MaterialTheme.typography.bodyMedium) },
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        singleLine = singleLine,
        maxLines = maxLines,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        isError = showError,
        colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            errorBorderColor = MaterialTheme.colorScheme.error,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
            textColor = MaterialTheme.colorScheme.onSurface,
            backgroundColor = MaterialTheme.colorScheme.surface,
            disabledBackgroundColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        ),
        shape = Radius.Input,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumChip(
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit,
    icon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = if (selected) {
        androidx.compose.material3.FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            iconColor = MaterialTheme.colorScheme.primary,
            selectedIconColor = MaterialTheme.colorScheme.primary
        )
    } else {
        androidx.compose.material3.FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedIconColor = MaterialTheme.colorScheme.primary
        )
    }
    
    androidx.compose.material3.FilterChip(
        onClick = onClick,
        selected = selected,
        onSelectedChange = { _ -> },
        label = { 
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        },
        leadingIcon = icon,
        modifier = modifier.padding(end = Spacing.SM),
        colors = colors,
        shape = Radius.Chip
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumListItem(
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed = interactionSource.collectIsPressedAsState()
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (pressed.value) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else Color.Transparent
            )
            .padding(horizontal = Spacing.LG, vertical = Spacing.MD)
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = androidx.compose.foundation.rememberRipple(),
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.MD)
        ) {
            // Leading icon
            if (leadingIcon != null) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = title,
                        tint = iconColor
                    )
                }
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(Spacing.MD))
            }
            
            // Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = Spacing.SM),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
            
            // Trailing
            trailing?.invoke()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(Spacing.XXXL),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.LG)
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(Radius.Full)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }
            
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                textAlign = TextAlign.Center
            )
            
            actionLabel?.let { label ->
                PremiumButton(
                    onClick = onAction!!,
                    content = { Text(text = label) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumSectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.LG, vertical = Spacing.SM),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        
        actionLabel?.let { label ->
            TextButton(
                onClick = onAction!!,
                modifier = Modifier.padding(start = Spacing.SM)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumAmountDisplay(
    amount: Long,
    isIncome: Boolean = false,
    fontSize: Int = 48,
    showSign: Boolean = true,
    modifier: Modifier = Modifier
) {
    val sign = if (showSign) (if (isIncome) "+" else "-") else ""
    val absAmount = kotlin.math.abs(amount)
    val rupees = absAmount / 100
    val paise = absAmount % 100
    val formatted = String.format(java.util.Locale.getDefault(), "₹%d.%02d", rupees, paise)
    
    Text(
        text = "$sign$formatted",
        fontSize = fontSize.sp,
        fontWeight = FontWeight.Bold,
        color = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumCategoryIcon(
    category: String,
    size: Int = 32,
    modifier: Modifier = Modifier
) {
    val (icon, color) = when (category.lowercase()) {
        "food", "food & dining", "dining" -> "🍔" to MaterialTheme.colorScheme.error
        "transport", "uber", "taxi" -> "🚌" to MaterialTheme.colorScheme.primary
        "shopping" -> "🛍️" to MaterialTheme.colorScheme.secondary
        "salary", "income" -> "💰" to MaterialTheme.colorScheme.tertiary
        "bills", "utilities" -> "📄" to MaterialTheme.colorScheme.primary
        "entertainment" -> "🎮" to MaterialTheme.colorScheme.error
        "healthcare" -> "🏥" to MaterialTheme.colorScheme.error
        "education" -> "📚" to MaterialTheme.colorScheme.tertiary
        "travel" -> "✈️" to MaterialTheme.colorScheme.primary
        else -> "📦" to MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Box(
        modifier = modifier.size(size.dp).clip(Radius.Full),
        contentAlignment = Alignment.Center
    ) {
        Text(text = icon, fontSize = (size * 0.5).dp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumProgressBar(
    progress: Float,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
    height: androidx.compose.ui.unit.Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.LinearProgressIndicator(
        progress = progress.coerceIn(0f, 1f),
        modifier = modifier.fillMaxWidth().height(height),
        color = color,
        trackColor = trackColor,
        strokeCap = true
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumNumpad(
    onNumberClick: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "C", "0", "⌫")
    
    Card(
        modifier = modifier.fillMaxWidth().padding(Spacing.LG).height(320.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = Radius.Card
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(Spacing.LG),
            verticalArrangement = Arrangement.spacedBy(Spacing.MD)
        ) {
            keys.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.MD)
                ) {
                    row.forEach { key ->
                        val isAction = key == "C" || key == "⌫"
                        val bgColor = if (isAction) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                        val textColor = if (isAction) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(bgColor, Radius.Button)
                                .clickable(
                                    onClick = {
                                        when (key) {
                                            "C" -> onClear()
                                            "⌫" -> onBackspace()
                                            else -> onNumberClick(key)
                                        }
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }
    }
}

// Screen background wrapper
@Composable
fun PremiumScreen(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopStart
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            content()
        }
    }
}

// Amount input helper
@Composable
fun PremiumAmountInput(
    value: String,
    onValueChange: (String) -> Unit,
    isIncome: Boolean = false,
    modifier: Modifier = Modifier
) {
    var displayValue by remember { mutableStateOf(value) }
    
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.MD)
    ) {
        // Large amount display
        PremiumAmountDisplay(
            amount = displayValue.replace(",", "").toDoubleOrNull()?.let { (it * 100).toLong() } ?: 0L,
            isIncome = isIncome,
            fontSize = 56
        )
        
        // Hidden text field for input
        androidx.compose.material3.TextField(
            value = displayValue,
            onValueChange = { displayValue = it; onValueChange(it) },
            modifier = Modifier
                .fillMaxWidth()
                .height(0.dp)
                .graphicsLayer { alpha = 0f },
            singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                backgroundColor = Color.Transparent,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            )
        )
    }
}