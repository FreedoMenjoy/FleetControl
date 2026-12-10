package com.fleetcontrol.app.ui.screens.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.ui.common.UiText
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.PalletRules
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.optionalNonNegativeDouble
import com.fleetcontrol.app.ui.common.optionalPositiveInt
import com.fleetcontrol.app.ui.common.requirePositiveInt
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.toUiText
import com.fleetcontrol.app.ui.components.NumberField
import com.fleetcontrol.app.ui.components.TimedErrorNotice
import com.fleetcontrol.app.ui.components.forms.StackingFields
import com.fleetcontrol.app.ui.components.forms.StackingFormState
import com.fleetcontrol.app.ui.components.forms.TruckFormFields
import com.fleetcontrol.app.ui.components.forms.rememberTruckFormState

@Composable
fun PalletTemplateDialog(
    initial: PalletTemplate?,
    onSave: (
        name: String, lengthMm: Int, widthMm: Int, heightMm: Int?, weightKg: Double?,
        stacking: StackingRule?, canBePlacedOnTop: Boolean,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    val prefix = stringResource(R.string.fc_default_template_prefix)
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var length by remember { mutableStateOf(initial?.lengthMm?.toString() ?: "") }
    var width by remember { mutableStateOf(initial?.widthMm?.toString() ?: "") }
    var height by remember { mutableStateOf(initial?.heightMm?.toString() ?: "") }
    var weight by remember { mutableStateOf(initial?.weightKg?.let { formatKg(it) } ?: "") }
    val stacking = remember { StackingFormState(initial?.stacking, initial?.canBePlacedOnTop ?: false) }
    val appLocale = LocalAppLocale.current
    val palletRules = remember(appLocale) { PalletRules(appLocale) }
    var error by remember { mutableStateOf<UiText?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(if (initial == null) R.string.fc_tpl_add_pallet else R.string.fc_tpl_edit_pallet))
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        hintLocales = LocaleList(Locale("ru"), Locale("en")),
                    ),
                    label = { Text(stringResource(R.string.fc_template_name_hint, prefix), maxLines = 1) },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField(stringResource(R.string.fc_field_length_mm_req), length, { length = it }, Modifier.weight(1f))
                    NumberField(stringResource(R.string.fc_field_width_mm_req), width, { width = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField(stringResource(R.string.fc_field_height_mm), height, { height = it }, Modifier.weight(1f))
                    NumberField(
                        stringResource(R.string.fc_field_weight_kg), weight, { weight = it },
                        Modifier.weight(1f), KeyboardType.Decimal,
                    )
                }
                StackingFields(stacking, weightKg = weight.toDoubleLoose(), rules = palletRules)
                TimedErrorNotice(error, onDismiss = { error = null })
            }
        },
        confirmButton = {
            Button(onClick = {
                runCatching {
                    val l = length.requirePositiveInt(R.string.fc_err_pallet_length)
                    val w = width.requirePositiveInt(R.string.fc_err_pallet_width)
                    val h = height.optionalPositiveInt(R.string.fc_err_pallet_height)
                    val wt = weight.optionalNonNegativeDouble(R.string.fc_err_weight)
                    onSave(name, l, w, h, wt, stacking.buildRule(), stacking.buildCanBeOnTop())
                }.onFailure { error = it.toUiText() }
            }) { Text(stringResource(R.string.fc_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_cancel)) } },
    )
}

@Composable
fun TruckTemplateDialog(
    initial: TruckTemplate?,
    onSave: (name: String, truck: Truck) -> Unit,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val prefix = stringResource(R.string.fc_default_template_prefix)
    var name by remember { mutableStateOf(initial?.name ?: "") }
    val startTruck = remember { initial?.toTruck() ?: Truck(lengthMm = 6000, widthMm = 2400, heightMm = 2400, maxLoadKg = 5000.0) }
    val form = rememberTruckFormState(startTruck)
    var error by remember { mutableStateOf<UiText?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(if (initial == null) R.string.fc_tpl_add_truck else R.string.fc_tpl_edit_truck))
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        hintLocales = LocaleList(Locale("ru"), Locale("en")),
                    ),
                    label = { Text(stringResource(R.string.fc_template_name_hint, prefix), maxLines = 1) },
                )
                TruckFormFields(form)
                TimedErrorNotice(error, onDismiss = { error = null })
            }
        },
        confirmButton = {
            Button(onClick = {
                runCatching {
                    val truck = form.build()
                    onSave(name, truck)
                }.onFailure { error = it.toUiText() }
            }) { Text(stringResource(R.string.fc_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_cancel)) } },
    )
}
