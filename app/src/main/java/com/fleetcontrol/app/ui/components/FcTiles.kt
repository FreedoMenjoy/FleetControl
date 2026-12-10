package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun FcSummaryTile(label: String, value: String, modifier: Modifier = Modifier) {
    val c = FcTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(c.bgRaised)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, style = FcType.bodyS, color = c.textSecondary, modifier = Modifier.weight(1f))
        Text(value, style = FcType.titleS, color = c.textPrimary)
    }
}

@Composable
fun FcActionTile(
    title: String,
    subtitle: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    val c = FcTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .then(if (isError) Modifier.border(BorderStroke(1.5.dp, c.danger), FcShapes.md) else Modifier)
            .clip(FcShapes.md)
            .background(c.bgRaised)
            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 2.dp)) {
            Text(title, style = FcType.titleS, color = c.textPrimary)
            Text(subtitle, style = FcType.bodyS, color = c.textSecondary)
        }
        FcButton(text = actionText, onClick = onAction, style = FcButtonStyle.Ghost)
    }
}
