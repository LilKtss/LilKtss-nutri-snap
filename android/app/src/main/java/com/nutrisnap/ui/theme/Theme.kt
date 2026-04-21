package com.nutrisnap.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Teal500 = Color(0xFF0F766E)
private val Teal700 = Color(0xFF115E59)
private val Teal100 = Color(0xFFCCFBF1)

private val LightColors = lightColorScheme(
    primary = Teal500,
    onPrimary = Color.White,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal700,
    secondary = Teal700,
)

private val DarkColors = darkColorScheme(
    primary = Teal500,
    onPrimary = Color.White,
    primaryContainer = Teal700,
    onPrimaryContainer = Color.White,
    secondary = Teal100,
)

@Composable
fun NutriSnapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
