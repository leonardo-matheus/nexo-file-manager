package com.nexo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Indigo400,
    onPrimary = Slate950,
    primaryContainer = Indigo900,
    onPrimaryContainer = Indigo200,
    secondary = Teal400,
    onSecondary = Slate950,
    tertiary = Blue400,
    background = Slate950,
    onBackground = Slate200,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    error = Rose400,
    onError = Slate950,
    errorContainer = Rose950,
    onErrorContainer = Rose300,
    outline = Slate700,
    outlineVariant = Slate700,
)

private val LightColorScheme = lightColorScheme(
    primary = Indigo600,
    onPrimary = NexoWhite,
    primaryContainer = Indigo100,
    onPrimaryContainer = Indigo900,
    secondary = Teal600,
    onSecondary = NexoWhite,
    tertiary = Blue600,
    background = Slate50,
    onBackground = Slate900,
    surface = NexoWhite,
    onSurface = Slate900,
    surfaceVariant = Slate200,
    onSurfaceVariant = Slate600,
    error = Rose600,
    onError = NexoWhite,
    errorContainer = Rose100,
    onErrorContainer = Rose900,
    outline = Slate300,
    outlineVariant = Slate200,
)

@Composable
fun NexoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NexoTypography,
            shapes = NexoShapes,
            content = content
        )
    }
}
