package com.trainingtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Orange (default): brighter orange for main page
private val BrandOrange = Color(0xFFFFA23A)
private val BrandOrangeLight = Color(0xFFFFB74D)
private val BrandBlue = Color(0xFF6EC4E8)

private fun lightOrange() = lightColorScheme(
    primary = BrandOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4CC),
    onPrimaryContainer = Color(0xFFC75A00),
    secondary = BrandBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB3E5FC),
    onSecondaryContainer = Color(0xFF01579B),
    tertiary = Color(0xFF81D4FA),
    onTertiary = Color(0xFF004D40),
    surface = Color(0xFFFDF8F5),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFF5EDE6),
    onSurfaceVariant = Color(0xFF52453A),
    outline = Color(0xFF84776A),
    outlineVariant = Color(0xFFD8C8BC),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private fun darkOrange() = darkColorScheme(
    primary = BrandOrangeLight,
    onPrimary = Color(0xFF3D2600),
    primaryContainer = Color(0xFF8B4E00),
    onPrimaryContainer = Color(0xFFFFE4CC),
    secondary = BrandBlue,
    onSecondary = Color(0xFF003546),
    secondaryContainer = Color(0xFF004D63),
    onSecondaryContainer = Color(0xFFB3E5FC),
    tertiary = Color(0xFF81D4FA),
    onTertiary = Color(0xFF003640),
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF2D2520),
    onSurfaceVariant = Color(0xFFD8C8BC),
    outline = Color(0xFFA09287),
    outlineVariant = Color(0xFF52453A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

// Blue style: teal/cyan (#00B0BA)
private fun lightBlue() = lightColorScheme(
    primary = Color(0xFF00B0BA),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2EBF2),
    onPrimaryContainer = Color(0xFF005F64),
    secondary = Color(0xFF00ACC1),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2EBF2),
    onSecondaryContainer = Color(0xFF006064),
    tertiary = Color(0xFF4DD0E1),
    onTertiary = Color(0xFF004D40),
    surface = Color(0xFFF5FAFB),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE0F7FA),
    onSurfaceVariant = Color(0xFF37474F),
    outline = Color(0xFF607D8B),
    outlineVariant = Color(0xFFB0BEC5),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private fun darkBlue() = darkColorScheme(
    primary = Color(0xFF5CD5DD),
    onPrimary = Color(0xFF00373A),
    primaryContainer = Color(0xFF004F54),
    onPrimaryContainer = Color(0xFFB2EBF2),
    secondary = Color(0xFF4DD0E1),
    onSecondary = Color(0xFF003640),
    secondaryContainer = Color(0xFF004D63),
    onSecondaryContainer = Color(0xFFB2EBF2),
    tertiary = Color(0xFF81D4FA),
    onTertiary = Color(0xFF003640),
    surface = Color(0xFF0D1117),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF1E2A36),
    onSurfaceVariant = Color(0xFFB0BEC5),
    outline = Color(0xFF78909C),
    outlineVariant = Color(0xFF37474F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

// Green style: mint/teal-green (#00CDAC)
private fun lightGreen() = lightColorScheme(
    primary = Color(0xFF00CDAC),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2F5E6),
    onPrimaryContainer = Color(0xFF005B4B),
    secondary = Color(0xFF00BFA5),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFA7F3E8),
    onSecondaryContainer = Color(0xFF004D40),
    tertiary = Color(0xFF64FFDA),
    onTertiary = Color(0xFF004D40),
    surface = Color(0xFFF5FAF9),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE0F2F1),
    onSurfaceVariant = Color(0xFF37474F),
    outline = Color(0xFF607D8B),
    outlineVariant = Color(0xFFB2DFDB),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private fun darkGreen() = darkColorScheme(
    primary = Color(0xFF5CECD8),
    onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF005B4B),
    onPrimaryContainer = Color(0xFFB2F5E6),
    secondary = Color(0xFF64FFDA),
    onSecondary = Color(0xFF00382F),
    secondaryContainer = Color(0xFF004D40),
    onSecondaryContainer = Color(0xFFA7F3E8),
    tertiary = Color(0xFFA7F3E8),
    onTertiary = Color(0xFF003640),
    surface = Color(0xFF0D1210),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF1E2E2B),
    onSurfaceVariant = Color(0xFFB2DFDB),
    outline = Color(0xFF5CECD8),
    outlineVariant = Color(0xFF004D40),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun TrainingTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    stylePref: String = "blue",
    content: @Composable () -> Unit
) {
    val colorScheme = when (stylePref) {
        "blue" -> if (darkTheme) darkBlue() else lightBlue()
        "green" -> if (darkTheme) darkGreen() else lightGreen()
        "orange" -> if (darkTheme) darkOrange() else lightOrange()
        else -> if (darkTheme) darkBlue() else lightBlue()
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
