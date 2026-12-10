package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckPresets
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.formatMetersMin1
import com.fleetcontrol.app.ui.common.formatThousands
import com.fleetcontrol.app.ui.common.truckDisplayName
import com.fleetcontrol.app.ui.components.FcBottomSheet
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcSegmented
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun TruckPickerSheet(
    currentTruck: Truck,
    currentIsCustom: Boolean,
    templates: List<TruckTemplate>,
    onSelect: (truck: Truck, fromTemplate: Boolean) -> Unit,
    onEditAsCustom: (truck: Truck) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = FcTheme.colors
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current
    var tab by rememberSaveable { mutableIntStateOf(0) }

    var selectedKey by rememberSaveable {
        mutableStateOf(if (!currentIsCustom) "p:${currentTruck.name}" else "")
    }

    fun truckOf(key: String): Pair<Truck, Boolean>? = when {
        key.startsWith("p:") -> TruckPresets.all.firstOrNull { "p:${it.name}" == key }?.let { it to false }
        key.startsWith("t:") -> templates.firstOrNull { "t:${it.id}" == key }?.let { it.toTruck() to true }
        else -> null
    }
    val selected = truckOf(selectedKey)

    FcBottomSheet(
        title = stringResource(R.string.fc_pick_title),
        onDismiss = onDismiss,
        actions = {
            FcButton(
                text = stringResource(R.string.fc_pick_edit_custom),
                onClick = { selected?.let { onEditAsCustom(it.first); onDismiss() } },
                style = FcButtonStyle.Tonal,
                icon = FcIcons.Edit,
                enabled = selected != null,
                modifier = Modifier.weight(1f),
            )
            FcButton(
                text = stringResource(R.string.fc_pick_select),
                onClick = { selected?.let { onSelect(it.first, it.second); onDismiss() } },
                enabled = selected != null,
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        FcSegmented(
            options = listOf(stringResource(R.string.fc_pick_ready), stringResource(R.string.fc_pick_mine)),
            selectedIndex = tab,
            onSelect = { tab = it },
        )
        if (tab == 0) {
            TruckPresets.all.forEach { p ->
                TruckRow(
                    title = truckDisplayName(ctx, p.name),
                    subtitle = specLine(p, locale),
                    selected = selectedKey == "p:${p.name}",
                    onClick = { selectedKey = "p:${p.name}" },
                )
            }
        } else if (templates.isEmpty()) {
            Text(stringResource(R.string.fc_tpl_empty_trucks_title), style = FcType.bodyM, color = c.textSecondary)
        } else {
            templates.forEach { t ->
                TruckRow(
                    title = t.name,
                    subtitle = specLine(t.toTruck(), locale),
                    selected = selectedKey == "t:${t.id}",
                    onClick = { selectedKey = "t:${t.id}" },
                )
            }
        }
    }
}

@Composable
private fun specLine(t: Truck, locale: java.util.Locale): String = stringResource(
    R.string.fc_tpl_truck_sub,
    formatMetersMin1(t.lengthMm, locale),
    formatMetersMin1(t.widthMm, locale),
    formatMetersMin1(t.heightMm, locale),
    formatThousands(t.maxLoadKg, locale),
) + if (t.widthMm > 2550) " · " + stringResource(R.string.fc_refrigerated_note) else ""

@Composable
private fun TruckRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    val c = FcTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(FcShapes.md)
            .background(if (selected) c.primaryContainer else c.bgRaised)
            .then(if (selected) Modifier.border(BorderStroke(1.5.dp, c.borderStrong), FcShapes.md) else Modifier)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(start = 12.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(c.bgSurface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(FcIcons.Truck, contentDescription = null, tint = c.onPrimaryContainer, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = FcType.titleS, color = if (selected) c.onPrimaryContainer else c.textPrimary, maxLines = 1)
            Text(subtitle, style = FcType.bodyS, color = c.textSecondary, maxLines = 1)
        }
        if (selected) {
            Icon(FcIcons.Check, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(22.dp))
        }
    }
}
