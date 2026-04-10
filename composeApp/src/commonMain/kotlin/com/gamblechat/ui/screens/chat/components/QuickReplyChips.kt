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
    customTags: List<String>,
    onReplySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val defaultReplies = listOf(
        strings.quickReply1,
        strings.quickReply2,
        strings.quickReply3,
        strings.quickReply4,
        strings.quickReply5,
    )
    val allReplies = customTags + defaultReplies

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        allReplies.forEach { reply ->
            AssistChip(
                onClick = { onReplySelected(reply) },
                label = { Text(reply) },
            )
        }
    }
}
