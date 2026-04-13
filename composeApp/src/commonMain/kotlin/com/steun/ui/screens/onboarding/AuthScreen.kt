package com.steun.ui.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.steun.data.repository.AuthRepository
import com.steun.ui.localization.LocalStrings
import com.steun.ui.theme.SurfaceContainerHigh
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font
import org.koin.compose.koinInject
import steun.composeapp.generated.resources.Res
import steun.composeapp.generated.resources.merriweather_bold

class AuthScreen : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val authRepository = koinInject<AuthRepository>()
        val scope = rememberCoroutineScope()

        val strings = LocalStrings.current
        var isSignUp by remember { mutableStateOf(true) }
        var username by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        val isFormValid = if (isSignUp) {
            username.isNotBlank() && email.isNotBlank() && password.length >= 6
        } else {
            email.isNotBlank() && password.length >= 6
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Top bar — app name left, decorative icon right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Steun",
                    fontFamily = FontFamily(
                        Font(Res.font.merriweather_bold, FontWeight.Bold),
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = (-0.3).sp,
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.tertiary)
                        .clickable { navigator.pop() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "\u2731",
                        color = MaterialTheme.colorScheme.onTertiary,
                        fontSize = 22.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Headline
            Text(
                text = if (isSignUp) strings.authJoinTitle else strings.authWelcomeBackTitle,
                style = MaterialTheme.typography.headlineLarge,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtext
            Text(
                text = if (isSignUp) strings.authJoinSubtitle else strings.authWelcomeBackSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Username field (sign-up only)
            AnimatedVisibility(visible = isSignUp) {
                Column {
                    TonalTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = strings.authUsername,
                        placeholder = strings.authUsernamePlaceholder,
                        trailingIcon = Icons.Filled.AlternateEmail,
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            // Email field
            TonalTextField(
                value = email,
                onValueChange = { email = it },
                label = strings.authEmail,
                placeholder = strings.authEmailPlaceholder,
                trailingIcon = Icons.Outlined.Email,
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Password field
            TonalTextField(
                value = password,
                onValueChange = { password = it },
                label = strings.authPassword,
                placeholder = strings.authPasswordPlaceholder,
                trailingIcon = Icons.Filled.Lock,
                visualTransformation = PasswordVisualTransformation(),
            )

            // Error
            error?.let { msg ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Primary CTA
            Button(
                onClick = {
                    isLoading = true
                    error = null
                    scope.launch {
                        try {
                            if (isSignUp) {
                                authRepository.signUp(
                                    email = email.trim(),
                                    password = password,
                                    nickname = username.trim(),
                                    timezone = kotlinx.datetime.TimeZone.currentSystemDefault().id,
                                )
                            } else {
                                authRepository.signInWithEmail(email.trim(), password)
                            }
                        } catch (e: Exception) {
                            val msg = e.message.orEmpty()
                            error = when {
                                "invalid_credentials" in msg -> strings.authErrorInvalidCredentials
                                else -> strings.authErrorGeneric
                            }
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                enabled = !isLoading && isFormValid,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = if (isSignUp) strings.authCreateAccount else strings.authLogIn,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Toggle sign up / log in
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainerHigh)
                    .clickable {
                        isSignUp = !isSignUp
                        error = null
                    }
                    .padding(vertical = 16.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            ) {
                Text(
                    text = if (isSignUp) strings.authAlreadyHaveAccount else strings.authDontHaveAccount,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (isSignUp) strings.authLogInLink else strings.authSignUpLink,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Divider with "or continue with"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                Text(
                    text = strings.authOrContinueWith,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Google sign-in button
            var isGoogleLoading by remember { mutableStateOf(false) }

            val launchGoogleSignIn = com.steun.auth.rememberGoogleSignInLauncher(
                onSuccess = { isGoogleLoading = false },
                onError = { msg ->
                    isGoogleLoading = false
                    error = strings.authErrorGoogleSignIn
                },
            )

            Button(
                onClick = {
                    isGoogleLoading = true
                    error = null
                    launchGoogleSignIn()
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                enabled = !isLoading && !isGoogleLoading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                if (isGoogleLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    GoogleLogo(modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = strings.authContinueWithGoogle,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer links
            val uriHandler = LocalUriHandler.current
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp),
            ) {
                FooterLink(
                    text = strings.authPrivacy,
                    onClick = { uriHandler.openUri("https://coenhallie.github.io/steun/privacy-policy.html") },
                )
                Spacer(modifier = Modifier.width(32.dp))
                FooterLink(strings.authTerms)
                Spacer(modifier = Modifier.width(32.dp))
                FooterLink(strings.authSecurity)
            }
        }
    }
}

@Composable
private fun TonalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    trailingIcon: ImageVector,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    Column {
        // Label
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.sp,
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Tonal input field — no outline, surface-container background
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            visualTransformation = visualTransformation,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerHigh)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                        }
                        innerTextField()
                    }
                    Icon(
                        trailingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                }
            },
        )
    }
}

@Composable
private fun FooterLink(text: String, onClick: (() -> Unit)? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        letterSpacing = 1.5.sp,
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
    )
}

@Composable
private fun GoogleLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2
        val cy = h / 2
        val r = w * 0.45f
        val strokeW = w * 0.18f

        // Blue arc (top-right)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -45f, sweepAngle = -105f,
            useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Butt),
            topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2),
        )
        // Green arc (bottom-right)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 75f, sweepAngle = -120f,
            useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Butt),
            topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2),
        )
        // Yellow arc (bottom-left)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 75f, sweepAngle = 60f,
            useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Butt),
            topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2),
        )
        // Red arc (top-left)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 135f, sweepAngle = 75f,
            useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Butt),
            topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2),
        )
        // Blue horizontal bar (the "notch" of the G)
        drawRect(
            color = Color(0xFF4285F4),
            topLeft = Offset(cx, cy - strokeW / 2),
            size = Size(r + strokeW / 2, strokeW),
        )
    }
}
