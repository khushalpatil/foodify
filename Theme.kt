package com.foodify.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = FoodifyOrange,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = FoodifyGreen,
    background = FoodifyCream,
    surface = FoodifyCream,
    onBackground = FoodifyCharcoal,
    onSurface = FoodifyCharcoal
)

private val DarkColors = darkColorScheme(
    primary = FoodifyOrange,
    secondary = FoodifyGreen
)

@Composable
fun FoodifyTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (useDarkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = FoodifyTypography,
        content = content
    )
}
