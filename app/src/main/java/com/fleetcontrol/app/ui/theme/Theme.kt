package com.fleetcontrol.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.fleetcontrol.app.domain.model.ThemeMode

val LocalColorBlindMode = staticCompositionLocalOf { false }
val LocalFcColors = staticCompositionLocalOf { FcLightColors }

object FcTheme {
    val colors: FcColors
        @Composable @ReadOnlyComposable get() = LocalFcColors.current

    val splash: SplashStyle
        @Composable @ReadOnlyComposable get() = when {
            LocalColorBlindMode.current && colors.isDark -> SplashStyles.DarkColorBlind
            LocalColorBlindMode.current -> SplashStyles.Light.forColorBlind(true)
            colors.isDark -> SplashStyles.Dark
            else -> SplashStyles.Light
        }
}

private fun FcColors.toMaterial() = if (isDark) {
    darkColorScheme(
        primary = primary, onPrimary = onPrimary,
        primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
        secondary = accent, onSecondary = Color.White,
        secondaryContainer = bgRaised, onSecondaryContainer = textPrimary,
        tertiary = success, onTertiary = bgBase,
        background = bgBase, onBackground = textPrimary,
        surface = bgSurface, onSurface = textPrimary,
        surfaceVariant = bgRaised, onSurfaceVariant = textSecondary,
        surfaceTint = Color.Transparent,
        outline = borderStrong, outlineVariant = borderDefault,
        error = danger, onError = onDanger,
        errorContainer = dangerContainer, onErrorContainer = danger,
    )
} else {
    lightColorScheme(
        primary = primary, onPrimary = onPrimary,
        primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
        secondary = accent, onSecondary = Color.White,
        secondaryContainer = bgRaised, onSecondaryContainer = textPrimary,
        tertiary = success, onTertiary = Color.White,
        background = bgBase, onBackground = textPrimary,
        surface = bgSurface, onSurface = textPrimary,
        surfaceVariant = bgRaised, onSurfaceVariant = textSecondary,
        surfaceTint = Color.Transparent,
        outline = borderStrong, outlineVariant = borderDefault,
        error = danger, onError = onDanger,
        errorContainer = dangerContainer, onErrorContainer = danger,
    )
}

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
    val base = if (dark) FcDarkColors else FcLightColors
    val fc = if (colorBlindMode) base.forColorBlind() else base
    CompositionLocalProvider(
        LocalColorBlindMode provides colorBlindMode,
        LocalFcColors provides fc,
    ) {
        MaterialTheme(
            colorScheme = fc.toMaterial(),
            typography = FcTypography,
            shapes = FcMaterialShapes,
            content = content,
        )
    }
}
