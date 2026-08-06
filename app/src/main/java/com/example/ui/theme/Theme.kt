package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = WoodGoldPrimary,
    onPrimary = Color.Black,
    primaryContainer = AmberWood40,
    onPrimaryContainer = AmberWood80,
    secondary = CncAccent,
    onSecondary = Color.Black,
    background = DarkBackground,
    onBackground = Color(0xFFF3EBE1),
    surface = DarkSurface,
    onSurface = Color(0xFFF3EBE1),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFD3C5B7),
    outline = CardBorder
)

private val LightColorScheme = lightColorScheme(
    primary = WoodGoldPrimary,
    onPrimary = Color.White,
    primaryContainer = AmberWood80,
    onPrimaryContainer = Color(0xFF331B00),
    secondary = CncAccent,
    onSecondary = Color.White,
    background = Color(0xFFFDFBF7),
    onBackground = Color(0xFF1E1813),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E1813),
    surfaceVariant = Color(0xFFF4EDE4),
    onSurfaceVariant = Color(0xFF524438),
    outline = Color(0xFFE2D6C8)
)

@Composable
fun MdfMasterTheme(
    darkTheme: Boolean = true, // Default to rich Dark Craft Theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

