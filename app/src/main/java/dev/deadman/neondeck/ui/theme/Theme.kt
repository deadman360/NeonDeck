package dev.deadman.neondeck.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NeonNoirColorScheme = darkColorScheme(
    primary = NeonPrimary,
    onPrimary = NeonOnPrimary,
    primaryContainer = NeonPrimaryContainer,
    onPrimaryContainer = NeonOnPrimaryContainer,
    secondary = NeonSecondary,
    onSecondary = NeonOnSecondary,
    secondaryContainer = NeonSecondaryContainer,
    onSecondaryContainer = NeonOnSecondaryContainer,
    background = NeonBackground,
    onBackground = NeonOnBackground,
    surface = NeonSurface,
    onSurface = NeonOnSurface,
    surfaceVariant = NeonSurfaceContainer,
    onSurfaceVariant = NeonOnSurfaceVariant,
    outline = NeonOutline,
    outlineVariant = NeonOutlineVariant,
    error = NeonError,
    onError = NeonOnError
)

private val NeonLightColorScheme = lightColorScheme(
    primary = Color(0xFF5E00F5),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF00B3B3),
    onPrimaryContainer = Color(0xFF002020),
    secondary = Color(0xFFE60067),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE3EE),
    onSecondaryContainer = Color(0xFF3D001B),
    background = Color(0xFFF6F5F9),
    onBackground = Color(0xFF190C2D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF190C2D),
    surfaceVariant = Color(0xFFEEEAF4),
    onSurfaceVariant = Color(0xFF5D5768),
    outline = Color(0xFFB0A8BE),
    outlineVariant = Color(0xFFE5DEEE),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun NeonDeckTheme(
    themeMode: Int = 1, // 0 = Light, 1 = Dark, 2 = System
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        0 -> false
        1 -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) NeonNoirColorScheme else NeonLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}