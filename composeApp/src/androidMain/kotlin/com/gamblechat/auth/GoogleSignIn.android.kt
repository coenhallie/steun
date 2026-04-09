package com.gamblechat.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.gamblechat.data.repository.AuthRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import java.security.MessageDigest
import java.util.UUID

private const val GOOGLE_WEB_CLIENT_ID =
    "86873973982-e81ii1lkmb99bm6te87qnt3jvcnthjps.apps.googleusercontent.com"

@Composable
actual fun rememberGoogleSignInLauncher(
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val authRepository = koinInject<AuthRepository>()
    val scope = rememberCoroutineScope()

    return {
        scope.launch {
            try {
                val rawNonce = UUID.randomUUID().toString()
                val hashedNonce = MessageDigest.getInstance("SHA-256")
                    .digest(rawNonce.toByteArray())
                    .joinToString("") { "%02x".format(it) }

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setServerClientId(GOOGLE_WEB_CLIENT_ID)
                    .setFilterByAuthorizedAccounts(false)
                    .setNonce(hashedNonce)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(context)
                val result = credentialManager.getCredential(context, request)
                val googleCredential = GoogleIdTokenCredential.createFrom(result.credential.data)

                authRepository.signInWithGoogleIdToken(googleCredential.idToken, rawNonce)
                onSuccess()
            } catch (_: GetCredentialCancellationException) {
                // User cancelled — do nothing
            } catch (e: Exception) {
                onError(e.message ?: "Google sign-in failed")
            }
        }
    }
}
