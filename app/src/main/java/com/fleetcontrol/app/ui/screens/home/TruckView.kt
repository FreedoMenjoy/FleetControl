package com.fleetcontrol.app.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import com.fleetcontrol.app.domain.model.PlacedCargo
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.ui.render.AxleDraw
import com.fleetcontrol.app.ui.render.HitRegions
import com.fleetcontrol.app.ui.render.drawTruckScene
import com.fleetcontrol.app.ui.theme.LocalColorBlindMode
import com.fleetcontrol.app.ui.theme.SceneStyle

/** Shared camera state used by the regular and fullscreen truck viewport. */
class TruckCameraState {
    var yaw by mutableFloatStateOf(-0.7f)
    var pitch by mutableFloatStateOf(0.5f)
    var zoom by mutableFloatStateOf(1f)

    fun reset() {
        yaw = -0.7f
        pitch = 0.5f
        zoom = 1f
    }
}

@Composable
fun rememberTruckCameraState(): TruckCameraState = remember { TruckCameraState() }

@Composable
fun TruckView(
    truck: Truck,
    placed: List<PlacedCargo>,
    colorFor: (cargoId: String) -> Color,
    axles: List<AxleDraw>,
    showBody: Boolean,
    selectedIndex: Int?,
    onPalletTap: (Int?) -> Unit,
    cameraState: TruckCameraState,
    modifier: Modifier = Modifier,
) {
    val hits = remember { HitRegions() }
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val style = (if (dark) SceneStyle.Dark else SceneStyle.Light).forColorBlind(LocalColorBlindMode.current)

    Canvas(
        modifier = modifier
            .clipToBounds()
            .pointerInput(hits) {
                detectTapGestures { offset -> onPalletTap(hits.find(offset)) }
            }
            .pointerInput(cameraState) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    cameraState.yaw += pan.x * 0.01f
                    cameraState.pitch = (cameraState.pitch + pan.y * 0.01f).coerceIn(0.05f, 1.5f)
                    cameraState.zoom = (cameraState.zoom * gestureZoom).coerceIn(0.4f, 10f)
                }
            },
    ) {
        drawTruckScene(
            truck, placed, colorFor, axles,
            cameraState.yaw, cameraState.pitch, cameraState.zoom, style,
            autoFit = false, showBody = showBody, selectedIndex = selectedIndex, hits = hits,
        )
    }
}
