package com.fleetcontrol.app.ui.screens.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckLimits
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.UiText
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.formatDecimal1
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatMeters
import com.fleetcontrol.app.ui.common.optionalNonNegativeDouble
import com.fleetcontrol.app.ui.common.optionalPositiveInt
import com.fleetcontrol.app.ui.common.requirePositiveInt
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.toUiText
import com.fleetcontrol.app.ui.components.FcCard
import com.fleetcontrol.app.ui.components.FcActionTile
import com.fleetcontrol.app.ui.components.FcBottomSheet
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcSummaryTile
import com.fleetcontrol.app.ui.components.FcTextField
import com.fleetcontrol.app.ui.components.TimedErrorNotice
import com.fleetcontrol.app.ui.components.FcToggleRow
import com.fleetcontrol.app.ui.components.forms.StackingFormState
import com.fleetcontrol.app.ui.components.forms.rememberTruckFormState
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun PalletTemplateSheet(
    initial: PalletTemplate?,
    onSave: (
        name: String, lengthMm: Int, widthMm: Int, heightMm: Int?, weightKg: Double?,
        stacking: StackingRule?, canBePlacedOnTop: Boolean,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = FcTheme.colors
    val prefix = stringResource(R.string.fc_default_template_prefix)
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var length by remember { mutableStateOf(initial?.lengthMm?.toString() ?: "") }
    var width by remember { mutableStateOf(initial?.widthMm?.toString() ?: "") }
    var height by remember { mutableStateOf(initial?.heightMm?.toString() ?: "") }
    var weight by remember { mutableStateOf(initial?.weightKg?.let { formatKg(it) } ?: "") }
    val stacking = remember { StackingFormState(initial?.stacking, initial?.canBePlacedOnTop ?: false) }
    var error by remember { mutableStateOf<UiText?>(null) }

    FcBottomSheet(
        title = stringResource(R.string.fc_sheet_pallet_title),
        onDismiss = onDismiss,
        actions = {
            FcButton(
                text = stringResource(R.string.fc_save),
                onClick = {
                    runCatching {
                        val l = length.requirePositiveInt(R.string.fc_err_pallet_length)
                        val w = width.requirePositiveInt(R.string.fc_err_pallet_width)
                        val h = height.optionalPositiveInt(R.string.fc_err_pallet_height)
                        val wt = weight.optionalNonNegativeDouble(R.string.fc_err_weight)
                        onSave(name, l, w, h, wt, stacking.buildRule(), stacking.buildCanBeOnTop())
                    }.onFailure { error = it.toUiText() }
                },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        FcTextField(
            label = stringResource(R.string.fc_lbl_name),
            value = name,
            onValueChange = { name = it },
            keyboardType = KeyboardType.Text,
            placeholder = "$prefix N",
            modifier = Modifier.fillMaxWidthCompat(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FcTextField(
                stringResource(R.string.fc_kv_length), length, { length = it },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_mm),
            )
            FcTextField(
                stringResource(R.string.fc_kv_width), width, { width = it },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_mm),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FcTextField(
                stringResource(R.string.fc_kv_height), height, { height = it },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_mm),
            )
            FcTextField(
                stringResource(R.string.fc_lbl_weight_one), weight, { weight = it },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_kg),
                keyboardType = KeyboardType.Decimal,
            )
        }

        FcToggleRow(
            title = stringResource(R.string.fc_stack_toggle_title),
            hint = stringResource(R.string.fc_stack_toggle_hint),
            checked = stacking.stackable,
            onCheckedChange = { stacking.stackable = it },
        )
        if (stacking.stackable) {

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FcTextField(
                    stringResource(R.string.fc_lbl_top_load), stacking.topLoad, { stacking.topLoad = it },
                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_kg),
                    keyboardType = KeyboardType.Decimal,
                )
                FcTextField(
                    stringResource(R.string.fc_stack_tiers), stacking.maxTiers, { stacking.maxTiers = it },
                    Modifier.weight(1f),
                )
            }
            val top = stacking.topLoad.toDoubleLoose()
            val tiers = stacking.maxTiers.trim().toIntOrNull()
            val weightKg = weight.toDoubleLoose()
            if (weightKg != null && top != null && top > 0 && tiers != null && tiers >= 2) {
                val byWeight = if (weightKg > 0) 1 + floor(top / weightKg).toInt() else tiers
                val effective = minOf(tiers, byWeight)
                Text(
                    if (effective >= 2) stringResource(R.string.fc_stack_effective, effective)
                    else stringResource(R.string.fc_stack_effective_none),
                    style = FcType.bodyS,
                    color = c.textSecondary,
                )
            }
        } else {

            FcToggleRow(
                title = stringResource(R.string.fc_ontop_toggle_title),
                hint = stringResource(R.string.fc_ontop_toggle_hint),
                checked = stacking.canBeOnTop,
                onCheckedChange = { stacking.canBeOnTop = it },
            )
        }
        TimedErrorNotice(error, onDismiss = { error = null })
    }
}

@Composable
fun TruckTemplateSheet(
    initial: TruckTemplate?,
    onSave: (name: String, truck: Truck) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = FcTheme.colors
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current
    val prefix = stringResource(R.string.fc_default_template_prefix)
    var name by remember { mutableStateOf(initial?.name ?: "") }
    val startTruck = remember {
        initial?.toTruck() ?: Truck(lengthMm = 6000, widthMm = 2400, heightMm = 2400, maxLoadKg = 5000.0)
    }
    val form = rememberTruckFormState(startTruck)
    var error by remember { mutableStateOf<UiText?>(null) }
    var axlesOpen by remember { mutableStateOf(false) }

    val l = form.length.toDoubleLoose()
    val w = form.width.toDoubleLoose()
    val h = form.height.toDoubleLoose()
    val volumeText = if (l != null && w != null && h != null) formatDecimal1(l * w * h, locale) else "—"

    val lengthError = if (l != null && (l * 1000).roundToInt() > TruckLimits.MAX_LENGTH_MM) {
        stringResource(R.string.fc_pdd_max_m, formatMeters(TruckLimits.MAX_LENGTH_MM, locale))
    } else null
    val widthError = if (w != null && (w * 1000).roundToInt() > TruckLimits.MAX_WIDTH_MM) {
        stringResource(R.string.fc_pdd_max_m, formatMeters(TruckLimits.MAX_WIDTH_MM, locale))
    } else null
    val heightError = if (h != null && (h * 1000).roundToInt() > TruckLimits.MAX_HEIGHT_MM) {
        stringResource(R.string.fc_pdd_max_m, formatMeters(TruckLimits.MAX_HEIGHT_MM, locale))
    } else null
    val loadValue = form.load.toDoubleLoose()
    val loadError = if (loadValue != null && loadValue > TruckLimits.MAX_LOAD_KG) {
        stringResource(R.string.fc_pdd_max_t, formatKg(TruckLimits.MAX_LOAD_KG / 1000))
    } else null

    val axleCount = form.axleRows.size
    val axlesSubtitle = if (axleCount == 0) {
        stringResource(R.string.fc_axles_tile_none)
    } else {
        ctx.resources.getQuantityString(R.plurals.fc_axles_tile_count, axleCount, axleCount)
    }

    if (axlesOpen) {
        TruckAxlesSheet(form = form, templateName = name, onClose = { axlesOpen = false })
    } else FcBottomSheet(
        title = stringResource(R.string.fc_sheet_truck_title),
        onDismiss = onDismiss,
        actions = {
            FcButton(
                text = stringResource(R.string.fc_cancel),
                onClick = onDismiss,
                style = FcButtonStyle.Ghost,
                modifier = Modifier.weight(1f),
            )
            FcButton(
                text = stringResource(R.string.fc_save),
                onClick = {
                    runCatching {
                        val truck = form.build()
                        onSave(name, truck)
                    }.onFailure { error = it.toUiText() }
                },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        FcTextField(
            label = stringResource(R.string.fc_lbl_name_optional),
            value = name,
            onValueChange = { name = it },
            keyboardType = KeyboardType.Text,
            placeholder = "$prefix N",
            modifier = Modifier.fillMaxWidthCompat(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FcTextField(
                stringResource(R.string.fc_kv_length), form.length, { form.length = it },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                keyboardType = KeyboardType.Decimal, error = lengthError,
            )
            FcTextField(
                stringResource(R.string.fc_kv_width), form.width, { form.width = it },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                keyboardType = KeyboardType.Decimal, error = widthError,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FcTextField(
                stringResource(R.string.fc_kv_height), form.height, { form.height = it },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                keyboardType = KeyboardType.Decimal, error = heightError,
            )
            FcTextField(
                stringResource(R.string.fc_kv_payload), form.load, { form.load = it },
                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_kg),
                keyboardType = KeyboardType.Decimal, error = loadError,
            )
        }
        FcSummaryTile(
            label = stringResource(R.string.fc_kv_volume),
            value = stringResource(R.string.fc_unit_m3, volumeText),
        )
        FcCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(stringResource(R.string.fc_template_cabin_section), style = FcType.titleS, color = c.textPrimary)
                val cabinLengthValue = form.cabinLength.toDoubleLoose()
                val cabinGapValue = form.cabinGap.toDoubleLoose()
                // The form stores metres, while the field is labelled in centimetres.
                val cabinGapCm = cabinGapValue?.times(100.0)
                val cabinLengthError = if (cabinLengthValue != null && (cabinLengthValue * 1000).roundToInt() !in 1800..4000) {
                    stringResource(R.string.fc_home_cabin_length_error)
                } else null
                val cabinGapError = if (cabinGapCm != null && cabinGapCm !in 2.0..200.0) {
                    stringResource(R.string.fc_home_cabin_gap_error)
                } else null
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FcTextField(
                        stringResource(R.string.fc_home_cabin_length), form.cabinLength, { form.updateCabinLength(it) },
                        Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                        keyboardType = KeyboardType.Decimal, error = cabinLengthError,
                    )
                    FcTextField(
                        stringResource(R.string.fc_home_cabin_gap),
                        cabinGapCm?.let { formatDecimal1(it, locale) }.orEmpty(),
                        { value -> form.updateCabinGap(value.toDoubleLoose()?.div(100.0)?.toString().orEmpty()) },
                        Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_cm),
                        keyboardType = KeyboardType.Decimal, error = cabinGapError,
                    )
                }
            }
        }
        FcActionTile(
            title = stringResource(R.string.fc_axles_tile_title),
            subtitle = axlesSubtitle,
            actionText = stringResource(R.string.fc_tpl_edit),
            onAction = { axlesOpen = true },
        )
        TimedErrorNotice(error, onDismiss = { error = null })
    }
}

private fun Modifier.fillMaxWidthCompat(): Modifier = this.then(Modifier.fillMaxWidth())
