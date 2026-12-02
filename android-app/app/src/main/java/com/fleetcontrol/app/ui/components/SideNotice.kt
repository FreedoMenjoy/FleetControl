package com.fleetcontrol.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.ui.common.Notice
import com.fleetcontrol.app.ui.common.asString
import kotlinx.coroutines.delay

private const val VISIBLE_MS = 3200L
private const val EXIT_MS = 450L

@Composable
fun SideNotice(
    notice: Notice?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var shown by remember { mutableStateOf<Notice?>(null) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(notice) {
        if (notice != null) {
            shown = notice
            visible = true
            delay(VISIBLE_MS)
            visible = false
            delay(EXIT_MS)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
    ) {
        val current = shown
        if (current != null) {
            val container = if (current.isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.inverseSurface
            val content = if (current.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.inverseOnSurface
            Card(
                colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
                modifier = Modifier.widthIn(max = 280.dp),
            ) {
                Text(current.text.asString(), Modifier.padding(horizontal = 16.dp, vertical = 12.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
