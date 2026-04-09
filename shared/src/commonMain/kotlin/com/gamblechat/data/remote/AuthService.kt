package com.gamblechat.data.remote

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthService {
    private val auth = SupabaseProvider.client.auth

    val sessionStatus: StateFlow<SessionStatus> = auth.sessionStatus

    suspend fun signUp(email: String, password: String, nickname: String, timezone: String) {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
            this.data = buildJsonObject {
                put("username", nickname)
                put("timezone", timezone)
            }
        }
    }

    suspend fun signInWithEmail(email: String, password: String) {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    fun getUserMetadata(): Map<String, String> {
        val user = auth.currentUserOrNull() ?: return emptyMap()
        val meta = user.userMetadata ?: return emptyMap()
        return buildMap {
            meta["username"]?.toString()?.trim('"')?.let { put("username", it) }
            meta["timezone"]?.toString()?.trim('"')?.let { put("timezone", it) }
        }
    }

    fun getOAuthDisplayName(): String? {
        val user = auth.currentUserOrNull() ?: return null
        val meta = user.userMetadata ?: return null
        return (meta["full_name"] ?: meta["name"] ?: meta["username"])
            ?.toString()?.trim('"')
    }

    suspend fun signInWithGoogle() {
        auth.signInWith(Google)
    }

    suspend fun signInWithGoogleIdToken(idToken: String, rawNonce: String) {
        auth.signInWith(IDToken) {
            this.idToken = idToken
            this.provider = Google
            this.nonce = rawNonce
        }
    }

    suspend fun signOut() {
        auth.signOut()
    }

    fun getCurrentUserId(): String? {
        return auth.currentUserOrNull()?.id
    }

    suspend fun awaitCurrentUserId(): String? {
        val status = auth.sessionStatus.first { it !is SessionStatus.Initializing }
        if (status !is SessionStatus.Authenticated) return null

        try {
            auth.refreshCurrentSession()
        } catch (_: Exception) {
            // Refresh failed (e.g. network), but session is already authenticated
        }
        return auth.currentUserOrNull()?.id
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUserOrNull() != null
    }
}
