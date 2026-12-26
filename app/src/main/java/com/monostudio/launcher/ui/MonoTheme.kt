package com.monostudio.launcher.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MonoColorScheme = darkColorScheme(
    primary = Color(0xFFF1F1F1),
    onPrimary = Color(0xFF101010),
    secondary = Color(0xFFBDBDBD),
    onSecondary = Color(0xFF111111),
    background = Color(0xFF080808),
    onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF141414),
    onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF202020),
    onSurfaceVariant = Color(0xFFCDCDCD),
    outline = Color(0xFF454545)
)

@Composable
fun MonoStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MonoColorScheme,
        content = content
    )
}
