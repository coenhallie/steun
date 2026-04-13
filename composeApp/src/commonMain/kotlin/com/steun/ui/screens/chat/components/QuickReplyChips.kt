package com.steun.ui.screens.chat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickReplyChips(
    customTags: List<String>,
    onReplySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (customTags.isEmpty()) return

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        customTags.forEach { reply ->
            AssistChip(
                onClick = { onReplySelected(reply) },
                label = { Text(reply) },
            )
        }
    }
}
