package com.ternakku.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ForestGreen = Color(0xFF1B5E20)
val LeafGreen = Color(0xFF2E7D32)
val SoftMint = Color(0xFFE8F5E9)
val WarmAmber = Color(0xFFD97706)
val SoftAmber = Color(0xFFFEF3C7)
val CreamBackground = Color(0xFFF5F7F4)
val CardSurface = Color(0xFFFFFFFF)
val SlateText = Color(0xFF1F2937)
val MutedText = Color(0xFF6B7280)
val DangerRed = Color(0xFFC62828)
val SoftRed = Color(0xFFFFEBEE)
val BorderGray = Color(0xFFE5E7EB)

private val TernakColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = SoftMint,
    onPrimaryContainer = ForestGreen,
    secondary = WarmAmber,
    onSecondary = Color.White,
    secondaryContainer = SoftAmber,
    onSecondaryContainer = Color(0xFF78350F),
    background = CreamBackground,
    onBackground = SlateText,
    surface = CardSurface,
    onSurface = SlateText,
    surfaceVariant = Color(0xFFEEF2EC),
    onSurfaceVariant = MutedText,
    error = DangerRed,
    onError = Color.White,
    errorContainer = SoftRed,
    onErrorContainer = DangerRed,
    outline = BorderGray
)

private val TernakTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        color = SlateText
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        color = SlateText
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = SlateText
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = SlateText
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun TernakKUTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TernakColorScheme,
        typography = TernakTypography,
        content = content
    )
}
