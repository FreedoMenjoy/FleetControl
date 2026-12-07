package com.fleetcontrol.app.di

import android.content.Context
import com.fleetcontrol.app.data.local.JsonFileStore
import com.fleetcontrol.app.data.repository.SavedOrderRepositoryImpl
import com.fleetcontrol.app.data.repository.SettingsRepositoryImpl
import com.fleetcontrol.app.data.repository.TemplateRepositoryImpl
import com.fleetcontrol.app.domain.repository.SavedOrderRepository
import com.fleetcontrol.app.domain.repository.SettingsRepository
import com.fleetcontrol.app.domain.repository.TemplateRepository

object AppContainer {
    private lateinit var appContext: Context

    fun init(context: Context) {
        if (!::appContext.isInitialized) appContext = context.applicationContext
    }

    private val store by lazy { JsonFileStore(appContext.filesDir) }

    val templateRepository: TemplateRepository by lazy { TemplateRepositoryImpl(store) }
    val savedOrderRepository: SavedOrderRepository by lazy { SavedOrderRepositoryImpl(store) }
    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(appContext.getSharedPreferences(SettingsRepositoryImpl.PREFS_NAME, Context.MODE_PRIVATE))
    }
}
