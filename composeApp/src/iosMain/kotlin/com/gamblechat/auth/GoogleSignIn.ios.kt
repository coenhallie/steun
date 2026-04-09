package com.gamblechat.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.gamblechat.data.repository.AuthRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
actual fun rememberGoogleSignInLauncher(
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
): () -> Unit {
    val authRepository = koinInject<AuthRepository>()
    val scope = rememberCoroutineScope()

    return {
        scope.launch {
            try {
                authRepository.signInWithGoogle()
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Google sign-in failed")
            }
        }
    }
}
