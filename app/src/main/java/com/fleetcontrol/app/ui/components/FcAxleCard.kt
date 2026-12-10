package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.ui.components.forms.AxleDraft
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun FcAxleCard(
    number: Int,
    draft: AxleDraft,
    canDelete: Boolean,
    positionError: String? = null,
    emptyError: String? = null,
    maxError: String? = null,
    onChange: (AxleDraft) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = FcTheme.colors
    val deleteDescription = stringResource(R.string.fc_delete)
    Column(
        modifier
            .fillMaxWidth()
            .clip(FcShapes.md)
            .background(c.bgRaised)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.fc_axle_title, number),
                style = FcType.titleS,
                color = c.textPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = if (canDelete) 11.dp else 0.dp),
            )
            if (canDelete) {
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
        FcTextField(
                label = stringResource(if (number == 1) R.string.fc_axle_position_label else R.string.fc_axle_field_distance),
                value = draft.position,
                onValueChange = { onChange(draft.copy(position = it)) },
                unit = stringResource(R.string.fc_unit_short_m),
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.fillMaxWidth(),
                allowNegative = number == 1,
                error = positionError,
            )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.fc_axle_wheels_lbl), style = FcType.labelS, color = c.textSecondary)
            FcSegmented(
                options = listOf(
                    stringResource(R.string.fc_axle_one_wheel),
                    stringResource(R.string.fc_axle_dual_wheel),
                ),
                selectedIndex = (draft.wheelsPerSide - 1).coerceIn(0, 1),
                onSelect = { onChange(draft.copy(wheelsPerSide = it + 1)) },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FcTextField(
                stringResource(R.string.fc_axle_empty_lbl), draft.emptyLoad,
                { onChange(draft.copy(emptyLoad = it)) },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_kg),
                keyboardType = KeyboardType.Decimal, fieldColor = c.bgSurface, error = emptyError,
            )
            FcTextField(
                stringResource(R.string.fc_axle_max_lbl), draft.maxLoad,
                { onChange(draft.copy(maxLoad = it)) },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_kg),
                keyboardType = KeyboardType.Decimal, fieldColor = c.bgSurface, error = maxError,
            )
        }
    }
}
