package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.ui.theme.FcTheme

@Composable
fun FcLogoMark(
    modifier: Modifier = Modifier.size(width = 76.dp, height = 32.dp),
    body: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    pallets: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    line: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
) {
    Image(
        painter = painterResource(R.drawable.truck_icon),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}

@Composable
fun FcLogoHorizontal(modifier: Modifier = Modifier) {
    val isDark = FcTheme.colors.isDark
    Image(
        painter = painterResource(if (isDark) R.drawable.full_app_icon else R.drawable.full_app_icon_light_theme),
        contentDescription = "FleetControl",
        modifier = modifier.width(220.dp).height(36.dp),
        contentScale = ContentScale.Fit,
    )
}

@Composable
fun FcAppIcon(modifier: Modifier = Modifier, size: Dp = 72.dp) {
    Image(
        painter = painterResource(R.drawable.fc_app_icon),
        contentDescription = "FleetControl",
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit,
    )
}
