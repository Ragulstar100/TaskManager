package com.manway.taskmine.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    /* Other default colors to override.
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
    */
)

@Composable
fun TaskMineTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
