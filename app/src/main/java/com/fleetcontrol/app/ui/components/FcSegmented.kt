package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun FcSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    numbered: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(FcShapes.md)
            .background(FcTheme.colors.bgField)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            FcSegment(
                label = label,
                selected = index == selectedIndex,
                number = if (numbered) index + 1 else null,
                onClick = { onSelect(index) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FcSegment(
    label: String,
    selected: Boolean,
    number: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = FcTheme.colors
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(FcShapes.sm)
            .background(if (selected) c.primaryContainer else androidx.compose.ui.graphics.Color.Transparent)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (number != null) {
            Box(
                Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (selected) c.primary else c.bgRaised),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    style = FcType.labelS,
                    color = if (selected) c.onPrimary else c.textSecondary,
                )
            }
        }
        Text(
            text = label,
            style = FcType.labelM,
            color = if (selected) c.onPrimaryContainer else c.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
