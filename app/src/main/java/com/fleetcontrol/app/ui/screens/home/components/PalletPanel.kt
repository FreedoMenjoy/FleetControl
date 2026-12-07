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
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.PalletRules
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.fullLabelRes
import com.fleetcontrol.app.ui.common.shortLabelRes
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.visible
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
) {
    val locale = LocalAppLocale.current
    val rules = remember(locale) { PalletRules(locale) }

    var type by remember { mutableStateOf(PalletType.EURO) }
    var length by remember { mutableStateOf("1000") }
    var width by remember { mutableStateOf("600") }
    var height by remember { mutableStateOf("1500") }
    var weight by remember { mutableStateOf("500") }
    var quantity by remember { mutableStateOf("10") }
    var submitted by remember { mutableStateOf(false) }
    val stacking = remember { StackingFormState() }
    var templateMenu by remember { mutableStateOf(false) }
    var pendingTemplate by remember { mutableStateOf<PendingPalletTemplate?>(null) }
    val prefix = stringResource(R.string.fc_default_template_prefix)

    val custom = type == PalletType.CUSTOM
    val lengthIssue = if (custom) rules.length.check(length) else null
    val widthIssue = if (custom) rules.width.check(width) else null
    val heightIssue = rules.height.check(height)
    val weightIssue = rules.weight.check(weight)
    val quantityIssue = rules.quantity.check(quantity)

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

            if (custom) {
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
                    NumberField(
                        stringResource(R.string.fc_field_length_mm), length, { length = it }, Modifier.weight(1f),
                        errorText = lengthIssue.visible(submitted)?.asString(), integerOnly = true,
                    )
                    NumberField(
                        stringResource(R.string.fc_field_width_mm), width, { width = it }, Modifier.weight(1f),
                        errorText = widthIssue.visible(submitted)?.asString(), integerOnly = true,
                    )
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
                NumberField(
                    stringResource(R.string.fc_field_height_mm), height, { height = it }, Modifier.weight(1f),
                    errorText = heightIssue.visible(submitted)?.asString(), integerOnly = true,
                )
                NumberField(
                    stringResource(R.string.fc_field_weight_kg), weight, { weight = it }, Modifier.weight(1f),
                    KeyboardType.Decimal, weightIssue.visible(submitted)?.asString(),
                )
                NumberField(
                    stringResource(R.string.fc_field_quantity), quantity, { quantity = it }, Modifier.weight(1f),
                    errorText = quantityIssue.visible(submitted)?.asString(), integerOnly = true,
                )
            }

            StackingFields(stacking, weightKg = weight.toDoubleLoose(), rules = rules)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    submitted = true
                    val stackingOk = stacking.isValid(rules)
                    val fieldsOk = listOf(lengthIssue, widthIssue, heightIssue, weightIssue, quantityIssue).all { it == null }
                    if (fieldsOk && stackingOk) {
                        val pallet = if (custom) {
                            Pallet(PalletType.CUSTOM, length.trim().toInt(), width.trim().toInt())
                        } else {
                            Pallet.standard(type)
                        }
                        onAdd(
                            CargoItem(
                                pallet = pallet,
                                quantity = quantity.trim().toInt(),
                                heightMm = height.trim().toInt(),
                                weightKg = weight.toDoubleLoose() ?: 0.0,
                                stacking = stacking.buildRule(),
                                canBePlacedOnTop = stacking.buildCanBeOnTop(),
                            )
                        )
                    }
                }) { Text(stringResource(R.string.fc_add_cargo)) }

                if (custom) {
                    OutlinedButton(onClick = {
                        submitted = true
                        val stackingOk = stacking.isValid(rules)
                        val optionalHeight = rules.height.copy(optional = true).check(height)
                        val optionalWeight = rules.weight.copy(optional = true).check(weight)
                        val ok = lengthIssue == null && widthIssue == null && optionalHeight == null && optionalWeight == null
                        if (ok && stackingOk) {
                            pendingTemplate = PendingPalletTemplate(
                                lengthMm = length.trim().toInt(),
                                widthMm = width.trim().toInt(),
                                heightMm = height.trim().toIntOrNull(),
                                weightKg = weight.toDoubleLoose(),
                                stacking = stacking.buildRule(),
                                canBePlacedOnTop = stacking.buildCanBeOnTop(),
                            )
                        }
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
