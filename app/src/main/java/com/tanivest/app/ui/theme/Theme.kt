package com.tanivest.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TanivestColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = White,
    primaryContainer = GreenSurface,
    onPrimaryContainer = GreenPrimary,
    secondary = GreenSecondary,
    onSecondary = White,
    secondaryContainer = GreenMint,
    onSecondaryContainer = GreenPrimary,
    background = OffWhite,
    onBackground = TextPrimary,
    surface = CardBackground,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = White,
    outline = DividerColor
)

@Composable
fun TanivestTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TanivestColorScheme,
        typography = TanivestTypography,
        content = content
    )
}
