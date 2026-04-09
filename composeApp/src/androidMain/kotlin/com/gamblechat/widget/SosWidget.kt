package com.gamblechat.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.gamblechat.MainActivity

class SosWidget : GlanceAppWidget() {

    companion object {
        private val SMALL = DpSize(180.dp, 60.dp)
        private val MEDIUM = DpSize(250.dp, 100.dp)
        private val LARGE = DpSize(300.dp, 200.dp)
    }

    override val sizeMode = SizeMode.Responsive(
        setOf(SMALL, MEDIUM, LARGE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val size = LocalSize.current
            val isWide = size.width >= 250.dp
            val isTall = size.height >= 120.dp

            val starFontSize = when {
                isWide && isTall -> 40.sp
                isWide || isTall -> 34.sp
                else -> 28.sp
            }
            val titleFontSize = when {
                isWide && isTall -> 26.sp
                isWide || isTall -> 22.sp
                else -> 18.sp
            }
            val subtitleFontSize = when {
                isWide && isTall -> 14.sp
                isWide || isTall -> 12.sp
                else -> 10.sp
            }
            val contentPadding = when {
                isWide && isTall -> 20.dp
                isWide || isTall -> 16.dp
                else -> 12.dp
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_SOS, true)
            }

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(16.dp)
                    .background(Color(0xFF8F4C35))
                    .clickable(actionStartActivity(intent))
                    .padding(contentPadding),
                horizontalAlignment = Alignment.Start,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = "\u2731",
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = starFontSize,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = "SOS Support",
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Normal,
                    ),
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = "IMMEDIATE INTERVENTION",
                    style = TextStyle(
                        color = ColorProvider(Color.White.copy(alpha = 0.8f)),
                        fontSize = subtitleFontSize,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }
    }
}
