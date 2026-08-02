package com.example.medinfo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Role mapping used across the app:
 *
 *  - `primary`   — MedInfo blue, headers and drug names
 *  - `secondary` — MedInfo green, search affordances
 *  - `tertiary`  — amber, safety warnings (Material 3 has no dedicated "warning" role)
 *  - `error`     — red, serious adverse reactions
 */
private val LightColors = lightColorScheme(
    primary = MedBlue40,
    onPrimary = Color.White,
    primaryContainer = MedBlueContainerLight,
    onPrimaryContainer = OnMedBlueContainerLight,

    secondary = MedGreen40,
    onSecondary = Color.White,
    secondaryContainer = MedGreenContainerLight,
    onSecondaryContainer = OnMedGreenContainerLight,

    tertiary = Amber40,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,

    error = Red40,
    onError = Color.White,
    errorContainer = RedContainerLight,
    onErrorContainer = OnRedContainerLight,

    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
)

private val DarkColors = darkColorScheme(
    primary = MedBlue80,
    onPrimary = Color(0xFF002D6E),
    primaryContainer = MedBlueContainerDark,
    onPrimaryContainer = OnMedBlueContainerDark,

    secondary = MedGreen80,
    onSecondary = Color(0xFF163800),
    secondaryContainer = MedGreenContainerDark,
    onSecondaryContainer = OnMedGreenContainerDark,

    tertiary = Amber80,
    onTertiary = Color(0xFF412D00),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,

    error = Red80,
    onError = Color(0xFF601410),
    errorContainer = RedContainerDark,
    onErrorContainer = OnRedContainerDark,

    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
)

/**
 * Dynamic colour is deliberately off. It was previously on by default, which meant that on
 * Android 12+ the wallpaper palette replaced the MedInfo scheme entirely — invisible before only
 * because the screens hardcoded their own colours and ignored the theme.
 */
@Composable
fun MedInfoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
