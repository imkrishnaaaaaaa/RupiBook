package com.rupibook.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.rupibook.app.auth.AuthProvider
import com.rupibook.app.automation.share.ShareCapture
import com.rupibook.app.di.AppContainer
import com.rupibook.app.navigation.AppNavHost
import com.rupibook.app.ui.theme.RupiBookTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    handleShareIntent(intent)
    handleDeepLink(intent)
    setContent {
      RupiBookTheme {
        val navController = rememberNavController()
        AppNavHost(navController)
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleShareIntent(intent)
    handleDeepLink(intent)
  }

  private fun handleShareIntent(intent: Intent) {
    if (intent.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
      val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra(Intent.EXTRA_SUBJECT) ?: ""
      if (text.isNotBlank()) {
        lifecycleScope.launch {
          ShareCapture.saveFromShare(this@MainActivity, text)
        }
      }
    }
  }

  private fun handleDeepLink(intent: Intent) {
    val data = intent.data
    if (data != null) {
      // Handle OAuth callback
      if (data.toString().startsWith("rupibooknative://auth-callback")) {
        lifecycleScope.launch {
          val authProvider = RupiBookApplication.instance.container.authProvider
          if (authProvider is com.rupibook.app.auth.SupabaseAuthProvider) {
            val result = authProvider.handleOAuthCallback(data)
            // Handle result if needed - for now just log
            if (result.isSuccess()) {
              // Navigate to dashboard
            }
          }
        }
      }
    }
  }
}