package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun FcStatTile(value: String, label: String, modifier: Modifier = Modifier) {
    val c = FcTheme.colors
    Column(
        modifier
            .clip(FcShapes.md)
            .background(c.bgRaised)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(value, style = FcType.numericL, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(label, style = FcType.bodyS, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun FcCargoItem(
    color: Color,
    title: String,
    meta: String,
    tag: String?,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = FcTheme.colors
    val deleteDescription = stringResource(R.string.fc_delete)
    Row(
        modifier
            .fillMaxWidth()
            .clip(FcShapes.md)
            .background(c.bgRaised)
            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 10.dp, height = 40.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(color),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = FcType.bodyMMedium, color = c.textPrimary)
            Text(meta, style = FcType.bodyS, color = c.textSecondary)
            if (tag != null) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(c.primaryContainer)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(FcIcons.Layers, contentDescription = null, tint = c.onPrimaryContainer, modifier = Modifier.size(14.dp))
                    Text(tag, style = FcType.labelS, color = c.onPrimaryContainer)
                }
            }
        }
        Box(
            Modifier
                .size(44.dp)
                .clip(FcShapes.md)
                .clickable(role = Role.Button, onClick = onDelete)
                .semantics { contentDescription = deleteDescription },
            contentAlignment = Alignment.Center,
        ) {
            Icon(FcIcons.Trash, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun FcAxleLoad(label: String, value: String, ratio: Float, overloaded: Boolean, modifier: Modifier = Modifier) {
    val c = FcTheme.colors
    val barColor = when {
        overloaded -> c.danger
        ratio >= 0.9f -> c.warning
        else -> c.success
    }
    val valueColor = when {
        overloaded -> c.danger
        ratio >= 0.9f -> c.warning
        else -> c.textPrimary
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = FcType.bodyS, color = c.textSecondary)
            Text(value, style = FcType.labelS, color = valueColor)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(c.bgField),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(ratio.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor),
            )
        }
    }
}
