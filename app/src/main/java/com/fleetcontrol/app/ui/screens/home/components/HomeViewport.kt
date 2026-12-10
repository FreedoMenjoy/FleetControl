package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.PlacedCargo
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.render.AxleDraw
import com.fleetcontrol.app.ui.screens.home.TruckView
import com.fleetcontrol.app.ui.screens.home.rememberTruckCameraState
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun HomeViewport(
    truck: Truck,
    placed: List<PlacedCargo>,
    colorFor: (String) -> Color,
    axles: List<AxleDraw>,
    showBody: Boolean,
    onToggleBody: () -> Unit,
    selectedIndex: Int?,
    onPalletTap: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    selectedPalletInfo: @Composable () -> Unit = {},
) {
    val c = FcTheme.colors
    var hintOpen by remember { mutableStateOf(false) }
    var fullscreen by remember { mutableStateOf(false) }
    val cameraState = rememberTruckCameraState()

    Box(
        modifier.background(c.bgScene),
    ) {
        TruckView(
            truck = truck,
            placed = placed,
            colorFor = colorFor,
            axles = axles,
            showBody = showBody,
            selectedIndex = selectedIndex,
            onPalletTap = onPalletTap,
            modifier = Modifier.fillMaxSize(),
            cameraState = cameraState,
        )

        Row(
            Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 10.dp)
                .clip(FcShapes.md)
                .background(c.bgSurface)
                .clickable(role = Role.Switch, onClick = { hintOpen = false; onToggleBody() })
                .padding(start = 12.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                FcIcons.Eye,
                contentDescription = null,
                tint = if (showBody) c.textPrimary else c.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Text(stringResource(R.string.fc_home_bounds), style = FcType.labelS, color = c.textPrimary)
        }

        Column(
            Modifier
                .align(Alignment.TopEnd)
                .padding(end = 16.dp, top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SceneButton(FcIcons.Info, stringResource(R.string.fc_view_hint_title)) {
                hintOpen = !hintOpen
            }
            SceneButton(FcIcons.Expand, stringResource(R.string.fc_home_expand)) {
                hintOpen = false
                fullscreen = true
            }
        }

        SceneButton(
            FcIcons.Rotate,
            stringResource(R.string.fc_home_reset),
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 40.dp),
        ) {
            hintOpen = false
            cameraState.reset()
        }

        if (hintOpen) {
            Popup(
                alignment = Alignment.TopEnd,
                properties = PopupProperties(
                    focusable = false,
                    dismissOnClickOutside = true,
                    clippingEnabled = false,
                ),
                onDismissRequest = {
                    hintOpen = false
                },
            ) {
                ViewHelpPopup(
                    Modifier.padding(top = 53.dp, end = 16.dp),
                    onClose = {
                        hintOpen = false
                    },
                )
            }
        }
    }

    if (fullscreen) {
        Dialog(
            onDismissRequest = { hintOpen = false; fullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        ) {
            Box(Modifier.fillMaxSize().background(c.bgScene)) {
                TruckView(
                    truck = truck,
                    placed = placed,
                    colorFor = colorFor,
                    axles = axles,
                    showBody = showBody,
                    selectedIndex = selectedIndex,
                    onPalletTap = onPalletTap,
                    cameraState = cameraState,
                    modifier = Modifier.fillMaxSize(),
                )

                // Keep the same scene controls available in fullscreen mode.
                Row(
                    Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = 16.dp, top = 16.dp)
                        .clip(FcShapes.md)
                        .background(c.bgSurface)
                        .clickable(role = Role.Switch, onClick = onToggleBody)
                        .padding(start = 12.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(FcIcons.Eye, contentDescription = null, tint = if (showBody) c.textPrimary else c.textSecondary, modifier = Modifier.size(18.dp))
                    Text(stringResource(R.string.fc_home_bounds), style = FcType.labelS, color = c.textPrimary)
                }

                Column(
                    Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SceneButton(FcIcons.Info, stringResource(R.string.fc_view_hint_title)) {
                        hintOpen = !hintOpen
                    }
                    SceneButton(FcIcons.Rotate, stringResource(R.string.fc_home_reset)) {
                        cameraState.reset()
                    }
                    SceneButton(FcIcons.Close, stringResource(R.string.fc_sheet_close)) {
                        hintOpen = false
                        fullscreen = false
                    }
                }

                if (hintOpen) {
                    Popup(
                        alignment = Alignment.TopEnd,
                        properties = PopupProperties(focusable = false, dismissOnClickOutside = true, clippingEnabled = false),
                        onDismissRequest = { hintOpen = false },
                    ) {
                        ViewHelpPopup(
                            Modifier.padding(top = 70.dp, end = 68.dp),
                            onClose = { hintOpen = false },
                        )
                    }
                }

                Box(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(16.dp),
                ) {
                    selectedPalletInfo()
                }
            }
        }
    }
}

@Composable
private fun SceneButton(
    icon: ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val c = FcTheme.colors
    Box(
        modifier
            .size(44.dp)
            .clip(FcShapes.md)
            .background(c.bgSurface)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun ViewHelpPopup(modifier: Modifier = Modifier, onClose: () -> Unit) {
    val c = FcTheme.colors
    val shadowColor = Color(0xFF050F26)
    Column(modifier.clickable(onClick = onClose), horizontalAlignment = Alignment.End) {
        Canvas(Modifier.padding(end = 14.dp).size(width = 16.dp, height = 10.dp)) {
            val path = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width / 2, 0f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path, c.bgSurface)
        }
        Column(
            Modifier
                .widthIn(max = 318.dp)
                .shadow(10.dp, FcShapes.lg, ambientColor = shadowColor, spotColor = shadowColor)
                .clip(FcShapes.lg)
                .background(c.bgSurface)
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.fc_help3d_title), style = FcType.titleS, color = c.textPrimary)
            HelpRow(FcIcons.Rotate, R.string.fc_help3d_reset)
            HelpRow(FcIcons.Expand, R.string.fc_help3d_fullscreen)
            HelpRow(FcIcons.Pallet, R.string.fc_help3d_tap)
            HelpRow(FcIcons.RotateGesture, R.string.fc_help3d_rotate)
            HelpRow(FcIcons.ZoomGesture, R.string.fc_help3d_pinch)
        }
    }
}

@Composable
private fun HelpRow(
    icon: ImageVector,
    textRes: Int,
) = HelpRowContent(textRes) {
    Icon(icon, contentDescription = null, tint = FcTheme.colors.onPrimaryContainer, modifier = Modifier.size(18.dp))
}

@Composable
private fun HelpRowContent(
    textRes: Int,
    iconContent: @Composable () -> Unit,
) {
    val c = FcTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(c.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            iconContent()
        }
        Text(stringResource(textRes), style = FcType.bodyS, color = c.textSecondary, modifier = Modifier.weight(1f))
    }
}
