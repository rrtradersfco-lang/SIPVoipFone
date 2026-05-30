package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SecureDarkColorScheme = darkColorScheme(
    primary = CryptGreen,
    secondary = CryptCyan,
    tertiary = AlertOrange,
    background = ObsidianBackground,
    surface = CryptCardSurface,
    onPrimary = Color(0xFF060913),
    onSecondary = Color(0xFF060913),
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = WarningRed,
    outline = BorderColor
)

private val SecureLightColorScheme = lightColorScheme(
    primary = DarkEmerald,
    secondary = Color(0xFF00ACC1),
    tertiary = AlertOrange,
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    error = WarningRed,
    outline = Color(0xFFE2E8F0)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Force Light Theme as requested by the user
    dynamicColor: Boolean = false, // Use our branded security colors
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SecureDarkColorScheme else SecureLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
