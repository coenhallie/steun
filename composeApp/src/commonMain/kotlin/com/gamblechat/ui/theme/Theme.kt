package com.gamblechat.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gamblechat.composeapp.generated.resources.Res
import gamblechat.composeapp.generated.resources.manrope_light
import gamblechat.composeapp.generated.resources.manrope_medium
import gamblechat.composeapp.generated.resources.manrope_regular
import org.jetbrains.compose.resources.Font

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = SosColor,
    onTertiary = OnSos,
    tertiaryContainer = SosContainer,
    onTertiaryContainer = OnSosContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariantColor,
    onSurfaceVariant = OnSurfaceVariantColor,
    outline = OutlineColor,
    outlineVariant = OutlineVariantColor,
    error = Error,
    onError = OnError,
)

// Structured softness — architectural but approachable
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun GambleChatTheme(
    content: @Composable () -> Unit,
) {
    val manropeFamily = FontFamily(
        Font(Res.font.manrope_light, FontWeight.Light),
        Font(Res.font.manrope_regular, FontWeight.Normal),
        Font(Res.font.manrope_medium, FontWeight.Medium),
    )

    val appTypography = Typography(
        displayLarge = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Light,
            fontSize = 56.sp,
            letterSpacing = (-0.02).sp,
        ),
        displayMedium = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Light,
            fontSize = 44.sp,
            letterSpacing = (-0.02).sp,
        ),
        displaySmall = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Light,
            fontSize = 36.sp,
            letterSpacing = (-0.01).sp,
        ),
        headlineLarge = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Light,
            fontSize = 32.sp,
            letterSpacing = (-0.01).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Light,
            fontSize = 28.sp,
            letterSpacing = (-0.01).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 22.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 22.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
        ),
        titleSmall = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            letterSpacing = 0.01.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            letterSpacing = 0.05.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            letterSpacing = 0.5.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = manropeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
        ),
    )

    MaterialTheme(
        colorScheme = LightColorScheme,
        shapes = AppShapes,
        typography = appTypography,
        content = content,
    )
}
