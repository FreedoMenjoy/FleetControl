package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.Pallet
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.PalletType
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.ui.common.UiText
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.PalletRules
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.fullLabelRes
import com.fleetcontrol.app.ui.common.optionalNonNegativeDouble
import com.fleetcontrol.app.ui.common.optionalPositiveInt
import com.fleetcontrol.app.ui.common.requireNonNegativeDouble
import com.fleetcontrol.app.ui.common.requirePositiveInt
import com.fleetcontrol.app.ui.common.shortLabelRes
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.toUiText
import com.fleetcontrol.app.ui.components.NameDialog
import com.fleetcontrol.app.ui.components.NumberField
import com.fleetcontrol.app.ui.components.SelectButton
import com.fleetcontrol.app.ui.components.forms.StackingFields
import com.fleetcontrol.app.ui.components.forms.StackingFormState

private class PendingPalletTemplate(
    val lengthMm: Int,
    val widthMm: Int,
    val heightMm: Int?,
    val weightKg: Double?,
    val stacking: StackingRule?,
    val canBePlacedOnTop: Boolean,
)

@Composable
fun PalletPanel(
    palletTemplates: List<PalletTemplate>,
    onAdd: (CargoItem) -> Unit,
    onSaveTemplate: (
        name: String, lengthMm: Int, widthMm: Int, heightMm: Int?, weightKg: Double?,
        stacking: StackingRule?, canBePlacedOnTop: Boolean,
    ) -> Unit,
    onError: (UiText) -> Unit,
) {
    var type by remember { mutableStateOf(PalletType.EURO) }
    var length by remember { mutableStateOf("1000") }
    var width by remember { mutableStateOf("600") }
    var height by remember { mutableStateOf("1500") }
    var weight by remember { mutableStateOf("500") }
    var quantity by remember { mutableStateOf("10") }
    val stacking = remember { StackingFormState() }
    var templateMenu by remember { mutableStateOf(false) }
    var pendingTemplate by remember { mutableStateOf<PendingPalletTemplate?>(null) }
    val prefix = stringResource(R.string.fc_default_template_prefix)
    val appLocale = LocalAppLocale.current
    val palletRules = remember(appLocale) { PalletRules(appLocale) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.fc_pallets_title), style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PalletType.values().forEach { option ->
                    SelectButton(
                        text = stringResource(option.shortLabelRes()),
                        selected = type == option,
                        onClick = { type = option },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (type == PalletType.CUSTOM) {
                Box {
                    OutlinedButton(onClick = { templateMenu = true }) {
                        Text(stringResource(R.string.fc_from_template) + "  ▾")
                    }
                    DropdownMenu(expanded = templateMenu, onDismissRequest = { templateMenu = false }) {
                        if (palletTemplates.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.fc_no_templates_short)) },
                                onClick = { templateMenu = false },
                                enabled = false,
                            )
                        }
                        palletTemplates.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.name) },
                                onClick = {
                                    templateMenu = false
                                    length = t.lengthMm.toString()
                                    width = t.widthMm.toString()
                                    t.heightMm?.let { height = it.toString() }
                                    t.weightKg?.let { weight = formatKg(it) }
                                    stacking.load(t.stacking, t.canBePlacedOnTop)
                                },
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField(stringResource(R.string.fc_field_length_mm), length, { length = it }, Modifier.weight(1f))
                    NumberField(stringResource(R.string.fc_field_width_mm), width, { width = it }, Modifier.weight(1f))
                }
            } else {
                Text(
                    stringResource(
                        R.string.fc_pallet_standard_size,
                        stringResource(type.fullLabelRes()), type.standardLengthMm ?: 0, type.standardWidthMm ?: 0,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(stringResource(R.string.fc_field_height_mm), height, { height = it }, Modifier.weight(1f))
                NumberField(stringResource(R.string.fc_field_weight_kg), weight, { weight = it }, Modifier.weight(1f), KeyboardType.Decimal)
                NumberField(stringResource(R.string.fc_field_quantity), quantity, { quantity = it }, Modifier.weight(1f))
            }

            StackingFields(stacking, weightKg = weight.toDoubleLoose(), rules = palletRules)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    runCatching {
                        val pallet = if (type == PalletType.CUSTOM) {
                            Pallet(
                                PalletType.CUSTOM,
                                length.requirePositiveInt(R.string.fc_err_pallet_length),
                                width.requirePositiveInt(R.string.fc_err_pallet_width),
                            )
                        } else Pallet.standard(type)
                        CargoItem(
                            pallet = pallet,
                            quantity = quantity.requirePositiveInt(R.string.fc_err_quantity),
                            heightMm = height.requirePositiveInt(R.string.fc_err_pallet_height),
                            weightKg = weight.requireNonNegativeDouble(R.string.fc_err_weight),
                            stacking = stacking.buildRule(),
                            canBePlacedOnTop = stacking.buildCanBeOnTop(),
                        )
                    }.onSuccess(onAdd).onFailure { onError(it.toUiText()) }
                }) { Text(stringResource(R.string.fc_add_cargo)) }

                if (type == PalletType.CUSTOM) {
                    OutlinedButton(onClick = {
                        runCatching {
                            PendingPalletTemplate(
                                lengthMm = length.requirePositiveInt(R.string.fc_err_pallet_length),
                                widthMm = width.requirePositiveInt(R.string.fc_err_pallet_width),
                                heightMm = height.optionalPositiveInt(R.string.fc_err_pallet_height),
                                weightKg = weight.optionalNonNegativeDouble(R.string.fc_err_weight),
                                stacking = stacking.buildRule(),
                                canBePlacedOnTop = stacking.buildCanBeOnTop(),
                            )
                        }.onSuccess { pendingTemplate = it }.onFailure { onError(it.toUiText()) }
                    }) { Text(stringResource(R.string.fc_save_template)) }
                }
            }
        }
    }

    pendingTemplate?.let { p ->
        NameDialog(
            title = stringResource(R.string.fc_template_name_title),
            hint = stringResource(R.string.fc_template_name_hint, prefix),
            onConfirm = { name ->
                onSaveTemplate(name, p.lengthMm, p.widthMm, p.heightMm, p.weightKg, p.stacking, p.canBePlacedOnTop)
                pendingTemplate = null
            },
            onDismiss = { pendingTemplate = null },
        )
    }
}
