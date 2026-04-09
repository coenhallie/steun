package com.gamblechat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamblechat.ui.localization.LocalStrings

@Composable
fun SosButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.tertiary)
            .clickable(onClick = onClick)
            .padding(20.dp),
    ) {
        Text(
            text = "\u2731",
            fontSize = 28.sp,
            color = MaterialTheme.colorScheme.onTertiary,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = strings.sosSupport,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onTertiary,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = strings.sosImmediateIntervention,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.8f),
            letterSpacing = 1.5.sp,
        )
    }
}
