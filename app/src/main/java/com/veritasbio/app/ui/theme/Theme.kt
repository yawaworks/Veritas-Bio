package com.veritasbio.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = NavyPrimary,
    secondary = TealSecondary,
    background = BackgroundLight,
    surface = SurfaceWhite,
    error = AlertRed,
    onPrimary = SurfaceWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

// Dark-mode surface tones defined inline to keep this file self-contained.
private val Color0F1720 = androidx.compose.ui.graphics.Color(0xFF0F1720)
private val Color18222E = androidx.compose.ui.graphics.Color(0xFF18222E)

private val DarkColors = darkColorScheme(
    primary = TealSecondary,
    secondary = NavyPrimary,
    background = Color0F1720,
    surface = Color18222E,
    error = AlertRed
)

@Composable
fun VeritasBioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = VeritasBioTypography,
        content = content
    )
}
