package com.rupibook.app.auth

import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Authentication provider interface. All implementations must be swappable
 * without touching UI code. Default: SupabaseAuthProvider.
 * Future: LocalOnlyAuthProvider, FirebaseAuthProvider, etc.
 */
interface AuthProvider {
  /** Current user session, null if not signed in */
  val currentUser: Flow<User?>

  /** Current session with access token, null if not signed in */
  val session: Flow<Session?>

  /** Sign in with email and password */
  suspend fun signInWithEmail(email: String, password: String): Result<User>

  /** Sign up with email and password */
  suspend fun signUpWithEmail(email: String, password: String): Result<User>

  /** Sign in with Google OAuth (browser PKCE flow) */
  suspend fun signInWithGoogle(): Result<User>

  /** Sign out current user */
  suspend fun signOut(): Result<Unit>

  /** Send password reset email */
  suspend fun resetPassword(email: String): Result<Unit>

  /** Require biometric unlock on app resume */
  suspend fun requireBiometricUnlock(): Result<Unit>

  /** Check if biometric is available and enrolled */
  fun isBiometricAvailable(): Boolean
}

data class User(
  val id: UUID,
  val email: String,
  val createdAt: Long,
  val lastSignInAt: Long?,
  val userMetadata: Map<String, String> = emptyMap()
)

data class Session(
  val accessToken: String,
  val refreshToken: String,
  val expiresAt: Long,
  val user: User
)

sealed class Result<out T> {
  data class Success<out T>(val value: T) : Result<T>()
  data class Failure(val error: String, val throwable: Throwable? = null) : Result<Nothing>()

  fun isSuccess(): Boolean = this is Success
  fun isFailure(): Boolean = this is Failure

  fun getOrNull(): T? = if (this is Success) value else null
  fun getOrThrow(): T = when (this) {
    is Success -> value
    is Failure -> throw (throwable ?: IllegalStateException(error))
  }
}