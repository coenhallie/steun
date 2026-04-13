package com.steun.auth

import androidx.compose.runtime.Composable

@Composable
expect fun rememberGoogleSignInLauncher(
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
): () -> Unit
