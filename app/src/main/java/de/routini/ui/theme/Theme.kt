package de.routini.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Feste Farben mit hohem Kontrast (bewusst keine dynamischen Systemfarben).
private val LightColors = lightColorScheme(
    primary = Color(0xFF1B5E20),
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFC8E6C9),
    onSecondaryContainer = Color(0xFF0B2E0F),
    background = Color.White,
    onBackground = Color(0xFF111111),
    surface = Color.White,
    onSurface = Color(0xFF111111),
    onSurfaceVariant = Color(0xFF333333),
    surfaceContainerHigh = Color(0xFFECECEC),
    surfaceContainerLow = Color(0xFFF7F7F7),
    outline = Color(0xFF444444),
    outlineVariant = Color(0xFFBDBDBD),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD694),
    onPrimary = Color.Black,
    secondaryContainer = Color(0xFF2E5E32),
    onSecondaryContainer = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFE0E0E0),
    surfaceContainerHigh = Color(0xFF262626),
    surfaceContainerLow = Color(0xFF141414),
    outline = Color(0xFFCCCCCC),
    outlineVariant = Color(0xFF5A5A5A),
)

@Composable
fun RoutiniTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
