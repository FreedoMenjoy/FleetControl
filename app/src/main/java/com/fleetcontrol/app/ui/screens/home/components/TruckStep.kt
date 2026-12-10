package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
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
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.formatDecimal1
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.truckDisplayName
import com.fleetcontrol.app.ui.common.visible
import com.fleetcontrol.app.ui.components.FcAxleCard
import com.fleetcontrol.app.ui.components.FcBanner
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcCard
import com.fleetcontrol.app.ui.components.FcCardHead
import com.fleetcontrol.app.ui.components.FcChip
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
    onApplyTruck: () -> Unit,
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
                featuredTrucks.forEach { preset ->
                    FcChip(
                        label = truckDisplayName(ctx, preset.name),
                        selected = !customSelected && truck.name == preset.name,
                        onClick = { onPickPreset(preset) },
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

    val length = form.length.toDoubleLoose()
    val width = form.width.toDoubleLoose()
    val height = form.height.toDoubleLoose()
    val volumeText = if (length != null && width != null && height != null) {
        formatDecimal1(length * width * height, locale)
    } else {
        "—"
    }

    FcCard(
        Modifier.fillMaxWidth(),
        isError = form.submitted && (form.lengthIssue() != null || form.widthIssue() != null || form.heightIssue() != null || form.loadIssue() != null),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FcCardHead(
                title = stringResource(R.string.fc_home_dims_title),
                subtitle = stringResource(R.string.fc_home_dims_sub),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FcTextField(
                    stringResource(R.string.fc_kv_length), form.length, { form.length = it; onEdit() },
                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                    keyboardType = KeyboardType.Decimal,
                    error = form.lengthIssue().visible(form.submitted)?.asString(),
                )
                FcTextField(
                    stringResource(R.string.fc_kv_width), form.width, { form.width = it; onEdit() },
                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                    keyboardType = KeyboardType.Decimal,
                    error = form.widthIssue().visible(form.submitted)?.asString(),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FcTextField(
                    stringResource(R.string.fc_kv_height), form.height, { form.height = it; onEdit() },
                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_m),
                    keyboardType = KeyboardType.Decimal,
                    error = form.heightIssue().visible(form.submitted)?.asString(),
                )
                FcTextField(
                    stringResource(R.string.fc_kv_payload), form.load, { form.load = it; onEdit() },
                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_kg),
                    keyboardType = KeyboardType.Decimal,
                    error = form.loadIssue().visible(form.submitted)?.asString(),
                )
            }
            if (width != null && (width * 1000).roundToInt() > TruckLimits.REFRIGERATED_WIDTH_MM) {
                FcBanner(
                    title = stringResource(R.string.fc_refrigerated_note),
                    body = stringResource(R.string.fc_refrigerated_note_body),
                )
            }
            FcSummaryTile(
                label = stringResource(R.string.fc_kv_volume),
                value = stringResource(R.string.fc_unit_m3, volumeText),
            )
            if (form.axleRows.isEmpty()) {
                FcButton(
                    text = stringResource(R.string.fc_apply),
                    onClick = onApplyTruck,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (form.axleRows.isNotEmpty()) {
        val gapCm = form.cabinGap.toDoubleLoose()?.times(100.0)
        FcCard(
            Modifier.fillMaxWidth(),
            isError = form.submitted && (form.cabinLengthIssue() != null || form.cabinGapIssue() != null),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.fc_home_cabin_title), style = FcType.titleS, color = c.textPrimary)
                    Row(
                        Modifier.clickable(role = Role.Button, onClick = onAxleHelp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(FcIcons.Ruler, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
                        Text(stringResource(R.string.fc_home_axles_howto), style = FcType.labelM, color = c.primary)
                    }
                }
                Text(stringResource(R.string.fc_home_cabin_sub), style = FcType.bodyS, color = c.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FcTextField(
                        stringResource(R.string.fc_home_cabin_length), form.cabinLength,
                        { form.updateCabinLength(it); onEdit() }, Modifier.weight(1f),
                        unit = stringResource(R.string.fc_unit_short_m), keyboardType = KeyboardType.Decimal,
                        error = form.cabinLengthIssue().visible(form.submitted)?.asString(),
                    )
                    FcTextField(
                        stringResource(R.string.fc_home_cabin_gap), gapCm?.let { formatDecimal1(it, locale) }.orEmpty(),
                        { value -> form.updateCabinGap(value.toDoubleLoose()?.div(100.0)?.toString().orEmpty()); onEdit() },
                        Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_cm),
                        keyboardType = KeyboardType.Decimal,
                        error = form.cabinGapIssue().visible(form.submitted)?.asString(),
                    )
                }
            }
        }
    }

    FcCard(
        Modifier.fillMaxWidth(),
        isError = form.submitted && ((form.axleRows.isNotEmpty() && form.axleRows.size < 2) ||
            form.axleRows.indices.any { form.positionIssue(it) != null || form.emptyIssue(it) != null || form.maxIssue(it) != null }),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.fc_home_axles_title), style = FcType.titleS, color = c.textPrimary)
                Text(stringResource(R.string.fc_home_axles_sub), style = FcType.bodyS, color = c.textSecondary)
            }

            if (form.axleRows.isEmpty()) {
                FcBanner(
                    title = stringResource(R.string.fc_home_axles_none_title),
                    body = stringResource(R.string.fc_home_axles_none_body),
                )
                FcButton(
                    text = stringResource(R.string.fc_axle_add),
                    onClick = {
                        repeat(2) { if (form.axleRows.size < AxleLimits.MAX_AXLES) form.axleRows.add(AxleDraft()) }
                        onEdit()
                    },
                    style = FcButtonStyle.Tonal,
                    icon = FcIcons.Plus,
                    enabled = form.axleRows.size < AxleLimits.MAX_AXLES,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                if (form.submitted && form.axleRows.size < 2) {
                    Text(stringResource(R.string.fc_err_axles_min), style = FcType.bodyS, color = c.danger)
                }
                form.axleRows.forEachIndexed { index, row ->
                    key(index) {
                        FcAxleCard(
                            number = index + 1,
                            draft = row,
                            canDelete = form.axleRows.size > 2,
                            positionError = form.positionIssue(index).visible(form.submitted)?.asString(),
                            emptyError = form.emptyIssue(index).visible(form.submitted)?.asString(),
                            maxError = form.maxIssue(index).visible(form.submitted)?.asString(),
                            onChange = { form.axleRows[index] = it; onEdit() },
                            onDelete = { form.axleRows.removeAt(index); onEdit() },
                        )
                    }
                }
            }
            if (form.axleRows.isNotEmpty()) {
                FcButton(
                    text = stringResource(R.string.fc_apply),
                    onClick = onApplyTruck,
                    modifier = Modifier.fillMaxWidth(),
                )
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
