package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SecondaryPurpleContainer,
    onPrimary = OnPrimaryPurpleContainer,
    primaryContainer = PrimaryPurple,
    onPrimaryContainer = Color.White,
    secondary = SecondaryPurpleContainer,
    onSecondary = OnPrimaryPurpleContainer,
    background = DarkBg,
    onBackground = DarkTextMain,
    surface = DarkSurface,
    onSurface = DarkTextMain,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkTextAlt,
    outline = OutlineColor,
    outlineVariant = OutlineVariantColor
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = Color.White,
    primaryContainer = PrimaryPurpleContainer,
    onPrimaryContainer = OnPrimaryPurpleContainer,
    secondary = OnPrimaryPurpleContainer,
    onSecondary = Color.White,
    secondaryContainer = SecondaryPurpleContainer,
    onSecondaryContainer = OnPrimaryPurpleContainer,
    background = LightBg,
    onBackground = LightTextMain,
    surface = LightBg,
    onSurface = LightTextMain,
    surfaceVariant = SurfaceVariantColor,
    onSurfaceVariant = LightTextAlt,
    outline = OutlineColor,
    outlineVariant = OutlineVariantColor
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to enforce the Clean Minimalism theme colors
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
