package com.rupibook.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp

@Composable
fun MaterialTheme.colors() = MaterialTheme.colorScheme

@Composable
fun MaterialTheme.typography() = MaterialTheme.typography

@Composable
fun MaterialTheme.shapes() = MaterialTheme.shapes

// Type aliases for convenience
typealias ColorScheme = androidx.compose.material3.ColorScheme
typealias TextStyle = androidx.compose.ui.text.TextStyle