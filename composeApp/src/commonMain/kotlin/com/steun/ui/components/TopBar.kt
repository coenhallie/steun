package com.steun.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import steun.composeapp.generated.resources.Res
import steun.composeapp.generated.resources.merriweather_bold

@Composable
fun SteunTopBar(
    avatarUrl: String?,
    nickname: String?,
) {
    val merriweatherFamily = FontFamily(
        Font(Res.font.merriweather_bold, FontWeight.Bold),
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Steun",
            fontFamily = merriweatherFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = (-0.3).sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        AvatarImage(
            avatarUrl = avatarUrl,
            nickname = nickname,
            size = 36.dp,
        )
    }
}
