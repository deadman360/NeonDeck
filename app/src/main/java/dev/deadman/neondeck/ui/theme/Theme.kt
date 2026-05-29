package dev.deadman.neondeck.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val NeonNoirColorScheme = darkColorScheme(
    primary = NeonPrimary,
    onPrimary = NeonOnPrimary,
    secondary = NeonSurfaceVariant,
    onSecondary = NeonTextPrimary,
    tertiary = NeonTextSecondary,
    background = NeonBackground,
    onBackground = NeonTextPrimary,
    surface = NeonSurface,
    onSurface = NeonTextPrimary,
    surfaceVariant = NeonSurfaceVariant,
    onSurfaceVariant = NeonTextSecondary,
    error = NeonError,
    onError = NeonBackground
)

@Composable
fun NeonDeckTheme(
    darkTheme: Boolean = true,
    // Dynamic color is disabled to enforce the brand aesthetic
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeonNoirColorScheme,
        typography = Typography,
        content = content
    )
}