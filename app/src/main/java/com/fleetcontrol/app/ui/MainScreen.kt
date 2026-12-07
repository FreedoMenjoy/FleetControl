package com.fleetcontrol.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.ui.navigation.Screen
import com.fleetcontrol.app.ui.screens.home.HomeScreen
import com.fleetcontrol.app.ui.screens.home.HomeViewModel
import com.fleetcontrol.app.ui.screens.saved.SavedScreen
import com.fleetcontrol.app.ui.screens.settings.SettingsScreen
import com.fleetcontrol.app.ui.screens.templates.TemplatesScreen

@Composable
fun MainScreen() {
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    val current = Screen.values()[currentIndex]
    val homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)

    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.values().forEachIndexed { index, screen ->
                    NavigationBarItem(
                        selected = index == currentIndex,
                        onClick = { currentIndex = index },
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(stringResource(screen.labelRes)) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (current) {
                Screen.Home -> HomeScreen(homeViewModel)
                Screen.Templates -> TemplatesScreen()
                Screen.Saved -> SavedScreen(onOpenOrder = { order ->
                    homeViewModel.loadOrder(order)
                    currentIndex = Screen.Home.ordinal
                })
                Screen.Settings -> SettingsScreen()
            }
        }
    }
}
