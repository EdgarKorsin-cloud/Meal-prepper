package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BrandCyan,
    onPrimary = BrandNavyDark,
    primaryContainer = BrandNavy,
    onPrimaryContainer = Color.White,
    secondary = BrandMint,
    onSecondary = BrandNavyDark,
    secondaryContainer = BrandIndigo,
    onSecondaryContainer = Color.White,
    tertiary = BrandCyan,
    onTertiary = BrandNavyDark,
    background = BrandBackgroundDark,
    onBackground = Color(0xFFF1F5F9),
    surface = BrandSurfaceDark,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = BrandCardDark,
    onSurfaceVariant = Color(0xFFCBD5E1)
)

private val LightColorScheme = lightColorScheme(
    primary = BrandNavy,
    onPrimary = Color.White,
    primaryContainer = BrandNavyLight,
    onPrimaryContainer = Color.White,
    secondary = BrandIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6E4FF),
    onSecondaryContainer = BrandIndigo,
    tertiary = BrandMint,
    onTertiary = Color.White,
    background = BrandSand,
    onBackground = Color(0xFF1E293B),
    surface = Color.White,
    onSurface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFFE9E2DD),
    onSurfaceVariant = Color(0xFF475569)
)

@Composable
fun MealPrepperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
