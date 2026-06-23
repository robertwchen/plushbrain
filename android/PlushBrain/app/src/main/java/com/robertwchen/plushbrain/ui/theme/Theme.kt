package com.robertwchen.plushbrain.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PlushColors = darkColorScheme(
    primary = PlushSky,
    secondary = PlushPink,
    tertiary = PlushMint,
    background = PlushNight,
    surface = PlushDeep,
    onPrimary = PlushNight,
    onSecondary = PlushNight,
    onBackground = PlushCream,
    onSurface = PlushCream,
)

/** PlushBrain is always a cozy dark theme — easy on AMOLED and on the eyes. */
@Composable
fun PlushBrainTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PlushColors,
        typography = Typography(),
        content = content,
    )
}
