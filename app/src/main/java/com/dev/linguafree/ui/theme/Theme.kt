package com.dev.linguafree.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DuoDarkColorScheme = darkColorScheme(
    primary = DuoGreen,
    secondary = DuoBlue,
    tertiary = DuoGold,
    background = DuoDarkBg,
    surface = DuoDarkSurface,
    onPrimary = DuoTextWhite,
    onSecondary = DuoTextWhite,
    onBackground = DuoTextWhite,
    onSurface = DuoTextWhite
)

@Composable
fun LinguaFreeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DuoDarkColorScheme,
        typography = Typography,
        content = content
    )
}
