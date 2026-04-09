package com.gamblechat.ui.screens.chat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gamblechat.ui.localization.LocalStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickReplyChips(
    onReplySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val quickReplies = listOf(
        strings.quickReply1,
        strings.quickReply2,
        strings.quickReply3,
        strings.quickReply4,
        strings.quickReply5,
    )

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        quickReplies.forEach { reply ->
            AssistChip(
                onClick = { onReplySelected(reply) },
                label = { Text(reply) },
            )
        }
    }
}
