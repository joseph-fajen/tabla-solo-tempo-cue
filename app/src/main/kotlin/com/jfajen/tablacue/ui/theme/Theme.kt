package com.jfajen.tablacue.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Saffron,
    onPrimary = Background,
    surface = BackgroundRaised,
    onSurface = Skin,
    secondary = Oxblood,
    onSecondary = Skin,
    background = Background,
    onBackground = Skin
)

/**
 * TablaCue theme - always dark for stage visibility.
 */
@Composable
fun TablaCueTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
