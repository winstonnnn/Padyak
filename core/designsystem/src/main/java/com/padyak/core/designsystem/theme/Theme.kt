package com.padyak.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PadyakColorScheme = lightColorScheme(
    primary = PadyakColors.Emerald,
    onPrimary = PadyakColors.Surface,
    primaryContainer = PadyakColors.MintTint,
    onPrimaryContainer = PadyakColors.EmeraldDeep,
    secondary = PadyakColors.Forest,
    onSecondary = PadyakColors.Surface,
    background = PadyakColors.Background,
    onBackground = PadyakColors.Ink,
    surface = PadyakColors.Surface,
    onSurface = PadyakColors.Ink,
    onSurfaceVariant = PadyakColors.TextSecondary,
    outline = PadyakColors.Border,
    error = PadyakColors.SosRed,
)

@Composable
fun PadyakTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PadyakColorScheme,
        typography = PadyakTypography,
        content = content,
    )
}
