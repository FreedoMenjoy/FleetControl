package com.fleetcontrol.app.ui.components.forms

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.AxleLayout
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckLimits
import com.fleetcontrol.app.domain.model.AxleLimits
import com.fleetcontrol.app.ui.common.FieldIssue
import com.fleetcontrol.app.ui.common.FormError
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.TruckRules
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.formatDecimal1
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatMeters
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.uiText
import com.fleetcontrol.app.ui.common.visible
import com.fleetcontrol.app.ui.components.NumberField
import com.fleetcontrol.app.ui.components.SelectButton
import java.util.Locale
import kotlin.math.roundToInt

data class AxleDraft(
    val position: String = "",
    val wheelsPerSide: Int = 1,
    val emptyLoad: String = "0",
    val maxLoad: String = "",
)

private fun metersToMm(text: String): Int = ((text.toDoubleLoose() ?: error("invalid number")) * 1000).roundToInt()

class TruckFormState(truck: Truck, private val locale: Locale) {
    var length by mutableStateOf("")
    var width by mutableStateOf("")
    var height by mutableStateOf("")
    var load by mutableStateOf("")
    var cabinLength by mutableStateOf("1,8")
    var cabinGap by mutableStateOf("0,05")
    var cabinLengthMm by mutableIntStateOf(1800)
    var cabinGapMm by mutableIntStateOf(50)
    var submitted by mutableStateOf(false)

    fun updateCabinLength(value: String) {
        cabinLength = value
        value.toDoubleLoose()?.let { cabinLengthMm = (it * 1000).roundToInt() }
    }

    fun updateCabinGap(value: String) {
        cabinGap = value
        value.toDoubleLoose()?.let { cabinGapMm = (it * 1000).roundToInt() }
    }
    val axleRows = mutableStateListOf<AxleDraft>()
    private val rules = TruckRules(locale)

    init {
        fill(truck, locale)
    }

    fun fill(truck: Truck, locale: Locale) {
        length = formatMeters(truck.lengthMm, locale)
        width = formatMeters(truck.widthMm, locale)
        height = formatMeters(truck.heightMm, locale)
        load = formatKg(truck.maxLoadKg)
        cabinLength = formatMeters(truck.cabinLengthMm, locale)
        cabinGap = formatMeters(truck.cabinGapMm, locale)
        cabinLengthMm = truck.cabinLengthMm
        cabinGapMm = truck.cabinGapMm
        submitted = false
        axleRows.clear()
        truck.axles.forEachIndexed { i, axle ->
            axleRows.add(
                AxleDraft(
                    position = formatMeters(axle.positionMm, locale),
                    wheelsPerSide = axle.wheelsPerSide,
                    emptyLoad = formatKg(axle.emptyLoadKg),
                    maxLoad = formatKg(axle.maxLoadKg),
                )
            )
        }
    }

    fun lengthIssue(): FieldIssue? = rules.length.check(length)
    fun widthIssue(): FieldIssue? = rules.width.check(width)
    fun heightIssue(): FieldIssue? = rules.height.check(height)
    fun loadIssue(): FieldIssue? = rules.load.check(load)
    fun cabinLengthIssue(): FieldIssue? {
        val v = cabinLength.toDoubleLoose() ?: return FieldIssue(uiText(R.string.fc_err_required), false)
        return if (v !in 1.8..4.0) FieldIssue(uiText(R.string.fc_home_cabin_length_error), true) else null
    }
    fun cabinGapIssue(): FieldIssue? {
        val v = cabinGap.toDoubleLoose() ?: return FieldIssue(uiText(R.string.fc_err_required), false)
        return if (v !in 0.02..2.0) FieldIssue(uiText(R.string.fc_home_cabin_gap_error), true) else null
    }

    fun positionIssue(index: Int): FieldIssue? {
        val raw = axleRows[index].position.trim()
        if (raw.isBlank()) return FieldIssue(uiText(R.string.fc_err_required), false)
        val mm = raw.toDoubleLoose()?.let { (it * 1000).roundToInt() }
            ?: return FieldIssue(uiText(R.string.fc_err_required), false)
        val cabLen = cabinLength.toDoubleLoose()?.let { (it * 1000).roundToInt() } ?: 1800
        val cabGapMm = cabinGap.toDoubleLoose()?.let { (it * 1000).roundToInt() } ?: 50
        val firstMin = -(cabLen - 700)
        val firstMax = -(cabGapMm + AxleLimits.FIRST_AXLE_CLEARANCE_MM)
        if (index == 0 && mm !in firstMin..firstMax) {
            return FieldIssue(
                uiText(R.string.fc_axle_first_position_error, formatMeters(firstMin, locale), formatMeters(firstMax, locale)),
                true,
            )
        }
        if (index > 0) {
            val bodyLength = length.toDoubleLoose()?.let { (it * 1000).roundToInt() }
            if (mm < 0) return FieldIssue(uiText(R.string.fc_axle_body_position_negative_error), true)
            if (bodyLength != null && mm > bodyLength - AxleLimits.REAR_AXLE_END_CLEARANCE_MM) {
                return FieldIssue(
                    uiText(R.string.fc_axle_body_position_error, formatMeters(bodyLength - AxleLimits.REAR_AXLE_END_CLEARANCE_MM, locale)),
                    true,
                )
            }
            val previous = axleRows[index - 1].position.toDoubleLoose()?.let { (it * 1000).roundToInt() }
            if (previous != null && mm - previous !in AxleLimits.MIN_DISTANCE_MM..AxleLimits.MAX_DISTANCE_MM) {
                return FieldIssue(uiText(R.string.fc_axle_spacing_error), true)
            }
        }
        return null
    }

    fun emptyIssue(index: Int): FieldIssue? {
        val row = axleRows[index]
        rules.axleLoad.check(row.emptyLoad)?.let { return it }
        val empty = row.emptyLoad.toDoubleLoose()
        val max = row.maxLoad.toDoubleLoose()
        return if (empty != null && max != null && empty > max) {
            FieldIssue(uiText(R.string.fc_err_empty_gt_max, formatKg(max)), true)
        } else null
    }

    fun maxIssue(index: Int): FieldIssue? = rules.axleLoad.check(axleRows[index].maxLoad)

    fun isValid(): Boolean {
        submitted = true
        val cabinOk = axleRows.isEmpty() || (cabinLengthIssue() == null && cabinGapIssue() == null)
        val dimensionsOk = lengthIssue() == null && widthIssue() == null && heightIssue() == null && loadIssue() == null && cabinOk
        val axlesOk = (axleRows.isEmpty() || axleRows.size in 2..AxleLimits.MAX_AXLES) && axleRows.indices.all { positionIssue(it) == null && emptyIssue(it) == null && maxIssue(it) == null }
        return dimensionsOk && axlesOk
    }

    fun validateAxles() {
        submitted = true
        if (axleRows.isEmpty()) return
        if (axleRows.size < 2) throw FormError(uiText(R.string.fc_err_axles_min))
        if (axleRows.size > AxleLimits.MAX_AXLES) throw FormError(uiText(R.string.fc_axle_limit))
        if (cabinLengthIssue() != null || cabinGapIssue() != null || axleRows.indices.any {
                positionIssue(it) != null || emptyIssue(it) != null || maxIssue(it) != null
            }) {
            throw FormError(uiText(R.string.fc_err_check_values))
        }
        val entries = axleRows.map { row ->
            val position = row.position.toDoubleLoose() ?: throw FormError(uiText(R.string.fc_err_required))
            val empty = row.emptyLoad.toDoubleLoose() ?: throw FormError(uiText(R.string.fc_err_required))
            val max = row.maxLoad.toDoubleLoose() ?: throw FormError(uiText(R.string.fc_err_required))
            AxleLayout.Entry((position * 1000).roundToInt(), row.wheelsPerSide, empty, max)
        }
        AxleLayout.build(entries)
    }

    fun build(): Truck {
        if (!isValid()) throw FormError(uiText(R.string.fc_err_check_values))
        val axles = if (axleRows.isEmpty()) {
            emptyList()
        } else {
            AxleLayout.build(
                axleRows.map { row ->
                    AxleLayout.Entry(
                        positionMm = metersToMm(row.position),
                        wheelsPerSide = row.wheelsPerSide,
                        emptyLoadKg = row.emptyLoad.toDoubleLoose() ?: error("invalid number"),
                        maxLoadKg = row.maxLoad.toDoubleLoose() ?: error("invalid number"),
                    )
                },
            )
        }
        return Truck(
            lengthMm = metersToMm(length),
            widthMm = metersToMm(width),
            heightMm = metersToMm(height),
            maxLoadKg = load.toDoubleLoose() ?: error("invalid number"),
            name = null,
            axles = axles,
            cabinLengthMm = if (axleRows.isEmpty()) {
                cabinLength.toDoubleLoose()?.takeIf { it in 1.8..4.0 }?.let { (it * 1000).roundToInt() } ?: 1800
            } else metersToMm(cabinLength),
            cabinGapMm = if (axleRows.isEmpty()) {
                cabinGap.toDoubleLoose()?.takeIf { it in 0.02..2.0 }?.let { (it * 1000).roundToInt() } ?: 50
            } else metersToMm(cabinGap),
        )
    }
}

@Composable
fun rememberTruckFormState(truck: Truck): TruckFormState {
    val locale = LocalAppLocale.current
    return remember(truck, locale) { TruckFormState(truck, locale) }
}

@Composable
fun TruckFormFields(state: TruckFormState) {
    val locale = LocalAppLocale.current
    var helpOpen by remember { mutableStateOf(false) }

    val l = state.length.toDoubleLoose()
    val w = state.width.toDoubleLoose()
    val h = state.height.toDoubleLoose()
    val volumeText = if (l != null && w != null && h != null) formatDecimal1(l * w * h, locale) else "—"

    val lengthError = state.lengthIssue().visible(state.submitted)?.asString()
    val widthError = state.widthIssue().visible(state.submitted)?.asString()
    val heightError = state.heightIssue().visible(state.submitted)?.asString()
    val loadError = state.loadIssue().visible(state.submitted)?.asString()
    val widthNote = if (widthError == null && w != null && (w * 1000).roundToInt() > TruckLimits.REFRIGERATED_WIDTH_MM) {
        stringResource(R.string.fc_refrigerated_note)
    } else {
        null
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.fc_truck_internal_hint), style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                stringResource(R.string.fc_field_length_m), state.length, { state.length = it },
                Modifier.weight(1f), KeyboardType.Decimal, lengthError,
            )
            NumberField(
                stringResource(R.string.fc_field_width_m), state.width, { state.width = it },
                Modifier.weight(1f), KeyboardType.Decimal, widthError, widthNote,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                stringResource(R.string.fc_field_height_m), state.height, { state.height = it },
                Modifier.weight(1f), KeyboardType.Decimal, heightError,
            )
            NumberField(
                stringResource(R.string.fc_field_load_kg), state.load, { state.load = it },
                Modifier.weight(1f), KeyboardType.Decimal, loadError,
            )
        }
        Text(stringResource(R.string.fc_volume_auto, volumeText), style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.fc_cabin_parameters), style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                stringResource(R.string.fc_cabin_length), state.cabinLength, { state.cabinLength = it },
                Modifier.weight(1f), KeyboardType.Decimal, state.cabinLengthIssue().visible(state.submitted)?.asString(),
            )
            NumberField(
                stringResource(R.string.fc_cabin_gap), state.cabinGap, { state.cabinGap = it },
                Modifier.weight(1f), KeyboardType.Decimal, state.cabinGapIssue().visible(state.submitted)?.asString(),
            )
        }

        Text(stringResource(R.string.fc_axles_title), style = MaterialTheme.typography.titleSmall)
        if (state.axleRows.isEmpty()) {
            Text(stringResource(R.string.fc_axles_empty_hint), style = MaterialTheme.typography.bodySmall)
        } else {
            Text(stringResource(R.string.fc_axle_position_hint), style = MaterialTheme.typography.bodySmall)
        }

        state.axleRows.forEachIndexed { index, row ->
            AxleRow(
                number = index + 1,
                draft = row,
                canDelete = state.axleRows.size > 2,
                positionError = state.positionIssue(index).visible(state.submitted)?.asString(),
                emptyError = state.emptyIssue(index).visible(state.submitted)?.asString(),
                maxError = state.maxIssue(index).visible(state.submitted)?.asString(),
                onChange = { state.axleRows[index] = it },
                onDelete = { state.axleRows.removeAt(index) },
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = { repeat(if (state.axleRows.isEmpty()) 2 else 1) { state.axleRows.add(AxleDraft()) } },
                enabled = state.axleRows.size < AxleLimits.MAX_AXLES,
            ) { Text(stringResource(R.string.fc_axle_add)) }
            if (state.axleRows.isNotEmpty()) {
                TextButton(onClick = { state.axleRows.clear() }) { Text(stringResource(R.string.fc_axles_clear)) }
            }
            if (state.axleRows.size == AxleLimits.MAX_AXLES) {
                Text(stringResource(R.string.fc_axle_limit), style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = { helpOpen = true }) { Text(stringResource(R.string.fc_axle_howto)) }
        }
    }

    if (helpOpen) AxleHelpDialog(onDismiss = { helpOpen = false })
}

@Composable
private fun AxleRow(
    number: Int,
    draft: AxleDraft,
    canDelete: Boolean,
    positionError: String?,
    emptyError: String?,
    maxError: String?,
    onChange: (AxleDraft) -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.fc_axle_title, number),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            if (canDelete) TextButton(onClick = onDelete) { Text(stringResource(R.string.fc_delete)) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            NumberField(
                stringResource(R.string.fc_axle_field_position), draft.position,
                { onChange(draft.copy(position = it)) }, Modifier.weight(1f), KeyboardType.Decimal, positionError,
                allowNegative = number == 1,
            )
        }

        Text(stringResource(R.string.fc_axle_wheels_label), style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SelectButton(stringResource(R.string.fc_axle_wheels_1), draft.wheelsPerSide == 1, { onChange(draft.copy(wheelsPerSide = 1)) }, Modifier.weight(1f))
            SelectButton(stringResource(R.string.fc_axle_wheels_2), draft.wheelsPerSide == 2, { onChange(draft.copy(wheelsPerSide = 2)) }, Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                stringResource(R.string.fc_axle_field_empty), draft.emptyLoad,
                { onChange(draft.copy(emptyLoad = it)) }, Modifier.weight(1f), KeyboardType.Decimal, emptyError,
            )
            NumberField(
                stringResource(R.string.fc_axle_field_max), draft.maxLoad,
                { onChange(draft.copy(maxLoad = it)) }, Modifier.weight(1f), KeyboardType.Decimal, maxError,
            )
        }
    }
}
