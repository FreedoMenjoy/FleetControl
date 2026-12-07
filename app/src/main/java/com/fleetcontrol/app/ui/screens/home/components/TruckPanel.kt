package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckCatalog
import com.fleetcontrol.app.domain.model.PresetNames
import com.fleetcontrol.app.ui.common.UiText
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.truckDisplayName
import com.fleetcontrol.app.ui.components.NameDialog
import com.fleetcontrol.app.ui.components.TruckSpec
import com.fleetcontrol.app.ui.components.forms.TruckFormFields
import com.fleetcontrol.app.ui.components.forms.rememberTruckFormState

@Composable
fun TruckPanel(
    truck: Truck,
    isCustom: Boolean,
    catalog: TruckCatalog,
    errorText: UiText?,
    onSelectPreset: (Truck) -> Unit,
    onSelectCustomTruck: () -> Unit,
    onCopyToCustom: (Truck) -> Unit,
    onApplyCustom: (Truck) -> Unit,
    onSaveTemplate: (name: String, truck: Truck) -> Unit,
) {
    var allVehiclesOpen by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.fc_truck_title), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isCustom) stringResource(R.string.fc_truck_custom) else truckDisplayName(LocalContext.current, truck.name),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                )
                OutlinedButton(onClick = { allVehiclesOpen = true }) {
                    Text(stringResource(R.string.fc_all_trucks))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.fc_frequently_used), style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = onSelectCustomTruck,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.fc_truck_custom))
                    }
                    catalog.readyTemplates
                        .filter { it.name in setOf(PresetNames.GAZELLE, PresetNames.SEMI, PresetNames.TRUCK_5T) }
                        .sortedBy { preset ->
                            when (preset.name) {
                                PresetNames.GAZELLE -> 0
                                PresetNames.SEMI -> 1
                                PresetNames.TRUCK_5T -> 2
                                else -> 3
                            }
                        }
                        .forEach { recent ->
                            OutlinedButton(
                                onClick = { onSelectPreset(recent) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(truckDisplayName(LocalContext.current, recent.name))
                            }
                        }
                }
            }

            if (isCustom) {
                CustomTruckEditor(truck, onApplyCustom, onSaveTemplate)
            } else {
                TruckSpec(truck)
                OutlinedButton(
                    onClick = { onCopyToCustom(truck) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.fc_truck_custom))
                }
            }

            if (errorText != null) {
                Text(errorText.asString(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    if (allVehiclesOpen) {
        TruckCatalogDialog(
            catalog = catalog,
            selectedTruck = truck,
            onDismiss = { allVehiclesOpen = false },
            onApply = {
                onSelectPreset(it)
                allVehiclesOpen = false
            },
            onEditAsOwn = {
                onCopyToCustom(it)
                allVehiclesOpen = false
            },
        )
    }
}

@Composable
private fun TruckCatalogDialog(
    catalog: TruckCatalog,
    selectedTruck: Truck,
    onDismiss: () -> Unit,
    onApply: (Truck) -> Unit,
    onEditAsOwn: (Truck) -> Unit,
) {
    val context = LocalContext.current
    var ownTab by remember { mutableStateOf(false) }
    val trucks = if (ownTab) catalog.ownTemplates.map { it.toTruck() } else catalog.readyTemplates
    var selected by remember(selectedTruck) {
        mutableStateOf(if (selectedTruck in trucks) selectedTruck else trucks.firstOrNull() ?: selectedTruck)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.fc_all_trucks),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        "×",
                        modifier = Modifier.clickable(onClick = onDismiss).padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (ownTab) {
                        OutlinedButton(onClick = { ownTab = false; selected = catalog.readyTemplates.firstOrNull() ?: selected }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.fc_ready_trucks))
                        }
                        Button(onClick = { ownTab = true; selected = catalog.ownTemplates.firstOrNull()?.toTruck() ?: selected }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.fc_own_trucks))
                        }
                    } else {
                        Button(onClick = { ownTab = false; selected = catalog.readyTemplates.firstOrNull() ?: selected }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.fc_ready_trucks))
                        }
                        OutlinedButton(onClick = { ownTab = true; selected = catalog.ownTemplates.firstOrNull()?.toTruck() ?: selected }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.fc_own_trucks))
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    if (trucks.isEmpty()) {
                        Text(
                            stringResource(R.string.fc_truck_templates_empty),
                            modifier = Modifier.padding(vertical = 18.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        trucks.forEach { option ->
                            val active = option == selected
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable { selected = option },
                                shape = MaterialTheme.shapes.large,
                                color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (active) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            ) {
                                Column(Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                                    Text(
                                        truckDisplayName(context, option.name),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        "${"%.1f".format(option.lengthMm / 1000f)} × ${"%.2f".format(option.widthMm / 1000f)} × ${"%.2f".format(option.heightMm / 1000f)} м · ${option.maxLoadKg.toInt()} кг",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onEditAsOwn(selected) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.fc_truck_copy_to_custom))
                    }
                    Button(
                        onClick = { onApply(selected) },
                        modifier = Modifier.weight(1f),
                        enabled = trucks.isNotEmpty(),
                    ) {
                        Text(stringResource(R.string.fc_apply))
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomTruckEditor(
    truck: Truck,
    onApply: (Truck) -> Unit,
    onSaveTemplate: (name: String, truck: Truck) -> Unit,
) {
    val form = rememberTruckFormState(truck)
    var pendingTemplateTruck by remember { mutableStateOf<Truck?>(null) }
    val prefix = stringResource(R.string.fc_default_template_prefix)

    TruckFormFields(form)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { if (form.isValid()) onApply(form.build()) }) {
            Text(stringResource(R.string.fc_apply))
        }
        OutlinedButton(onClick = { if (form.isValid()) pendingTemplateTruck = form.build() }) {
            Text(stringResource(R.string.fc_save_template))
        }
    }

    pendingTemplateTruck?.let { built ->
        NameDialog(
            title = stringResource(R.string.fc_template_name_title),
            hint = stringResource(R.string.fc_template_name_hint, prefix),
            onConfirm = { name ->
                onSaveTemplate(name, built)
                pendingTemplateTruck = null
            },
            onDismiss = { pendingTemplateTruck = null },
        )
    }
}
