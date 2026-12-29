package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class AirCallExtendedColors(
    val onlineGreen: Color,
    val offlineGray: Color,
    val incomingBubble: Color,
    val searchPillBg: Color,
    val iconButtonBg: Color,
    val divider: Color,
    val readCheckBlue: Color,
    val deliveredGray: Color,
    val missedRed: Color,
    val noteBubbleBg: Color,
    val storyAccentStart: Color,
    val storyAccentEnd: Color
)

private val LightExtendedColors = AirCallExtendedColors(
    onlineGreen = ActiveGreen,
    offlineGray = OfflineGray,
    incomingBubble = LightBubbleIncoming,
    searchPillBg = LightSurfaceVariant,
    iconButtonBg = LightIconBg,
    divider = LightDivider,
    readCheckBlue = SeenBlue,
    deliveredGray = DeliveredGray,
    missedRed = MissedRed,
    noteBubbleBg = Color(0xFFFFFFFF),
    storyAccentStart = MessengerSky,
    storyAccentEnd = MessengerViolet
)

private val DarkExtendedColors = AirCallExtendedColors(
    onlineGreen = ActiveGreen,
    offlineGray = Color(0xFF6B7280),
    incomingBubble = DarkBubbleIncoming,
    searchPillBg = DarkSurfaceVariant,
    iconButtonBg = DarkIconBg,
    divider = DarkDivider,
    readCheckBlue = Color(0xFF339DFF),
    deliveredGray = Color(0xFF8B949E),
    missedRed = Color(0xFFFF453A),
    noteBubbleBg = Color(0xFF2B2C30),
    storyAccentStart = MessengerSky,
    storyAccentEnd = MessengerRose
)

val LocalAirCallColors = staticCompositionLocalOf { LightExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = MessengerBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2E52),
    onPrimaryContainer = Color(0xFFB3DAFF),
    secondary = MessengerViolet,
    onSecondary = Color.White,
    tertiary = MessengerRose,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outlineVariant = DarkDivider
)

private val LightColorScheme = lightColorScheme(
    primary = MessengerBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F2FF),
    onPrimaryContainer = Color(0xFF0051A8),
    secondary = MessengerViolet,
    onSecondary = Color.White,
    tertiary = MessengerRose,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outlineVariant = LightDivider
)

private val AirCallShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AirCallTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalAirCallColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AirCallShapes,
            content = content
        )
    }
}

object AirCallTokens {
    val colors: AirCallExtendedColors
        @Composable get() = LocalAirCallColors.current
}
