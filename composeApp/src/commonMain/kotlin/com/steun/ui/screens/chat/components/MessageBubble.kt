package com.steun.ui.screens.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.unit.dp
import com.steun.data.model.Message
import com.steun.ui.localization.LocalStrings
import com.steun.ui.theme.SurfaceContainerLow
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun MessageBubble(
    message: Message,
    isOwnMessage: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isOwnMessage) Alignment.End else Alignment.Start,
    ) {
        if (message.messageType == "phone_contact") {
            PhoneContactCard(
                phoneNumber = message.content,
                isOwnMessage = isOwnMessage,
            )
        } else {
            TextMessageBubble(
                content = message.content,
                isOwnMessage = isOwnMessage,
            )
        }

        // Timestamp + read receipt
        message.createdAt?.let { instant ->
            val strings = LocalStrings.current
            val localTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
            val timeStr = "${localTime.hour.toString().padStart(2, '0')}:${localTime.minute.toString().padStart(2, '0')}"

            val readStatus = if (isOwnMessage) {
                if (message.readAt != null) strings.bubbleRead
                else if (message.id != null) strings.bubbleDelivered
                else null
            } else null

            val displayText = if (readStatus != null) "$timeStr · $readStatus" else timeStr

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = displayText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
        }
    }
}

private val phoneRegex = Regex(
    """(\+?\d[\d\s\-().]{6,}\d)"""
)

@Composable
private fun TextMessageBubble(
    content: String,
    isOwnMessage: Boolean,
) {
    val uriHandler = LocalUriHandler.current
    val textColor = if (isOwnMessage)
        MaterialTheme.colorScheme.onPrimary
    else
        MaterialTheme.colorScheme.onSurface
    val linkColor = if (isOwnMessage)
        MaterialTheme.colorScheme.onPrimary
    else
        MaterialTheme.colorScheme.primary
    val style = MaterialTheme.typography.bodyLarge

    val annotatedText = remember(content, linkColor) {
        buildAnnotatedString {
            val matches = phoneRegex.findAll(content).toList()
            var lastIndex = 0
            for (match in matches) {
                append(content.substring(lastIndex, match.range.first))
                val phone = match.value
                pushStringAnnotation(tag = "phone", annotation = phone)
                withStyle(SpanStyle(textDecoration = TextDecoration.Underline, color = linkColor)) {
                    append(phone)
                }
                pop()
                lastIndex = match.range.last + 1
            }
            if (lastIndex < content.length) {
                append(content.substring(lastIndex))
            }
        }
    }

    Box(
        modifier = Modifier
            .widthIn(max = 300.dp)
            .clip(
                RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isOwnMessage) 20.dp else 4.dp,
                    bottomEnd = if (isOwnMessage) 4.dp else 20.dp,
                )
            )
            .background(
                if (isOwnMessage)
                    MaterialTheme.colorScheme.primary
                else
                    SurfaceContainerLow
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        ClickableText(
            text = annotatedText,
            style = style.copy(color = textColor),
            onClick = { offset ->
                annotatedText.getStringAnnotations(tag = "phone", start = offset, end = offset)
                    .firstOrNull()?.let { annotation ->
                        val cleaned = annotation.item.filter { it.isDigit() || it == '+' }
                        uriHandler.openUri("tel:$cleaned")
                    }
            },
        )
    }
}

@Composable
private fun PhoneContactCard(
    phoneNumber: String,
    isOwnMessage: Boolean,
) {
    val uriHandler = LocalUriHandler.current
    val bgColor = if (isOwnMessage)
        MaterialTheme.colorScheme.primaryContainer
    else
        SurfaceContainerLow
    val contentColor = if (isOwnMessage)
        MaterialTheme.colorScheme.onPrimaryContainer
    else
        MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable {
                val cleaned = phoneNumber.filter { it.isDigit() || it == '+' }
                uriHandler.openUri("tel:$cleaned")
            }
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.Phone,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = LocalStrings.current.bubblePhoneNumber,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.6f),
                )
                Text(
                    text = phoneNumber,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = contentColor,
                )
                Text(
                    text = LocalStrings.current.bubbleTapToCall,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.4f),
                )
            }
        }
    }
}
