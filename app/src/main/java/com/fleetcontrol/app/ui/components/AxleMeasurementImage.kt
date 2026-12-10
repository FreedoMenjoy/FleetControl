package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcTheme
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fleetcontrol.app.R

@Composable
fun AxleMeasurementImage(modifier: Modifier = Modifier) {
    var zoomOpen by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val description = stringResource(R.string.fc_help_caption)

    Image(
        painter = painterResource(R.drawable.axle_measurement_diagram),
        contentDescription = description,
        modifier = modifier
            .background(Color.White)
            .clickable { scale = 1f; offsetX = 0f; offsetY = 0f; zoomOpen = true },
        contentScale = ContentScale.Fit,
    )

    if (zoomOpen) {
        Dialog(
            onDismissRequest = { zoomOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 6f)
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = {
                            scale = if (scale > 1f) 1f else 2.5f
                            if (scale == 1f) { offsetX = 0f; offsetY = 0f }
                        }, onTap = { if (scale > 1f) zoomOpen = false })
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.axle_measurement_diagram),
                    contentDescription = description,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offsetX
                            translationY = offsetY
                        },
                    contentScale = ContentScale.Fit,
                )
                IconButton(
                    onClick = { zoomOpen = false },
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).size(44.dp),
                ) {
                    Icon(FcIcons.Close, contentDescription = stringResource(R.string.fc_sheet_close), tint = FcTheme.colors.textPrimary)
                }
            }
        }
    }
}
