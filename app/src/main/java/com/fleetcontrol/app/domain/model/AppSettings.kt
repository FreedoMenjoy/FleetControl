package com.fleetcontrol.app.domain.model

enum class ThemeMode { LIGHT, DARK, SYSTEM }

enum class AppLanguage(val tag: String) {
    RUSSIAN("ru"),
    ENGLISH("en"),
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.RUSSIAN,
    val colorBlindMode: Boolean = false,
)
