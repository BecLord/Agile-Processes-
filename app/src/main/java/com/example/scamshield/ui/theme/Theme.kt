package com.example.scamshield.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = PinkPrimary,
    secondary = PinkPrimaryDark,
    tertiary = PinkTertiary,
    background = PinkBackgroundLight,
    surface = PinkSurfaceLight,
    surfaceVariant = PinkSurfaceVariantLight,
    onPrimary = White,
    onSecondary = White,
    onTertiary = White,
    onBackground = PinkTextDark,
    onSurface = PinkTextDark,
    onSurfaceVariant = PinkTextDark,
    primaryContainer = PinkContainer,
    onPrimaryContainer = OnPinkContainer,
    secondaryContainer = PinkSecondaryContainer,
    errorContainer = ScamRedContainer,
    onErrorContainer = CoralScamRed
)

private val DarkColorScheme = darkColorScheme(
    primary = PinkSecondary,
    secondary = PinkPrimary,
    tertiary = PinkTertiary,
    background = PinkBackgroundDark,
    surface = PinkSurfaceDark,
    surfaceVariant = PinkSurfaceVariantDark,
    onPrimary = White,
    onSecondary = White,
    onTertiary = White,
    onBackground = PinkContainer,
    onSurface = PinkContainer,
    onSurfaceVariant = PinkContainer,
    primaryContainer = PinkSurfaceVariantDark,
    onPrimaryContainer = PinkContainer,
    errorContainer = ScamRedContainer,
    onErrorContainer = CoralScamRed
)

@Composable
fun ScamShieldTheme(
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
        typography = Typography,
        content = content
    )
}
