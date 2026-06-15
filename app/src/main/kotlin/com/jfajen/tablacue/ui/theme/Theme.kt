package com.jfajen.tablacue.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimary,
    surface = SurfaceDark,
    onSurface = OnSurface,
    secondary = Accent,
    onSecondary = OnPrimary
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
