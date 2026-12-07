package com.fleetcontrol.app.ui

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fleetcontrol.app.di.AppContainer
import com.fleetcontrol.app.ui.screens.home.HomeViewModel
import com.fleetcontrol.app.ui.screens.saved.SavedViewModel
import com.fleetcontrol.app.ui.screens.settings.SettingsViewModel
import com.fleetcontrol.app.ui.screens.templates.TemplatesViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(AppContainer.templateRepository, AppContainer.savedOrderRepository) }
        initializer { TemplatesViewModel(AppContainer.templateRepository) }
        initializer { SavedViewModel(AppContainer.savedOrderRepository) }
        initializer { SettingsViewModel(AppContainer.settingsRepository) }
    }
}
