package com.rupibook.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.data.SyncState
import com.rupibook.app.data.session.Session
import com.rupibook.app.ui.components.ChipRail
import com.rupibook.app.ui.components.EmptyNote
import com.rupibook.app.ui.components.PrimaryButton
import com.rupibook.app.ui.components.RCard
import com.rupibook.app.ui.components.pressable
import com.rupibook.app.ui.theme.RupiType
import com.rupibook.app.ui.theme.Space
import com.rupibook.app.ui.theme.ThemeMode
import com.rupibook.app.ui.theme.rupi

private enum class AuthMode { SIGN_IN, SIGN_UP, FORGOT }

private fun validEmail(e: String) = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(e.trim())

/**
 * Sign in, create account and forgot password, all on one screen with the text at the bottom.
 * Google sign-in opens a browser tab. Email sign-in talks to Supabase directly.
 */
@Composable
fun LoginScreen(googleBusy: Boolean, googleError: String?, onGoogle: () -> Unit) {
  val c = rupi
  val f = RupiBookApplication.instance.container.finance
  val scope = androidx.compose.runtime.rememberCoroutineScope()
  var mode by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(AuthMode.SIGN_IN) }
  var email by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirm by remember { mutableStateOf("") }
  var busy by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }
  var info by remember { mutableStateOf<String?>(null) }
  val shownError = error ?: googleError
  fun go(m: AuthMode) { mode = m; error = null; info = null; password = ""; confirm = "" }
  fun run(block: suspend () -> Unit) {
    if (busy) return
    busy = true; error = null; info = null
    scope.launch { runCatching { block() }.onFailure { error = it.message ?: "Something went wrong" }; busy = false }
  }
  val blocker = when {
    !validEmail(email) -> "Enter your email"
    mode == AuthMode.SIGN_IN && password.isEmpty() -> "Enter your password"
    mode == AuthMode.SIGN_UP && password.length < 8 -> "Password needs 8 or more characters"
    mode == AuthMode.SIGN_UP && password != confirm -> "Passwords do not match"
    else -> null
  }

  Column(
    Modifier.fillMaxSize().background(c.bg).systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = Space.xl),
    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom,
  ) {
    Spacer(Modifier.weight(1f))
    if (mode == AuthMode.FORGOT) com.rupibook.app.ui.components.IconButton(
      androidx.compose.material.icons.Icons.AutoMirrored.Rounded.ArrowBack, "Back to sign in", { go(AuthMode.SIGN_IN) },
    )
    Text("RupiBook", style = RupiType.hero, color = c.text1, modifier = if (com.rupibook.app.BuildConfig.DEBUG)
      Modifier.pressable({ scope.launch { f.startDemo() } }) else Modifier)
    Text(
      when (mode) {
        AuthMode.SIGN_IN -> "Every rupee, logged and understood."
        AuthMode.SIGN_UP -> "Create your account. Your data syncs with the web app."
        AuthMode.FORGOT -> "We will email you a link to set a new password. Open it on this phone."
      },
      style = RupiType.body, color = c.text2, modifier = Modifier.padding(top = Space.sm, bottom = Space.xl),
    )
    androidx.compose.animation.AnimatedContent(mode, label = "auth",
      transitionSpec = { androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(com.rupibook.app.ui.theme.Motion.SMALL)) togetherWith
        androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(com.rupibook.app.ui.theme.Motion.PRESS)) },
    ) { m ->
      Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Space.sm)) {
        com.rupibook.app.ui.components.InputBox(email, { email = it.trim() }, "Email", email = true)
        if (m != AuthMode.FORGOT) com.rupibook.app.ui.components.InputBox(password, { password = it }, if (m == AuthMode.SIGN_UP) "Password, 8 or more characters" else "Password", password = true)
        if (m == AuthMode.SIGN_UP) com.rupibook.app.ui.components.InputBox(confirm, { confirm = it }, "Type the password again", password = true)
        if (m == AuthMode.SIGN_IN) Text("Forgot password?", style = RupiType.bodyStrong, color = c.brand,
          modifier = Modifier.align(Alignment.End).pressable({ go(AuthMode.FORGOT) }).padding(vertical = Space.sm))
      }
    }
    Spacer(Modifier.height(Space.md))
    (shownError)?.let { Text(it, style = RupiType.caption, color = c.danger, modifier = Modifier.padding(bottom = Space.md)) }
    info?.let { Text(it, style = RupiType.caption, color = c.brand, modifier = Modifier.padding(bottom = Space.md)) }
    PrimaryButton(
      when {
        blocker != null -> blocker
        mode == AuthMode.SIGN_IN -> "Sign in"
        mode == AuthMode.SIGN_UP -> "Create account"
        else -> "Send reset link"
      },
      enabled = blocker == null && !busy, loading = busy,
      onClick = {
        when (mode) {
          AuthMode.SIGN_IN -> run { f.signInWithPassword(email, password) }
          AuthMode.SIGN_UP -> run {
            if (!f.signUp(email, password)) { go(AuthMode.SIGN_IN); info = "Check your inbox and open the link to confirm. Then sign in here." }
          }
          AuthMode.FORGOT -> run { f.sendPasswordReset(email); info = "If an account exists for $email, a reset link is on its way." }
        }
      },
    )
    if (mode != AuthMode.FORGOT) {
      Spacer(Modifier.height(Space.md))
      com.rupibook.app.ui.components.SecondaryButton("Continue with Google", onGoogle, enabled = !busy, loading = googleBusy)
      Row(Modifier.fillMaxWidth().padding(vertical = Space.lg), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
        Text(if (mode == AuthMode.SIGN_IN) "New here? " else "Have an account? ", style = RupiType.body, color = c.text2)
        Text(if (mode == AuthMode.SIGN_IN) "Create an account" else "Sign in", style = RupiType.bodyStrong, color = c.brand,
          modifier = Modifier.pressable({ go(if (mode == AuthMode.SIGN_IN) AuthMode.SIGN_UP else AuthMode.SIGN_IN) }))
      }
    } else Spacer(Modifier.height(Space.xxl))
  }
}

/** Shown after a reset link signs the user in. The app opens only once a new password is saved. */
@Composable
fun NewPasswordScreen() {
  val c = rupi
  val f = RupiBookApplication.instance.container.finance
  val scope = androidx.compose.runtime.rememberCoroutineScope()
  var password by remember { mutableStateOf("") }
  var confirm by remember { mutableStateOf("") }
  var busy by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }
  val blocker = when { password.length < 8 -> "Password needs 8 or more characters"; password != confirm -> "Passwords do not match"; else -> null }
  Column(
    Modifier.fillMaxSize().background(c.bg).systemBarsPadding().imePadding().padding(horizontal = Space.xl),
    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom,
  ) {
    Text("Set a new password", style = RupiType.amount, color = c.text1)
    Text("You opened a reset link. Pick a password you have not used here before.", style = RupiType.body, color = c.text2,
      modifier = Modifier.padding(top = Space.sm, bottom = Space.xl))
    com.rupibook.app.ui.components.InputBox(password, { password = it }, "New password, 8 or more characters", password = true)
    Spacer(Modifier.height(Space.sm))
    com.rupibook.app.ui.components.InputBox(confirm, { confirm = it }, "Type it again", password = true)
    Spacer(Modifier.height(Space.md))
    error?.let { Text(it, style = RupiType.caption, color = c.danger, modifier = Modifier.padding(bottom = Space.md)) }
    PrimaryButton(blocker ?: "Save password", enabled = blocker == null && !busy, loading = busy, onClick = {
      if (busy) return@PrimaryButton
      busy = true; error = null
      scope.launch { runCatching { f.setNewPassword(password) }.onFailure { error = it.message ?: "Could not save" }; busy = false }
    })
    Text("Sign out", style = RupiType.bodyStrong, color = c.text2,
      modifier = Modifier.align(Alignment.CenterHorizontally).pressable({ f.signOut() }).padding(Space.lg))
    Spacer(Modifier.height(Space.lg))
  }
}
