package com.fleetcontrol.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.fleetcontrol.app.domain.model.ThemeMode

val LocalColorBlindMode = staticCompositionLocalOf { false }

private val CbLight = lightColorScheme(
    primary = Color(0xFF0072B2), onPrimary = Color.White,
    primaryContainer = Color(0xFFCCE5F4), onPrimaryContainer = Color(0xFF00283F),
    secondary = Color(0xFFB87800), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEBC2), onSecondaryContainer = Color(0xFF3A2500),
    tertiary = Color(0xFF007A5A), onTertiary = Color.White,
    error = Color(0xFFB34700), onError = Color.White,
    surfaceVariant = Color(0xFFE3EBF1), onSurfaceVariant = Color(0xFF3B4650),
)

private val CbDark = darkColorScheme(
    primary = Color(0xFF56B4E9), onPrimary = Color(0xFF00283F),
    primaryContainer = Color(0xFF004A70), onPrimaryContainer = Color(0xFFCCE5F4),
    secondary = Color(0xFFF0B84A), onSecondary = Color(0xFF3A2500),
    secondaryContainer = Color(0xFF5A3D00), onSecondaryContainer = Color(0xFFFFEBC2),
    tertiary = Color(0xFF4CC9A3), onTertiary = Color(0xFF00382A),
    error = Color(0xFFFFA05C), onError = Color(0xFF4A1F00),
    surfaceVariant = Color(0xFF2B353D), onSurfaceVariant = Color(0xFFC3CDD5),
)

@Composable
fun FleetControlTheme(
    themeMode: ThemeMode,
    colorBlindMode: Boolean,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val scheme = when {
        colorBlindMode && dark -> CbDark
        colorBlindMode -> CbLight
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    CompositionLocalProvider(LocalColorBlindMode provides colorBlindMode) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
