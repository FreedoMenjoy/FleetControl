package com.fleetcontrol.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.ui.components.FcNavBar
import com.fleetcontrol.app.ui.components.FcNavItem
import com.fleetcontrol.app.ui.navigation.Screen
import com.fleetcontrol.app.ui.screens.home.HomeScreen
import com.fleetcontrol.app.ui.screens.home.HomeViewModel
import com.fleetcontrol.app.ui.screens.saved.SavedScreen
import com.fleetcontrol.app.ui.screens.settings.SettingsScreen
import com.fleetcontrol.app.ui.screens.templates.TemplatesScreen
import com.fleetcontrol.app.ui.theme.FcTheme

private val NavBarReserved = 84.dp

@Composable
fun MainScreen() {
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    val screens = Screen.values()
    val current = screens[currentIndex]
    val homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)

    val navItems = screens.map { FcNavItem(it.icon, stringResource(it.labelRes)) }

    Scaffold(containerColor = FcTheme.colors.bgSurface) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            Box(Modifier.fillMaxSize().padding(bottom = NavBarReserved)) {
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
            FcNavBar(
                items = navItems,
                selectedIndex = currentIndex,
                onSelect = { currentIndex = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            )
        }
    }
}
