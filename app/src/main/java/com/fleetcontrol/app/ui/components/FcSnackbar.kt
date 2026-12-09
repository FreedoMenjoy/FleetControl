package com.fleetcontrol.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun FcSnackbar(
    message: String,
    action: String,
    onAction: () -> Unit,
    onTimeout: () -> Unit,
    modifier: Modifier = Modifier,
    durationMillis: Int = 5000,
) {
    val c = FcTheme.colors
    val progress = remember(message) { Animatable(1f) }
    LaunchedEffect(message) {
        progress.snapTo(1f)
        progress.animateTo(0f, tween(durationMillis, easing = LinearEasing))
        onTimeout()
    }
    val shadowColor = Color(0xFF050F26)
    Box(
        modifier
            .fillMaxWidth()
            .shadow(12.dp, FcShapes.md, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(FcShapes.md)
            .background(c.textPrimary),
    ) {
        Row(
            Modifier.padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(FcIcons.Check, contentDescription = null, tint = c.bgSurface, modifier = Modifier.size(20.dp))
            Text(message, style = FcType.bodyM, color = c.bgSurface, modifier = Modifier.weight(1f))
            Box(
                Modifier
                    .clip(FcShapes.sm)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(action, style = FcType.labelM, color = c.accent)
            }
        }
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(progress.value)
                .height(3.dp)
                .background(c.accent),
        )
    }
}
