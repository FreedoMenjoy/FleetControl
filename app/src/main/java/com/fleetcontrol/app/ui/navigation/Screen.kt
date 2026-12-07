package com.fleetcontrol.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.fleetcontrol.app.R

enum class Screen(@param:StringRes val labelRes: Int, val icon: ImageVector) {
    Home(R.string.fc_nav_home, Icons.Filled.Home),
    Templates(R.string.fc_nav_templates, Icons.Filled.Menu),
    Saved(R.string.fc_nav_saved, Icons.Filled.Star),
    Settings(R.string.fc_nav_settings, Icons.Filled.Settings),
}
