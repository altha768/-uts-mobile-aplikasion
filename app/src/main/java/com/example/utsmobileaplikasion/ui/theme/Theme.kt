package com.example.utsmobileaplikasion.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = FinForest,
    secondary = FinLime,
    background = FinCream,
    surface = FinCardWhite,
    onPrimary = FinTextForestPrimary,
    onBackground = FinForest,
    onSurface = FinForest
)

private val LightColorScheme = lightColorScheme(
    primary = FinForest,
    secondary = FinLime,
    background = FinCream,
    surface = FinCardWhite,
    onPrimary = FinTextForestPrimary,
    onBackground = FinForest,
    onSurface = FinForest
)

@Composable
fun UtsMobileAplikasionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = FinShapes,
        content = content
    )
}
