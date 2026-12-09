package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.AxleLimits
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckLimits
import com.fleetcontrol.app.domain.model.TruckPresets
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.formatDecimal1
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatMeters
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.truckDisplayName
import com.fleetcontrol.app.ui.components.FcAxleCard
import com.fleetcontrol.app.ui.components.FcBanner
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcCard
import com.fleetcontrol.app.ui.components.FcCardHead
import com.fleetcontrol.app.ui.components.FcChip
import com.fleetcontrol.app.ui.components.FcSegmented
import com.fleetcontrol.app.ui.components.FcSummaryTile
import com.fleetcontrol.app.ui.components.FcTextField
import com.fleetcontrol.app.ui.components.forms.AxleDraft
import com.fleetcontrol.app.ui.components.forms.TruckFormState
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TruckStep(
    truck: Truck,
    isCustom: Boolean,
    edited: Boolean,
    form: TruckFormState,
    onEdit: () -> Unit,
    onPickPreset: (Truck) -> Unit,
    onPickCustom: () -> Unit,
    onAllTrucks: () -> Unit,
    onToCargo: () -> Unit,
    onSaveTemplate: () -> Unit,
    onAxleHelp: () -> Unit,
    onApplyBody: () -> Unit,
    onApplyCabin: () -> Unit,
) {
    val c = FcTheme.colors
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current
    val customSelected = edited || isCustom

    FcCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FcCardHead(
                title = stringResource(R.string.fc_home_machine_title),
                subtitle = stringResource(R.string.fc_home_machine_sub),
                trailing = {
                    FcButton(
                        text = stringResource(R.string.fc_home_all_trucks),
                        onClick = onAllTrucks,
                        style = FcButtonStyle.Ghost,
                    )
                },
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val featuredNames = listOf("Газель", "Фура 13,6 м", "Грузовик 5 т")
                val featuredTrucks = featuredNames.mapNotNull { name ->
                    TruckPresets.all.firstOrNull { it.name == name }
                }
                featuredTrucks.forEach { p ->
                    FcChip(
                        label = truckDisplayName(ctx, p.name),
                        selected = !customSelected && truck.name == p.name,
                        onClick = { onPickPreset(p) },
                    )
                }
                FcChip(
                    label = stringResource(R.string.fc_home_chip_custom),
                    selected = customSelected,
                    onClick = onPickCustom,
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(FcShapes.md)
                    .background(c.bgRaised)
                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.fc_home_skip_text),
                    style = FcType.bodyS,
                    color = c.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                FcButton(
                    text = stringResource(R.string.fc_home_to_cargo),
                    onClick = onToCargo,
                    style = FcButtonStyle.Ghost,
                    icon = FcIcons.ChevronRight,
                )
            }
        }
    }

    val l = form.length.toDoubleLoose()
    val w = form.width.toDoubleLoose()
    val h = form.height.toDoubleLoose()
    val loadValue = form.load.toDoubleLoose()
    val lengthError = when {
        l != null && (l * 1000).roundToInt() < TruckLimits.MIN_LENGTH_MM -> stringResource(R.string.fc_err_min_m, formatMeters(TruckLimits.MIN_LENGTH_MM, locale))
        l != null && (l * 1000).roundToInt() > TruckLimits.MAX_LENGTH_MM -> stringResource(R.string.fc_pdd_max_m, formatMeters(TruckLimits.MAX_LENGTH_MM, locale))
        else -> null
    }
    val widthError = when {
        w != null && (w * 1000).roundToInt() < TruckLimits.MIN_WIDTH_MM -> stringResource(R.string.fc_err_min_m, formatMeters(TruckLimits.MIN_WIDTH_MM, locale))
        w != null && (w * 1000).roundToInt() > TruckLimits.MAX_WIDTH_MM -> stringResource(R.string.fc_pdd_max_m, formatMeters(TruckLimits.MAX_WIDTH_MM, locale))
        else -> null
    }
    val heightError = when {
        h != null && (h * 1000).roundToInt() < TruckLimits.MIN_HEIGHT_MM -> stringResource(R.string.fc_err_min_m, formatMeters(TruckLimits.MIN_HEIGHT_MM, locale))
        h != null && (h * 1000).roundToInt() > TruckLimits.MAX_HEIGHT_MM -> stringResource(R.string.fc_pdd_max_m, formatMeters(TruckLimits.MAX_HEIGHT_MM, locale))
        else -> null
    }
    val loadError = when {
        loadValue != null && loadValue < TruckLimits.MIN_LOAD_KG -> stringResource(R.string.fc_err_min_kg, formatKg(TruckLimits.MIN_LOAD_KG))
        loadValue != null && loadValue > TruckLimits.MAX_LOAD_KG -> stringResource(R.string.fc_pdd_max_t, formatKg(TruckLimits.MAX_LOAD_KG / 1000))
        else -> null
    }
    val volumeText = if (l != null && w != null && h != null) formatDecimal1(l * w * h, locale) else "—"

    FcCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FcCardHead(
                title = stringResource(R.string.fc_home_dims_title),
                subtitle = stringResource(R.string.fc_home_dims_sub),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FcTextField(
                    stringResource(R.string.fc_kv_length), form.length, { form.length = it; onEdit() },
                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                    keyboardType = KeyboardType.Decimal, error = lengthError,
                )
                FcTextField(
                    stringResource(R.string.fc_kv_width), form.width, { form.width = it; onEdit() },
                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                    keyboardType = KeyboardType.Decimal, error = widthError,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FcTextField(
                    stringResource(R.string.fc_kv_height), form.height, { form.height = it; onEdit() },
                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                    keyboardType = KeyboardType.Decimal, error = heightError,
                )
                FcTextField(
                    stringResource(R.string.fc_kv_payload), form.load, { form.load = it; onEdit() },
                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_kg),
                    keyboardType = KeyboardType.Decimal, error = loadError,
                )
            }
            if (w != null && (w * 1000).roundToInt() > TruckLimits.REFRIGERATED_WIDTH_MM) {
                FcBanner(
                    title = stringResource(R.string.fc_refrigerated_note),
                    body = stringResource(R.string.fc_refrigerated_note_body),
                )
            }
            FcSummaryTile(
                label = stringResource(R.string.fc_kv_volume),
                value = stringResource(R.string.fc_unit_m3, volumeText),
            )
            FcButton(
                text = stringResource(R.string.fc_apply),
                onClick = onApplyBody,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    val cabinLengthValue = form.cabinLength.toDoubleLoose()
    val cabinGapValue = form.cabinGap.toDoubleLoose()
    val cabinLengthError = if (cabinLengthValue != null && (cabinLengthValue * 1000).roundToInt() !in 1800..4000) {
        stringResource(R.string.fc_home_cabin_length_error)
    } else null
    // TruckFormState stores the gap in metres; this screen displays centimetres.
    val cabinGapCm = cabinGapValue?.times(100.0)
    val cabinGapError = if (cabinGapCm != null && cabinGapCm !in 2.0..200.0) {
        stringResource(R.string.fc_home_cabin_gap_error)
    } else null

    FcCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FcCardHead(
                title = stringResource(R.string.fc_home_cabin_title),
                subtitle = stringResource(R.string.fc_home_cabin_sub),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FcTextField(
                    stringResource(R.string.fc_home_cabin_length), form.cabinLength,
                    { form.updateCabinLength(it); onEdit() }, Modifier.weight(1f),
                    unit = stringResource(R.string.fc_unit_short_m),
                    keyboardType = KeyboardType.Decimal, error = cabinLengthError,
                )
                FcTextField(
                    stringResource(R.string.fc_home_cabin_gap),
                    cabinGapCm?.let { formatDecimal1(it, locale) }.orEmpty(),
                    { value ->
                        val metres = value.toDoubleLoose()?.div(100.0)
                        form.updateCabinGap(metres?.toString().orEmpty())
                        onEdit()
                    },
                    Modifier.weight(1f),
                    unit = stringResource(R.string.fc_unit_short_cm),
                    keyboardType = KeyboardType.Decimal, error = cabinGapError,
                )
            }
            FcButton(
                text = stringResource(R.string.fc_apply),
                onClick = onApplyCabin,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    FcCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.fc_home_axles_title), style = FcType.titleS, color = c.textPrimary)
                    Row(
                        Modifier.clickable(role = Role.Button, onClick = onAxleHelp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(FcIcons.Ruler, contentDescription = null, tint = c.primary, modifier = Modifier.size(20.dp))
                        Text(stringResource(R.string.fc_home_axles_howto), style = FcType.labelM, color = c.primary)
                    }
                }
                Text(stringResource(R.string.fc_home_axles_sub), style = FcType.bodyS, color = c.textSecondary)
            }

            if (form.axleRows.isEmpty()) {
                FcBanner(
                    title = stringResource(R.string.fc_home_axles_none_title),
                    body = stringResource(R.string.fc_home_axles_none_body),
                )
            } else {
                form.axleRows.forEachIndexed { index, row ->
                    FcAxleCard(
                        number = index + 1,
                        draft = row,
                        canDelete = form.axleRows.size > 2,
                        onChange = { form.axleRows[index] = it; onEdit() },
                        onDelete = { form.axleRows.removeAt(index); onEdit() },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FcButton(
                    text = stringResource(R.string.fc_axle_add),
                    onClick = {
                        repeat(if (form.axleRows.isEmpty()) 2 else 1) { if (form.axleRows.size < AxleLimits.MAX_AXLES) form.axleRows.add(AxleDraft()) }
                        onEdit()
                    },
                    style = FcButtonStyle.Tonal,
                    icon = FcIcons.Plus,
                    enabled = form.axleRows.size < AxleLimits.MAX_AXLES,
                    modifier = Modifier.weight(1f),
                )
                if (form.axleRows.isNotEmpty()) {
                    FcButton(
                        text = stringResource(R.string.fc_home_axles_clear),
                        onClick = { form.axleRows.clear(); onEdit() },
                        style = FcButtonStyle.Outline,
                    )
                }
            }
        }
    }

    FcButton(
        text = stringResource(R.string.fc_home_save_template),
        onClick = onSaveTemplate,
        style = FcButtonStyle.Outline,
        icon = FcIcons.Save,
        modifier = Modifier.fillMaxWidth(),
    )
}
