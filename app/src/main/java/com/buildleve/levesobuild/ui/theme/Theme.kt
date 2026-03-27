package com.buildleve.levesobuild.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary              = Navy800,
    onPrimary            = SurfaceLight,
    primaryContainer     = Navy200,
    onPrimaryContainer   = Navy900,
    secondary            = Orange700,
    onSecondary          = SurfaceLight,
    secondaryContainer   = Orange200,
    onSecondaryContainer = Orange800,
    tertiary             = Green600,
    onTertiary           = SurfaceLight,
    tertiaryContainer    = Green200,
    onTertiaryContainer  = Green800,
    background           = BgLight,
    onBackground         = Grey900,
    surface              = SurfaceLight,
    onSurface            = Grey900,
    surfaceVariant       = Grey100,
    onSurfaceVariant     = Grey600,
    outline              = Grey200,
    error                = PriorityHigh,
    onError              = SurfaceLight,
)

private val DarkColorScheme = darkColorScheme(
    primary              = Navy400,
    onPrimary            = Navy900,
    primaryContainer     = Navy800,
    onPrimaryContainer   = Navy200,
    secondary            = Orange400,
    onSecondary          = Orange800,
    secondaryContainer   = Orange800,
    onSecondaryContainer = Orange200,
    tertiary             = Green400,
    onTertiary           = Green800,
    tertiaryContainer    = Green800,
    onTertiaryContainer  = Green200,
    background           = BgDark,
    onBackground         = Grey200,
    surface              = SurfaceDark,
    onSurface            = Grey200,
    surfaceVariant       = Grey800,
    onSurfaceVariant     = Grey400,
    outline              = Grey700,
    error                = Color(0xFFEF9A9A),
    onError              = Grey900,
)

@Composable
fun BuildLevelsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
