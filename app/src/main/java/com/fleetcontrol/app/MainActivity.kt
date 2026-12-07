package com.fleetcontrol.app

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.fleetcontrol.app.data.repository.SettingsRepositoryImpl
import com.fleetcontrol.app.di.AppContainer
import com.fleetcontrol.app.domain.model.AppLanguage
import com.fleetcontrol.app.ui.MainScreen
import com.fleetcontrol.app.ui.common.ProvideAppLocale
import com.fleetcontrol.app.ui.splash.SplashScreen
import com.fleetcontrol.app.ui.theme.FleetControlTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var appliedLanguage: AppLanguage? = null

    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences(SettingsRepositoryImpl.PREFS_NAME, Context.MODE_PRIVATE)
        val language = SettingsRepositoryImpl.readLanguage(prefs)
        appliedLanguage = language
        val config = Configuration(newBase.resources.configuration).apply {
            setLocale(Locale.forLanguageTag(language.tag))
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppContainer.init(applicationContext)

        setContent {
            val settings by AppContainer.settingsRepository.settings.collectAsState()

            LaunchedEffect(settings.language) {
                if (settings.language != appliedLanguage) recreate()
            }

            var splashDone by rememberSaveable { mutableStateOf(false) }

            ProvideAppLocale {
                FleetControlTheme(settings.themeMode, settings.colorBlindMode) {
                    Surface(Modifier.fillMaxSize()) {
                        Crossfade(targetState = splashDone, animationSpec = tween(400), label = "splash") { done ->
                            if (done) MainScreen() else SplashScreen(onFinished = { splashDone = true })
                        }
                    }
                }
            }
        }
    }
}
