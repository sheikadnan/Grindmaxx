package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ArtisticOrange,
    secondary = ArtisticSage,
    tertiary = ArtisticMoss,
    background = ArtisticCharcoal,
    surface = Color(0xFF2A2A22),
    onBackground = ArtisticBackground,
    onSurface = ArtisticBackground,
    primaryContainer = ArtisticSage,
    onPrimaryContainer = ArtisticCharcoal,
    surfaceVariant = Color(0xFF3A3A32),
    onSurfaceVariant = ArtisticBackground,
    outline = ArtisticBackground,
    outlineVariant = ArtisticWarmGrey
)

private val LightColorScheme = lightColorScheme(
    primary = ArtisticSage,
    secondary = ArtisticMoss,
    tertiary = ArtisticOrange,
    background = ArtisticBackground,
    surface = Color.White,
    onBackground = ArtisticCharcoal,
    onSurface = ArtisticCharcoal,
    primaryContainer = ArtisticMoss,
    onPrimaryContainer = ArtisticCharcoal,
    surfaceVariant = ArtisticCream,
    onSurfaceVariant = ArtisticCharcoal,
    outline = ArtisticCharcoal,
    outlineVariant = ArtisticSoftLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false so our beautiful organic wellness colors are consistently loaded
    content: @Composable () -> Unit,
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
