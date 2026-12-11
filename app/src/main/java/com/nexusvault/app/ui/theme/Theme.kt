package com.nexusvault.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    background = Color(0xFF131418),
    surface = Color(0xFF1C1E24),
    primary = Color(0xFF6C8CFF),
    onPrimary = Color.White,
    onBackground = Color(0xFFECEEF2),
    onSurface = Color(0xFFECEEF2),
    error = Color(0xFFEF5A5A)
)

@Composable
fun NexusVaultTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
