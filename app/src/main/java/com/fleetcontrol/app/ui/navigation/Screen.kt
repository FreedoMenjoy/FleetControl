package com.fleetcontrol.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.fleetcontrol.app.R
import com.fleetcontrol.app.ui.icons.FcIcons

enum class Screen(@param:StringRes val labelRes: Int, val icon: ImageVector) {
    Home(R.string.fc_nav_home, FcIcons.Home),
    Templates(R.string.fc_nav_templates, FcIcons.Templates),
    Saved(R.string.fc_nav_orders, FcIcons.Orders),
    Settings(R.string.fc_nav_settings, FcIcons.Settings),
}
