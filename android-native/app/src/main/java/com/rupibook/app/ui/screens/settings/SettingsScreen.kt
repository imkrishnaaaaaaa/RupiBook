package com.rupibook.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rupibook.app.ui.theme.RupiBookTheme

@Composable
fun SettingsScreen(
  onLogout: () -> Unit,
  onSyncNow: () -> Unit,
  onBackupDb: () -> Unit,
  onBiometricSetup: () -> Unit = {}
) {
  RupiBookTheme {
    Surface(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(text = "Settings", fontSize = 28.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))

        Button(onClick = onSyncNow, modifier = Modifier.fillMaxWidth()) {
          Text(text = "Sync Now", fontSize = 18.sp)
        }

        OutlinedButton(onClick = onBackupDb, modifier = Modifier.fillMaxWidth()) {
          Text(text = "Backup Database", fontSize = 18.sp)
        }

        OutlinedButton(onClick = { /* TODO: show about */ }, modifier = Modifier.fillMaxWidth()) {
          Text(text = "About", fontSize = 18.sp)
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(32.dp))

        TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
          Text(text = "Logout", fontSize = 18.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
        }
      }
    }
  }
}