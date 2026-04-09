package com.gamblechat.ui.screens.sos

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.gamblechat.domain.usecase.SendSosUseCase
import com.gamblechat.ui.localization.LocalStrings
import com.gamblechat.ui.screens.chat.ChatScreen
import com.gamblechat.ui.theme.SosColor
import com.gamblechat.ui.theme.SurfaceContainerLow
import org.koin.compose.koinInject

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

        LaunchedEffect(Unit) {
            sendSosUseCase(message, quickTag)
                .onSuccess { response ->
                    if (response.helperCount == 0 || response.chatIds.isEmpty()) {
                        noHelpers = true
                    } else {
                        navigator.replace(
                            ChatScreen(
                                chatId = response.chatIds.first(),
                                chatType = "sos",
                                otherUsername = strings.chatPeerSupporter,
                                isSosSender = true,
                            ),
                        )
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
                .verticalScroll(rememberScrollState())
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
                    text = "GambleChat",
                    style = MaterialTheme.typography.titleMedium,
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
            } else {
                // Connecting state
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

            // Only show connecting content (quote, info cards, cancel) when actively searching
            if (!noHelpers && error == null) {
                Spacer(modifier = Modifier.height(32.dp))

                // Encouraging quote card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                        .padding(24.dp),
                ) {
                    Text(
                        text = strings.sosQuote,
                        style = MaterialTheme.typography.headlineSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 30.sp,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = strings.sosSanctuaryNote,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.5.sp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Info cards
                InfoCard(
                    icon = Icons.Outlined.Lock,
                    title = strings.sosSafeSpace,
                    description = strings.sosSafeSpaceDesc,
                )

                Spacer(modifier = Modifier.height(8.dp))

                InfoCard(
                    icon = Icons.Outlined.SupportAgent,
                    title = strings.sosExpertCare,
                    description = strings.sosExpertCareDesc,
                )

                Spacer(modifier = Modifier.height(8.dp))

                InfoCard(
                    icon = Icons.Outlined.Timer,
                    title = strings.sosSwiftAction,
                    description = strings.sosSwiftActionDesc,
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Emergency notice
                Text(
                    text = strings.sosEmergencyNotice,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    letterSpacing = 1.sp,
                    lineHeight = 16.sp,
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Cancel button
                Button(
                    onClick = { navigator.pop() },
                    modifier = Modifier.height(48.dp),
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

@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    description: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceContainerLow)
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
