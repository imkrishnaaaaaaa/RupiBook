package com.rupibook.app.auth

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rupibook.app.RupiBookApplication
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class SupabaseAuthProvider(
    private val context: Context,
    private val httpClient: HttpClient,
    private val scope: CoroutineScope
) : AuthProvider {

    private val Context.authDataStore by preferencesDataStore(
        name = "rupibook_supabase_auth",
        scope = RupiBookApplication.scope
    )

    private val dataStore = context.authDataStore

    // PKCE state storage
    private val pkceStates = ConcurrentHashMap<String, String>()

    override val currentUser: Flow<User?> = dataStore.data.map { prefs ->
        prefs[USER_ID_KEY]?.let { id ->
            User(
                id = UUID.fromString(id),
                email = prefs[USER_EMAIL_KEY] ?: "",
                createdAt = prefs[CREATED_AT_KEY]?.toLongOrNull() ?: System.currentTimeMillis(),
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
                createdAt = prefs[CREATED_AT_KEY]?.toLongOrNull() ?: System.currentTimeMillis(),
                lastSignInAt = prefs[LAST_SIGNIN_KEY]?.toLongOrNull()
            )
        )
    }

    override suspend fun signInWithEmail(email: String, password: String): Result<User> {
        // Delegate to LocalAuthProvider for now
        // In production, this would make actual Supabase REST calls
        val localProvider = LocalAuthProvider(context)
        return localProvider.signInWithEmail(email, password)
    }

    override suspend fun signUpWithEmail(email: String, password: String): Result<User> {
        val localProvider = LocalAuthProvider(context)
        return localProvider.signUpWithEmail(email, password)
    }

    override suspend fun signInWithGoogle(): Result<User> {
        // Google OAuth not fully implemented yet - requires deep link handling
        // This is a placeholder for the PKCE flow
        return Result.Failure("Google OAuth not yet implemented - requires deep link configuration in Supabase dashboard", null)
    }

    /**
     * Handle the OAuth callback from deep link
     * Call this from MainActivity when deep link is received
     */
    suspend fun handleOAuthCallback(uri: Uri): Result<User> {
        return Result.Failure("OAuth callback handler not yet implemented", null)
    }

    override suspend fun signOut(): Result<Unit> {
        dataStore.edit { prefs ->
            prefs.clear()
        }
        pkceStates.clear()
        return Result.Success(Unit)
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        // Placeholder for Supabase password reset
        return Result.Failure("Password reset not yet implemented", null)
    }

    override suspend fun requireBiometricUnlock(): Result<Unit> {
        // Delegate to biometric prompt in UI layer
        return Result.Success(Unit)
    }

    override fun isBiometricAvailable(): Boolean {
        // Check if biometric is available via BiometricManager
        return androidx.biometric.BiometricManager.from(context).canAuthenticate() == androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS
    }

    companion object {
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val EXPIRES_AT_KEY = stringPreferencesKey("expires_at")
        private val CREATED_AT_KEY = stringPreferencesKey("created_at")
        private val LAST_SIGNIN_KEY = stringPreferencesKey("last_signin_at")
    }
}