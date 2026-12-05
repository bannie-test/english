package dev.english.coach.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Dark = darkColorScheme(
    primary = Color(0xFF8CC8FF),
    onPrimary = Color(0xFF00325A),
    primaryContainer = Color(0xFF1F4E79),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = Color(0xFFF2A541),
    onSecondary = Color(0xFF3A2400),
    secondaryContainer = Color(0xFF5A3D10),
    onSecondaryContainer = Color(0xFFFFDDB3),
    background = Color(0xFF101418),
    surface = Color(0xFF101418),
    surfaceVariant = Color(0xFF1D252D),
    surfaceContainer = Color(0xFF182028),
)

private val Light = lightColorScheme(
    primary = Color(0xFF1F4E79),
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    secondary = Color(0xFF8A5A00),
    secondaryContainer = Color(0xFFFFDDB3),
)

@Composable
fun CoachTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
