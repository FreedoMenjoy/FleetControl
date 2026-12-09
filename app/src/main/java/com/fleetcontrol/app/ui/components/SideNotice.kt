package com.fleetcontrol.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.fleetcontrol.app.ui.common.Notice
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType
import kotlinx.coroutines.delay

private const val VISIBLE_MS = 3200L
private const val EXIT_MS = 250L

@Composable
fun SideNotice(
    notice: Notice?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var shown by remember { mutableStateOf<Notice?>(null) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(notice?.id) {
        if (notice != null) {
            shown = notice
            visible = true
            delay(VISIBLE_MS)
            visible = false
            delay(EXIT_MS)
            onDismiss()
        } else {
            visible = false
            shown = null
        }
    }

    if (shown != null) {
        Popup(
            alignment = androidx.compose.ui.Alignment.TopCenter,
            properties = PopupProperties(focusable = false, clippingEnabled = false),
        ) {
            AnimatedVisibility(
                visible = visible,
                modifier = modifier.statusBarsPadding().padding(top = 10.dp),
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            ) {
                val c = FcTheme.colors
                val current = shown ?: return@AnimatedVisibility
                val container = if (current.isError) c.dangerContainer else c.primaryContainer
                val content = if (current.isError) c.danger else c.onPrimaryContainer
                Card(
                    colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
                    modifier = Modifier.widthIn(max = 340.dp),
                ) {
                    Text(
                        current.text.asString(),
                        Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                        style = FcType.bodyM,
                    )
                }
            }
        }
    }
}

@Composable
fun TimedErrorNotice(error: com.fleetcontrol.app.ui.common.UiText?, onDismiss: () -> Unit) {
    val notice = remember(error) { error?.let { Notice(it, isError = true) } }
    SideNotice(notice = notice, onDismiss = onDismiss)
}
