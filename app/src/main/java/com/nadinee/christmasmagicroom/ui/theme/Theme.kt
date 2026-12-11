package com.nadinee.christmasmagicroom.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val GoldGlow = Color(0xFFE5A93C)
val GoldBright = Color(0xFFFABC4D)
val SnowBlue = Color(0xFFCFE2F3)
val RubyBulb = Color(0xFFFF6B6B)

val DarkPrimary = Color(0xFFABCFB8)
val DarkOnPrimary = Color(0xFF163627)
val DarkSecondary = Color(0xFFFFB3AE)
val DarkOnSecondary = Color(0xFF68000C)
val DarkTertiary = Color(0xFFFABC4D)
val DarkOnTertiary = Color(0xFF432C00)

val DarkSurface = Color(0xFF1A110E)
val DarkSurfaceContainer = Color(0xFF271D1A)
val DarkSurfaceContainerHigh = Color(0xFF322824)
val DarkSurfaceBright = Color(0xFF423732)
val DarkOnSurface = Color(0xFFF1DFD8)
val DarkOnSurfaceVariant = Color(0xFFC1C8C2)
val DarkOutlineVariant = Color(0xFF424843)

private val RoomDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainerHigh,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outlineVariant = DarkOutlineVariant
)

private val RoomTypography = Typography(
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun ChristmasMagicRoomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoomDarkColorScheme,
        typography = RoomTypography,
        content = content
    )
}
