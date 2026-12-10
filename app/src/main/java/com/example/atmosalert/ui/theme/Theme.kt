package com.example.atmosalert.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AtmosDarkColorScheme = darkColorScheme(
    primary = AtmosTealPrimary,
    onPrimary = PureWhite,
    primaryContainer = AtmosTealDark,
    onPrimaryContainer = PureWhite,
    secondary = AtmosAccentAmber,
    onSecondary = AtmosTealDeepest,
    background = AtmosTealDark,
    onBackground = PureWhite,
    surface = AtmosTealDeepest,
    onSurface = PureWhite
)

private val AtmosLightColorScheme = lightColorScheme(
    primary = AtmosTealPrimary,
    onPrimary = PureWhite,
    primaryContainer = SurfaceMuted,
    onPrimaryContainer = AtmosTealDark,
    secondary = AtmosAccentAmber,
    onSecondary = TextDark,
    background = SurfaceLight,
    onBackground = TextDark,
    surface = PureWhite,
    onSurface = TextDark
)

@Composable
fun AtmosAlertTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AtmosDarkColorScheme else AtmosLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AtmosTypography,
        content = content
    )
}