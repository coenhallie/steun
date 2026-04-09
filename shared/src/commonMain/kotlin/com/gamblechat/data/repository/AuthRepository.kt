package com.gamblechat.data.repository

import com.gamblechat.data.model.User
import com.gamblechat.data.remote.AuthService
import com.gamblechat.data.remote.UserService
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.TimeZone

class AuthRepository(
    private val authService: AuthService,
    private val userService: UserService,
) {
    val sessionStatus: StateFlow<SessionStatus> = authService.sessionStatus

    suspend fun signUp(email: String, password: String, nickname: String, timezone: String): User {
        authService.signUp(email, password, nickname, timezone)
        val userId = authService.awaitCurrentUserId()
            ?: throw IllegalStateException("Sign-up failed")
        return userService.createProfile(userId, nickname, timezone)
    }

    suspend fun signInWithEmail(email: String, password: String): User? {
        authService.signInWithEmail(email, password)
        val userId = authService.awaitCurrentUserId() ?: return null
        val existing = userService.getProfile(userId)
        if (existing != null) return existing

        // Profile missing — recreate from auth metadata
        val meta = authService.getUserMetadata()
        val username = meta["username"] ?: "User-${userId.take(8)}"
        val timezone = meta["timezone"] ?: "UTC"
        return userService.createProfile(userId, username, timezone)
    }

    suspend fun signInWithGoogle() {
        authService.signInWithGoogle()
    }

    suspend fun signInWithGoogleIdToken(idToken: String, rawNonce: String) {
        authService.signInWithGoogleIdToken(idToken, rawNonce)
    }

    suspend fun signOut() {
        authService.signOut()
    }

    fun getCurrentUserId(): String? = authService.getCurrentUserId()

    suspend fun awaitCurrentUserId(): String? = authService.awaitCurrentUserId()

    fun isLoggedIn(): Boolean = authService.isLoggedIn()

    /** Returns true if a new profile was created (first-time user). */
    suspend fun ensureProfileExists(): Boolean {
        val userId = awaitCurrentUserId() ?: return false
        val existing = userService.getProfile(userId)
        if (existing != null) return false

        val anonName = "Anon-${userId.take(6)}"
        val timezone = TimeZone.currentSystemDefault().id
        userService.createProfile(userId, anonName, timezone)
        return true
    }
}
