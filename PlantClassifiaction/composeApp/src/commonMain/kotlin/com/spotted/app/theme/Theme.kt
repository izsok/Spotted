package com.spotted.app.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Spotted palette: pastel sage / mint with deep forest text. */
object SpottedColors {
    val Background = Color(0xFFF4F8F5)
    val BackgroundAlt = Color(0xFFEBF3ED)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceTint = Color(0xFFE1EDE4)
    val Primary = Color(0xFF7FB08E)
    val PrimaryDeep = Color(0xFF689F7A)
    val PrimarySoft = Color(0xFFCFE3D5)
    val TextPrimary = Color(0xFF1E2D24)
    val TextSecondary = Color(0xFF5A6E61)
    val Border = Color(0xFFD9E6DD)
    val Warning = Color(0xFFD9A76A)
    val WarningSoft = Color(0xFFF7EBDA)
    val Danger = Color(0xFFC9776B)
    val DangerSoft = Color(0xFFF6E1DD)
}

private val colorScheme = lightColorScheme(
    primary = SpottedColors.PrimaryDeep,
    onPrimary = Color.White,
    primaryContainer = SpottedColors.SurfaceTint,
    onPrimaryContainer = SpottedColors.TextPrimary,
    background = SpottedColors.Background,
    onBackground = SpottedColors.TextPrimary,
    surface = SpottedColors.Surface,
    onSurface = SpottedColors.TextPrimary,
    onSurfaceVariant = SpottedColors.TextSecondary,
    outline = SpottedColors.Border,
)

private val typography = Typography(
    headlineLarge = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp),
)

private val shapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun SpottedTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = shapes,
        content = content,
    )
}
