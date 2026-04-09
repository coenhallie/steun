package com.gamblechat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@Composable
fun AvatarImage(
    avatarUrl: String?,
    nickname: String?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val cornerRadius = if (size >= 44.dp) 16.dp else 12.dp
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                if (avatarUrl != null) MaterialTheme.colorScheme.surfaceContainerLow
                else MaterialTheme.colorScheme.primaryContainer
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            avatarUrl != null -> {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(size).clip(shape),
                )
            }
            !nickname.isNullOrEmpty() -> {
                val initial = nickname.first().uppercase()
                val fontSize = when {
                    size >= 100.dp -> 40.sp
                    size >= 44.dp -> 20.sp
                    else -> 14.sp
                }
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = fontSize,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            else -> {
                val iconSize = when {
                    size >= 100.dp -> 64.dp
                    size >= 44.dp -> 24.dp
                    else -> 16.dp
                }
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )
            }
        }
    }
}
