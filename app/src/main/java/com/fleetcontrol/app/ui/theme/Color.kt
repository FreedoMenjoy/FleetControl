package com.fleetcontrol.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class FcColors(
    val isDark: Boolean,

    val bgBase: Color,
    val bgSurface: Color,
    val bgRaised: Color,
    val bgField: Color,
    val bgScene: Color,

    val borderSubtle: Color,
    val borderDefault: Color,
    val borderStrong: Color,
    val borderFocus: Color,

    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color,

    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val accent: Color,

    val danger: Color,
    val onDanger: Color,
    val dangerContainer: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
)

internal val FcLightColors = FcColors(
    isDark = false,
    bgBase = Color(0xFFF4F6FE),
    bgSurface = Color(0xFFFFFFFF),
    bgRaised = Color(0xFFE7EAFE),
    bgField = Color(0xFFF4F6FE),
    bgScene = Color(0xFF48454E),
    borderSubtle = Color(0xFFE7EDF9),
    borderDefault = Color(0xFFCCE0FF),
    borderStrong = Color(0xFF5D92E8),
    borderFocus = Color(0xFF003181),
    textPrimary = Color(0xFF10284F),
    textSecondary = Color(0xFF4A6390),
    textDisabled = Color(0xFF8FA6CC),
    primary = Color(0xFF003181),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCCE0FF),
    onPrimaryContainer = Color(0xFF003181),
    accent = Color(0xFF5D92E8),
    danger = Color(0xFFD33A3A),
    onDanger = Color(0xFFFFFFFF),
    dangerContainer = Color(0xFFFDE8E8),
    success = Color(0xFF1E8E5A),
    successContainer = Color(0xFFE0F5EA),
    warning = Color(0xFFB86E00),
    warningContainer = Color(0xFFFFF0D6),
)

internal val FcDarkColors = FcColors(
    isDark = true,
    bgBase = Color(0xFF0A1A36),
    bgSurface = Color(0xFF10284F),
    bgRaised = Color(0xFF163363),
    bgField = Color(0xFF0A1A36),
    bgScene = Color(0xFF48454E),
    borderSubtle = Color(0xFF163363),
    borderDefault = Color(0xFF24467A),
    borderStrong = Color(0xFF5D92E8),
    borderFocus = Color(0xFF99C0FF),
    textPrimary = Color(0xFFE7EAFE),
    textSecondary = Color(0xFF8FA6CC),
    textDisabled = Color(0xFF4A6390),
    primary = Color(0xFF99C0FF),
    onPrimary = Color(0xFF10284F),
    primaryContainer = Color(0xFF003181),
    onPrimaryContainer = Color(0xFFE7EAFE),
    accent = Color(0xFF5D92E8),
    danger = Color(0xFFFF7A7A),
    onDanger = Color(0xFF3A1830),
    dangerContainer = Color(0xFF3A1830),
    success = Color(0xFF4CC38A),
    successContainer = Color(0xFF0F3A2A),
    warning = Color(0xFFF0B04A),
    warningContainer = Color(0xFF3A2A10),
)

internal fun FcColors.forColorBlind(): FcColors =
    if (isDark) copy(
        bgBase = Color(0xFF071F2B),
        bgSurface = Color(0xFF0D3040),
        bgRaised = Color(0xFF16465A),
        bgField = Color(0xFF092A39),
        bgScene = Color(0xFF102B3A),
        primary = Color(0xFF56B4E9), onPrimary = Color(0xFF00283F),
        primaryContainer = Color(0xFF004A70), onPrimaryContainer = Color(0xFFCCE5F4),
        accent = Color(0xFFF0B84A),
        borderStrong = Color(0xFF56B4E9), borderFocus = Color(0xFF56B4E9),
        success = Color(0xFF4CC9A3), successContainer = Color(0xFF00382A),
        danger = Color(0xFFFFA05C), onDanger = Color(0xFF4A1F00), dangerContainer = Color(0xFF4A1F00),
        warning = Color(0xFFF0E442), warningContainer = Color(0xFF3A3600),
    ) else copy(
        bgBase = Color(0xFFF0F7FA),
        bgSurface = Color(0xFFFFFFFF),
        bgRaised = Color(0xFFDCEEF5),
        bgField = Color(0xFFEAF4F8),
        bgScene = Color(0xFFD7E8EF),
        primary = Color(0xFF0072B2), onPrimary = Color.White,
        primaryContainer = Color(0xFFCCE5F4), onPrimaryContainer = Color(0xFF00283F),
        accent = Color(0xFFB87800),
        borderStrong = Color(0xFF0072B2), borderFocus = Color(0xFF0072B2),
        success = Color(0xFF007A5A), successContainer = Color(0xFFD6F0E6),
        danger = Color(0xFFB34700), onDanger = Color.White, dangerContainer = Color(0xFFFFE6D1),
        warning = Color(0xFF8A7A00), warningContainer = Color(0xFFFBF6C4),
    )
