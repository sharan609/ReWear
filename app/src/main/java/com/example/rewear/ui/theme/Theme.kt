package com.example.rewear.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ReWearColorScheme = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    secondary = Sage,
    onSecondary = Forest,
    tertiary = Orange,
    onTertiary = Color.White,
    background = Cream,
    onBackground = Dark,
    surface = Color.White,
    onSurface = Dark,
    error = DangerRed
)

@Composable
fun ReWearTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ReWearColorScheme,
        typography = Typography,
        content = content
    )
}
