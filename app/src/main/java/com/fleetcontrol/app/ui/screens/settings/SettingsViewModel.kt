package com.fleetcontrol.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import com.fleetcontrol.app.domain.model.AppLanguage
import com.fleetcontrol.app.domain.model.AppSettings
import com.fleetcontrol.app.domain.model.ThemeMode
import com.fleetcontrol.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settings

    fun setTheme(mode: ThemeMode) = repository.update { it.copy(themeMode = mode) }

    fun setLanguage(language: AppLanguage) = repository.update { it.copy(language = language) }

    fun setColorBlind(enabled: Boolean) = repository.update { it.copy(colorBlindMode = enabled) }
}
