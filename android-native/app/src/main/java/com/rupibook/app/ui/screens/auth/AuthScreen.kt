package com.rupibook.app.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.auth.AuthProvider
import com.rupibook.app.ui.theme.RupiBookTheme
import kotlinx.coroutines.launch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.width
import android.util.Patterns
import androidx.compose.foundation.layout.padding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
  onLogin: (email: String, password: String) -> Unit,
  onGoogleLogin: () -> Unit,
  onSkip: () -> Unit,
  onForgotPassword: () -> Unit,
  onSignUp: () -> Unit
) {
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  val authProvider = RupiBookApplication.instance.container.authProvider
  val coroutineScope = rememberCoroutineScope()

  fun handleLogin(
    email: String,
    password: String
  ) {
    if (email.isBlank() || password.isBlank()) {
      errorMessage = "Please enter email and password"
      return
    }
    errorMessage = null
    isLoading = true

    coroutineScope.launch {
      val result = authProvider.signInWithEmail(email, password)
      isLoading = false
      if (result.isSuccess()) {
        onLogin(email, password)
      } else {
        errorMessage = result.getOrNull()?.toString() ?: "Sign in failed"
      }
    }
  }

  RupiBookTheme {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = androidx.compose.material3.MaterialTheme.colorScheme.background
    ) {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
      ) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            // Logo/Title
            Text(
              text = "RupiBook",
              fontSize = 32.sp,
              fontWeight = FontWeight.Bold,
              color = androidx.compose.material3.MaterialTheme.colorScheme.primary
            )
            Text(
              text = "Track expenses effortlessly",
              fontSize = 16.sp,
              color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Error message
            if (errorMessage != null) {
              Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                  containerColor = androidx.compose.material3.MaterialTheme.colorScheme.errorContainer
                )
              ) {
                Text(
                  text = errorMessage!!,
                  modifier = Modifier.padding(16.dp),
                  fontSize = 14.sp,
                  color = androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer
                )
              }
            }

            // Email field
            OutlinedTextField(
              value = email,
              onValueChange = { email = it },
              label = { Text("Email") },
              modifier = Modifier.fillMaxWidth(),
              singleLine = true
            )

            // Password field
            OutlinedTextField(
              value = password,
              onValueChange = { password = it },
              label = { Text("Password") },
              modifier = Modifier.fillMaxWidth(),
              visualTransformation = PasswordVisualTransformation(),
              singleLine = true
            )

            // Forgot password
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End
            ) {
              TextButton(onClick = onForgotPassword) {
                Text(text = "Forgot Password?", fontSize = 14.sp)
              }
            }

            // Login button
            Button(
              onClick = { handleLogin(email, password) },
              modifier = Modifier.fillMaxWidth().height(56.dp),
              enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
              colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                disabledContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
              )
            ) {
              if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                  modifier = Modifier.size(24.dp),
                  color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                )
              } else {
                Text(text = "Sign In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
              }
            }

            // Divider
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              androidx.compose.foundation.layout.Box(
                modifier = Modifier
                  .weight(1f)
                  .height(1.dp)
                  .background(androidx.compose.material3.MaterialTheme.colorScheme.outline)
              )
              Text(
                text = "  or  ",
                fontSize = 14.sp,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
              )
              androidx.compose.foundation.layout.Box(
                modifier = Modifier
                  .weight(1f)
                  .height(1.dp)
                  .background(androidx.compose.material3.MaterialTheme.colorScheme.outline)
              )
            }

            // Google Sign In
            Button(
              onClick = onGoogleLogin,
              modifier = Modifier.fillMaxWidth().height(56.dp),
              enabled = !isLoading,
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
              ),
              border = BorderStroke(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.outline)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
              ) {
                // Use text "G" as Google icon since icon import is problematic
                Text(
                  text = "G",
                  fontSize = 20.sp,
                  fontWeight = FontWeight.Bold,
                  color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(12.dp))
                Text(text = "Continue with Google", fontSize = 16.sp, fontWeight = FontWeight.Medium)
              }
            }

            // Skip
            TextButton(onClick = onSkip) {
              Text(text = "Skip for now", fontSize = 14.sp)
            }

            // Sign up
            Row(
              horizontalArrangement = Arrangement.Center
            ) {
              Text(text = "Don't have an account? ", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
              TextButton(onClick = onSignUp) {
                Text(text = "Sign Up", fontSize = 14.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}