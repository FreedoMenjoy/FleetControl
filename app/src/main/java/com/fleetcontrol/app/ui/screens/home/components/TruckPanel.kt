package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckPresets
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.UiText
import com.fleetcontrol.app.ui.common.toUiText
import com.fleetcontrol.app.ui.common.truckDisplayName
import com.fleetcontrol.app.ui.common.truckSpecLines
import com.fleetcontrol.app.ui.components.NameDialog
import com.fleetcontrol.app.ui.components.TruckSpec
import com.fleetcontrol.app.ui.components.forms.TruckFormFields
import com.fleetcontrol.app.ui.components.forms.rememberTruckFormState

@Composable
fun TruckPanel(
    truck: Truck,
    isCustom: Boolean,
    templates: List<TruckTemplate>,
    onSelectPreset: (Truck) -> Unit,
    onSelectCustom: () -> Unit,
    onCopyToCustom: () -> Unit,
    onApplyCustom: (Truck) -> Unit,
    onSaveTemplate: (name: String, truck: Truck) -> Unit,
    onError: (UiText) -> Unit,
) {
    val ctx = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.fc_truck_title), style = MaterialTheme.typography.titleMedium)

            Box {
                val label = if (isCustom) stringResource(R.string.fc_truck_custom) else truckDisplayName(ctx, truck.name)
                OutlinedButton(onClick = { menuOpen = true }) { Text("$label  ▾") }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    TruckPresets.all.forEach { preset ->
                        DropdownMenuItem(
                            text = { Text(truckDisplayName(ctx, preset.name)) },
                            onClick = { menuOpen = false; onSelectPreset(preset) },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.fc_truck_custom)) },
                        onClick = { menuOpen = false; onSelectCustom() },
                    )
                }
            }

            if (isCustom) {
                CustomTruckEditor(truck, templates, onApplyCustom, onSaveTemplate, onError)
            } else {
                TruckSpec(truck)
                OutlinedButton(onClick = onCopyToCustom) { Text(stringResource(R.string.fc_truck_copy_to_custom)) }
            }
        }
    }
}

@Composable
private fun CustomTruckEditor(
    truck: Truck,
    templates: List<TruckTemplate>,
    onApply: (Truck) -> Unit,
    onSaveTemplate: (name: String, truck: Truck) -> Unit,
    onError: (UiText) -> Unit,
) {
    val locale = LocalAppLocale.current
    val form = rememberTruckFormState(truck)
    var pendingTemplateTruck by remember { mutableStateOf<Truck?>(null) }
    var templateMenu by remember { mutableStateOf(false) }
    val prefix = stringResource(R.string.fc_default_template_prefix)

    fun build(): Result<Truck> = runCatching { form.build() }

    Box {
        OutlinedButton(onClick = { templateMenu = true }) { Text(stringResource(R.string.fc_from_template) + "  ▾") }
        DropdownMenu(expanded = templateMenu, onDismissRequest = { templateMenu = false }) {
            if (templates.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.fc_no_templates_short)) },
                    onClick = { templateMenu = false },
                    enabled = false,
                )
            }
            templates.forEach { t ->
                DropdownMenuItem(
                    text = { Text(t.name) },
                    onClick = {
                        templateMenu = false
                        form.fill(t.toTruck(), locale)
                    },
                )
            }
        }
    }

    TruckFormFields(form)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { build().onSuccess(onApply).onFailure { onError(it.toUiText()) } }) {
            Text(stringResource(R.string.fc_apply))
        }
        OutlinedButton(onClick = {
            build().onSuccess { pendingTemplateTruck = it }.onFailure { onError(it.toUiText()) }
        }) { Text(stringResource(R.string.fc_save_template)) }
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
