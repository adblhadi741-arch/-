package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FrostedGlassColorScheme = darkColorScheme(
    primary = Indigo400,
    onPrimary = Color.White,
    secondary = Fuchsia500,
    onSecondary = Color.White,
    background = Slate950,
    onBackground = Color.White,
    surface = GlassWhite10,
    onSurface = Color.White,
    surfaceVariant = Slate900,
    onSurfaceVariant = Slate300
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FrostedGlassColorScheme,
        typography = Typography,
        content = content
    )
}
