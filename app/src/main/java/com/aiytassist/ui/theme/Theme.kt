package com.aiytassist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PurplePrimary = Color(0xFF7C4DFF)
val PurpleDark = Color(0xFF651FFF)
val SurfaceDark = Color(0xFF121212)
val SurfaceCard = Color(0xFF1E1E2E)
val AccentCyan = Color(0xFF00E5FF)
val AccentPink = Color(0xFFFF4081)
val TextSecondary = Color(0xB3FFFFFF)
val SurfaceOverlay = Color(0xCC1E1E2E)

private val DarkColorScheme = darkColorScheme(
    primary = PurplePrimary,
    secondary = AccentCyan,
    tertiary = AccentPink,
    background = SurfaceDark,
    surface = SurfaceCard,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    error = Color(0xFFCF6679),
    onError = Color.Black,
    surfaceVariant = Color(0xFF2A2A3E),
    onSurfaceVariant = TextSecondary
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = Color.White
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        color = Color.White,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        color = TextSecondary,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = TextSecondary
    )
)

@Composable
fun AIYouTubeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
