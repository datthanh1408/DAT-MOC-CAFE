package com.example.datmoccoffee.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = EspressoBrown,
    onPrimary = SoftWhite,
    primaryContainer = WarmCream,
    onPrimaryContainer = EspressoBrown,
    secondary = ForestGreen,
    onSecondary = SoftWhite,
    secondaryContainer = Color(0xFFD9EBE3),
    onSecondaryContainer = ForestGreen,
    tertiary = CaramelGold,
    onTertiary = EspressoBrown,
    background = WarmCream,
    onBackground = EspressoBrown,
    surface = SoftWhite,
    onSurface = EspressoBrown,
    surfaceVariant = Color(0xFFEDE4D4),
    onSurfaceVariant = EspressoLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CaramelGold,
    onPrimary = EspressoBrown,
    primaryContainer = EspressoLight,
    onPrimaryContainer = WarmCream,
    secondary = Color(0xFFA5DEC2),
    secondaryContainer = Color(0xFF284B3E),
    onSecondaryContainer = Color(0xFFD9F6E6),
    onSecondary = DarkBackground,
    tertiary = CaramelGoldLight,
    background = DarkBackground,
    onBackground = DarkCreamText,
    surface = DarkSurface,
    onSurface = DarkCreamText,
    surfaceVariant = Color(0xFF362922),
    onSurfaceVariant = CaramelGoldLight
)

@Composable
fun DatMocCoffeeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = DatMocTypography,
        content = content
    )
}