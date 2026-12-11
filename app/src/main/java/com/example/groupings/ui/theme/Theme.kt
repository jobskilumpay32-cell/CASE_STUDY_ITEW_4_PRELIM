package com.example.groupings.ui.theme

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

/**
 * Custom PresyoGas application theme.
 * Supports light and dark modes with presyo-gas brand colors.
 */
@Composable
fun PresyoGasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Default to false to showcase PresyoGas brand orange
    content: @Composable () -> Unit
) {
    val darkColorScheme = darkColorScheme(
        primary = PresyoGasPrimaryDark,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF532200),
        onPrimaryContainer = Color(0xFFFFDBC9),
        secondary = Color(0xFFFFB59D),
        onSecondary = Color(0xFF5B1B05),
        background = DarkBackground,
        surface = DarkSurface,
        onBackground = DarkOnSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = Color(0xFF322F2D),
        onSurfaceVariant = Color(0xFFD7C2B9)
    )

    val lightColorScheme = lightColorScheme(
        primary = PresyoGasPrimary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDBC9),
        onPrimaryContainer = Color(0xFF341100),
        secondary = Color(0xFF77574E),
        onSecondary = Color.White,
        background = LightBackground,
        surface = LightSurface,
        onBackground = LightOnSurface,
        onSurface = LightOnSurface,
        surfaceVariant = Color(0xFFF5EBE6),
        onSurfaceVariant = Color(0xFF53433C)
    )

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme
        else -> lightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
