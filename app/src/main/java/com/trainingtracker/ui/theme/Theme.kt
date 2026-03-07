package com.trainingtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF37474F),
    onPrimary = Color.White,
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    outline = Color(0xFF74777C),
    primaryContainer = Color(0xFFE8E8E8),
    onPrimaryContainer = Color(0xFF37474F)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF90A4AE),
    onPrimary = Color(0xFF1C1B1F),
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),
    outline = Color(0xFF8E8E93),
    primaryContainer = Color(0xFF2D2D2D),
    onPrimaryContainer = Color(0xFFE6E1E5)
)

@Composable
fun TrainingTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
