package com.steun.ui.screens.sos

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.steun.domain.usecase.SendSosUseCase
import com.steun.ui.localization.LocalStrings
import com.steun.navigation.NavigationEvents
import com.steun.ui.theme.SosColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import org.koin.compose.koinInject
import steun.composeapp.generated.resources.Res
import steun.composeapp.generated.resources.merriweather_bold

class SosFindingScreen(
    private val message: String,
    private val quickTag: String?,
) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val sendSosUseCase = koinInject<SendSosUseCase>()
        val strings = LocalStrings.current
        var error by remember { mutableStateOf<String?>(null) }
        var noHelpers by remember { mutableStateOf(false) }
        var countdownSeconds by remember { mutableIntStateOf(5) }
        var sosSent by remember { mutableStateOf(false) }

        // Countdown timer — ticks every second, sends SOS when it hits 0
        LaunchedEffect(sosSent) {
            if (sosSent) return@LaunchedEffect
            while (countdownSeconds > 0) {
                kotlinx.coroutines.delay(1000L)
                countdownSeconds--
            }
            sosSent = true
        }

        // Send SOS once countdown completes (or user taps "Send now")
        LaunchedEffect(sosSent) {
            if (!sosSent) return@LaunchedEffect
            sendSosUseCase(message, quickTag)
                .onSuccess { response ->
                    if (response.helperCount == 0 || response.chatIds.isEmpty()) {
                        noHelpers = true
                    } else {
                        NavigationEvents.emitSwitchToChatsTab()
                        navigator.pop()
                    }
                }
                .onFailure {
                    error = it.message ?: "Failed to send SOS"
                }
        }

        // Pulsing heart animation
        val infiniteTransition = rememberInfiniteTransition(label = "heartbeat")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(600),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "heartScale",
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Close",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { navigator.pop() },
                )
                Spacer(modifier = Modifier.width(12.dp))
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
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Pulsing heart icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .scale(scale),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = SosColor,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (noHelpers) {
                // No helpers available state
                Text(
                    text = strings.sosNoHelpersTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = strings.sosNoHelpersMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { navigator.pop() },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = strings.sosGoBack,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            } else if (error != null) {
                // Error state
                Text(
                    text = error!!,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = strings.sosErrorMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (!sosSent) {
                // Countdown state — give user time to cancel
                Text(
                    text = strings.sosCountdownTitle.replace("%d", countdownSeconds.toString()),
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = strings.sosCountdownSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                // Connecting state — SOS has been sent
                Text(
                    text = strings.sosFindingTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = strings.sosFindingSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Buttons when actively searching or counting down
            if (!noHelpers && error == null) {
                Spacer(modifier = Modifier.weight(1f))

                // "Send now" button — only during countdown
                if (!sosSent) {
                    Button(
                        onClick = {
                            countdownSeconds = 0
                            sosSent = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Text(
                            text = strings.sosSendNow,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Cancel button
                Button(
                    onClick = { navigator.pop() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Text(
                        text = strings.sosCancelRequest,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            // Always show emergency notice at bottom for error/noHelpers states too
            if (noHelpers || error != null) {
                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = strings.sosEmergencyNotice,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    letterSpacing = 1.sp,
                    lineHeight = 16.sp,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

