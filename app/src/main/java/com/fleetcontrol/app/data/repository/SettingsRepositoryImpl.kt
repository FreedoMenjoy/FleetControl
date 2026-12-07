package com.fleetcontrol.app.data.repository

import android.content.SharedPreferences
import com.fleetcontrol.app.domain.model.AppLanguage
import com.fleetcontrol.app.domain.model.AppSettings
import com.fleetcontrol.app.domain.model.ThemeMode
import com.fleetcontrol.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class SettingsRepositoryImpl(private val prefs: SharedPreferences) : SettingsRepository {

    private val _settings = MutableStateFlow(load())
    override val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    override fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        prefs.edit()
            .putString(KEY_THEME, updated.themeMode.name)
            .putString(KEY_LANGUAGE, updated.language.name)
            .putBoolean(KEY_COLOR_BLIND, updated.colorBlindMode)
            .apply()
    }

    private fun load(): AppSettings = AppSettings(
        themeMode = prefs.getString(KEY_THEME, null)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
        language = readLanguage(prefs),
        colorBlindMode = prefs.getBoolean(KEY_COLOR_BLIND, false),
    )

    companion object {
        const val PREFS_NAME = "fleetcontrol_settings"
        private const val KEY_THEME = "theme"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_COLOR_BLIND = "color_blind"

        fun readLanguage(prefs: SharedPreferences): AppLanguage =
            prefs.getString(KEY_LANGUAGE, null)?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: if (Locale.getDefault().language == "ru") AppLanguage.RUSSIAN else AppLanguage.ENGLISH
    }
}
