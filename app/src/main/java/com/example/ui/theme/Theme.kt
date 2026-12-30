package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WaymarkLightColorScheme = lightColorScheme(
    primary = CompassAzure,
    onPrimary = Color.White,
    primaryContainer = CompassAzureContainer,
    onPrimaryContainer = OnCompassAzureContainer,
    secondary = TerracottaCoral,
    onSecondary = Color.White,
    secondaryContainer = TerracottaCoralContainer,
    onSecondaryContainer = OnTerracottaCoralContainer,
    tertiary = ForestEmerald,
    onTertiary = Color.White,
    tertiaryContainer = ForestEmeraldContainer,
    onTertiaryContainer = OnForestEmeraldContainer,
    background = ParchmentBackground,
    onBackground = SlateInk,
    surface = AlabasterSurface,
    onSurface = SlateInk,
    surfaceVariant = CardContainerHigh,
    onSurfaceVariant = SlateInkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CardContainerLow,
    surfaceContainer = AlabasterSurface,
    surfaceContainerHigh = CardContainerHigh,
    surfaceContainerHighest = CardContainerHighest,
    outline = OutlineMist,
    outlineVariant = OutlineMistSubtle,
    error = ErrorCrimson,
    onError = Color.White
)

private val WaymarkDarkColorScheme = darkColorScheme(
    primary = NightAzure,
    onPrimary = Color(0xFF04253B),
    primaryContainer = NightAzureContainer,
    onPrimaryContainer = Color(0xFFD0EAFA),
    secondary = NightCoral,
    onSecondary = Color(0xFF421509),
    secondaryContainer = NightCoralContainer,
    onSecondaryContainer = Color(0xFFFCDCD2),
    tertiary = NightEmerald,
    onTertiary = Color(0xFF082E20),
    tertiaryContainer = NightEmeraldContainer,
    onTertiaryContainer = Color(0xFFCDEEE2),
    background = NightCanvas,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightContainerHigh,
    onSurfaceVariant = NightInkMuted,
    surfaceContainerLowest = NightCanvas,
    surfaceContainerLow = NightContainerLow,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightContainerHigh,
    surfaceContainerHighest = NightContainerHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineSubtle,
    error = ErrorCrimsonDark,
    onError = Color(0xFF4D0A0A)
)

val WaymarkShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WaymarkTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) WaymarkDarkColorScheme else WaymarkLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = WaymarkShapes,
        content = content
    )
}
