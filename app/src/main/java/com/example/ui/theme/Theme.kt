package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val ElegantColorScheme = darkColorScheme(
    primary = ElegantPrimary,
    onPrimary = ElegantOnPrimary,
    primaryContainer = ElegantPrimaryContainer,
    onPrimaryContainer = ElegantOnPrimaryContainer,
    background = ElegantBackground,
    onBackground = ElegantText,
    surface = ElegantSurface,
    onSurface = ElegantText,
    surfaceVariant = ElegantSurfaceVariant,
    onSurfaceVariant = ElegantTextSecondary,
    outline = ElegantBorder,
    error = androidx.compose.ui.graphics.Color(0xFFCF6679),
    onError = androidx.compose.ui.graphics.Color.Black
)

private val ChestnutColorScheme = lightColorScheme(
    primary = ChestnutPrimary,
    onPrimary = ChestnutOnPrimary,
    primaryContainer = ChestnutPrimaryContainer,
    onPrimaryContainer = ChestnutOnPrimaryContainer,
    background = ChestnutBackground,
    onBackground = ChestnutText,
    surface = ChestnutSurface,
    onSurface = ChestnutText,
    surfaceVariant = ChestnutSurfaceVariant,
    onSurfaceVariant = ChestnutTextSecondary,
    outline = ChestnutBorder,
    error = androidx.compose.ui.graphics.Color(0xFFBA1A1A),
    onError = androidx.compose.ui.graphics.Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic colors
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ElegantColorScheme else ChestnutColorScheme

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
