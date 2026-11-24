package com.rupibook.app.auth

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rupibook.app.RupiBookApplication
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class LocalAuthProvider(
  private val context: Context
) : AuthProvider {

  // Use the Context extension property delegate for preferencesDataStore
  private val Context.authDataStore by preferencesDataStore(
    name = "rupibook_auth_prefs",
    scope = RupiBookApplication.scope
  )

  private val dataStore = context.authDataStore

  override val currentUser: Flow<User?> = dataStore.data.map { prefs ->
    prefs[USER_ID_KEY]?.let { id ->
      User(
        id = UUID.fromString(id),
        email = prefs[USER_EMAIL_KEY] ?: "",
        createdAt = System.currentTimeMillis(),
        lastSignInAt = prefs[LAST_SIGNIN_KEY]?.toLongOrNull(),
        userMetadata = emptyMap()
      )
    }
  }

  override val session: Flow<Session?> = dataStore.data.map { prefs ->
    val userId = prefs[USER_ID_KEY] ?: return@map null
    val accessToken = prefs[ACCESS_TOKEN_KEY] ?: return@map null
    val refreshToken = prefs[REFRESH_TOKEN_KEY] ?: return@map null
    val expiresAt = prefs[EXPIRES_AT_KEY]?.toLongOrNull() ?: return@map null

    Session(
      accessToken = accessToken,
      refreshToken = refreshToken,
      expiresAt = expiresAt,
      user = User(
        id = UUID.fromString(userId),
        email = prefs[USER_EMAIL_KEY] ?: "",
        createdAt = System.currentTimeMillis(),
        lastSignInAt = prefs[LAST_SIGNIN_KEY]?.toLongOrNull()
      )
    )
  }

  override suspend fun signInWithEmail(email: String, password: String): Result<User> {
    // Simulate sign in - in production would call Supabase auth endpoint
    val userId = UUID.randomUUID()
    val accessToken = "local_token_${System.currentTimeMillis()}"
    val refreshToken = "local_refresh_${System.currentTimeMillis()}"
    val expiresAt = System.currentTimeMillis() + 3600000

    dataStore.edit { prefs ->
      prefs[USER_ID_KEY] = userId.toString()
      prefs[USER_EMAIL_KEY] = email
      prefs[ACCESS_TOKEN_KEY] = accessToken
      prefs[REFRESH_TOKEN_KEY] = refreshToken
      prefs[EXPIRES_AT_KEY] = expiresAt.toString()
      prefs[LAST_SIGNIN_KEY] = System.currentTimeMillis().toString()
    }

    return Result.Success(User(
      id = userId,
      email = email,
      createdAt = System.currentTimeMillis(),
      lastSignInAt = System.currentTimeMillis()
    ))
  }

  override suspend fun signUpWithEmail(email: String, password: String): Result<User> {
    // Sign up redirects to sign in
    return signInWithEmail(email, password)
  }

  override suspend fun signInWithGoogle(): Result<User> {
    // Google OAuth not implemented in local mode
    return Result.Failure("Google sign in not available in local mode", null)
  }

  override suspend fun signOut(): Result<Unit> {
    dataStore.edit { prefs ->
      prefs.clear()
    }
    return Result.Success(Unit)
  }

  override suspend fun resetPassword(email: String): Result<Unit> {
    // Password reset not implemented in local mode
    return Result.Failure("Password reset not available in local mode", null)
  }

  override suspend fun requireBiometricUnlock(): Result<Unit> {
    // No biometric in local mode
    return Result.Success(Unit)
  }

  override fun isBiometricAvailable(): Boolean = false

  companion object {
    private val USER_ID_KEY = stringPreferencesKey("user_id")
    private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
    private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
    private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    private val EXPIRES_AT_KEY = stringPreferencesKey("expires_at")
    private val LAST_SIGNIN_KEY = stringPreferencesKey("last_signin_at")
  }
}