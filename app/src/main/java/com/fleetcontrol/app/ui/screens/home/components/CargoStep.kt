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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.PalletType
import com.fleetcontrol.app.domain.model.PalletLimits
import com.fleetcontrol.app.ui.common.PalletRules
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.visible
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.formatThousands
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.shortLabelRes
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcBottomSheet
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcCard
import com.fleetcontrol.app.ui.components.FcCardHead
import com.fleetcontrol.app.ui.components.FcChip
import com.fleetcontrol.app.ui.components.FcStepper
import com.fleetcontrol.app.ui.components.FcSummaryTile
import com.fleetcontrol.app.ui.components.FcTextField
import com.fleetcontrol.app.ui.components.FcToggleRow
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType
import kotlin.math.floor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CargoStep(
    form: CargoFormState,
    cargo: List<CargoItem>,
    palletTemplates: List<PalletTemplate>,
    onOpenList: () -> Unit,
    onSaveTemplate: () -> Unit,
) {
    val c = FcTheme.colors
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current
    val st = form.stacking
    val palletRules = remember(locale) { PalletRules(locale) }
    val topLoadError = st.topLoadIssue(palletRules).visible(st.submitted)?.asString()
    val tiersError = st.tiersIssue(palletRules).visible(st.submitted)?.asString()
    var templatePickerOpen by remember { mutableStateOf(false) }
    val palletLength = form.length.toIntOrNull()
    val palletWidth = form.width.toIntOrNull()
    val palletHeight = form.height.toIntOrNull()
    val palletWeight = form.weight.toDoubleLoose()
    val palletQuantity = form.quantity.toIntOrNull()
    val lengthError = if (form.type == PalletType.CUSTOM) when {
        form.submitted && palletLength == null -> stringResource(R.string.fc_err_required)
        palletLength != null && palletLength < PalletLimits.MIN_SIDE_MM -> stringResource(R.string.fc_err_min_mm, PalletLimits.MIN_SIDE_MM)
        palletLength != null && palletLength > PalletLimits.MAX_LENGTH_MM -> stringResource(R.string.fc_err_max_mm, PalletLimits.MAX_LENGTH_MM)
        else -> null
    } else null
    val widthError = if (form.type == PalletType.CUSTOM) when {
        form.submitted && palletWidth == null -> stringResource(R.string.fc_err_required)
        palletWidth != null && palletWidth < PalletLimits.MIN_SIDE_MM -> stringResource(R.string.fc_err_min_mm, PalletLimits.MIN_SIDE_MM)
        palletWidth != null && palletWidth > PalletLimits.MAX_WIDTH_MM -> stringResource(R.string.fc_err_max_mm, PalletLimits.MAX_WIDTH_MM)
        else -> null
    } else null
    val heightError = when {
        form.submitted && palletHeight == null -> stringResource(R.string.fc_err_required)
        palletHeight != null && palletHeight < PalletLimits.MIN_HEIGHT_MM -> stringResource(R.string.fc_err_min_mm, PalletLimits.MIN_HEIGHT_MM)
        palletHeight != null && palletHeight > PalletLimits.MAX_HEIGHT_MM -> stringResource(R.string.fc_err_max_mm, PalletLimits.MAX_HEIGHT_MM)
        else -> null
    }
    val weightError = when {
        form.submitted && palletWeight == null -> stringResource(R.string.fc_err_required)
        palletWeight != null && palletWeight < PalletLimits.MIN_WEIGHT_KG -> stringResource(R.string.fc_err_min_kg, formatKg(PalletLimits.MIN_WEIGHT_KG))
        palletWeight != null && palletWeight > PalletLimits.MAX_WEIGHT_KG -> stringResource(R.string.fc_err_max_kg, formatKg(PalletLimits.MAX_WEIGHT_KG))
        else -> null
    }
    val quantityError = when {
        form.submitted && palletQuantity == null -> stringResource(R.string.fc_err_required)
        palletQuantity != null && palletQuantity < PalletLimits.MIN_QUANTITY -> stringResource(R.string.fc_err_min_count, PalletLimits.MIN_QUANTITY)
        palletQuantity != null && palletQuantity > PalletLimits.MAX_QUANTITY -> stringResource(R.string.fc_err_max_count, PalletLimits.MAX_QUANTITY)
        else -> null
    }

    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (cargo.isNotEmpty()) {
            val count = cargo.sumOf { it.quantity }
            val totalKg = cargo.sumOf { it.quantity * it.weightKg }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(FcShapes.md)
                    .background(c.primaryContainer)
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    ctx.resources.getQuantityString(
                        R.plurals.fc_cargo_in_body, count, count, formatThousands(totalKg, locale),
                    ),
                    style = FcType.bodyS,
                    color = c.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                FcButton(
                    text = stringResource(R.string.fc_cargo_list),
                    onClick = onOpenList,
                    style = FcButtonStyle.Ghost,
                )
            }
        }

        key("pallet-type") {
            FcCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(stringResource(R.string.fc_cargo_type_title), style = FcType.titleS, color = c.textPrimary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PalletType.values().forEach { option ->
                            FcChip(
                                label = stringResource(option.shortLabelRes()),
                                selected = form.type == option,
                                onClick = { form.selectType(option) },
                            )
                        }
                    }
                    if (form.type == PalletType.CUSTOM) {
                        FcButton(
                            text = stringResource(R.string.fc_from_template),
                            onClick = { templatePickerOpen = true },
                            style = FcButtonStyle.Outline,
                            icon = FcIcons.Templates,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        FcSummaryTile(
                            label = stringResource(R.string.fc_cargo_base),
                            value = stringResource(
                                R.string.fc_tpl_dims_mm,
                                form.type.standardLengthMm ?: 0, form.type.standardWidthMm ?: 0,
                            ),
                        )
                    }
                }
            }
        }

        key("pallet-dimensions") {
            FcCard(
                Modifier.fillMaxWidth(),
                isError = form.submitted && (lengthError != null || widthError != null || heightError != null || weightError != null || quantityError != null),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        stringResource(
                            if (form.type == PalletType.CUSTOM) R.string.fc_cargo_params_all else R.string.fc_cargo_params_hw,
                        ),
                        style = FcType.titleS,
                        color = c.textPrimary,
                    )
                    if (form.type == PalletType.CUSTOM) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FcTextField(
                                stringResource(R.string.fc_kv_length), form.length, { form.length = it },
                                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_mm), error = lengthError,
                            )
                            FcTextField(
                                stringResource(R.string.fc_kv_width), form.width, { form.width = it },
                                Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_mm), error = widthError,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FcTextField(
                            stringResource(R.string.fc_cargo_height_lbl), form.height, { form.height = it },
                            Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_mm), error = heightError,
                        )
                        FcTextField(
                            stringResource(R.string.fc_lbl_weight_one), form.weight, { form.weight = it },
                            Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_kg),
                            keyboardType = KeyboardType.Decimal, error = weightError,
                        )
                    }
                    FcStepper(
                        label = stringResource(R.string.fc_cargo_qty),
                        value = form.quantity,
                        onValueChange = { form.quantity = it },
                        modifier = Modifier.fillMaxWidth(),
                        min = 1,
                        max = 10000,
                        errorText = quantityError,
                    )
                }
            }
        }

        key("pallet-stacking") {
            FcCard(Modifier.fillMaxWidth(), isError = form.submitted && (topLoadError != null || tiersError != null)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FcCardHead(
                        title = stringResource(R.string.fc_cargo_stack_title),
                        subtitle = stringResource(R.string.fc_cargo_stack_sub),
                    )
                    FcToggleRow(
                        title = stringResource(R.string.fc_cargo_stack_toggle),
                        hint = stringResource(R.string.fc_stack_toggle_hint),
                        checked = st.stackable,
                        onCheckedChange = { st.stackable = it },
                    )
                    if (st.stackable) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(FcShapes.md)
                                .background(c.bgRaised)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FcTextField(
                                    stringResource(R.string.fc_cargo_top_load), st.topLoad, { st.topLoad = it },
                                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_kg),
                                    keyboardType = KeyboardType.Decimal, fieldColor = c.bgSurface, error = topLoadError,
                                )
                                FcTextField(
                                    stringResource(R.string.fc_cargo_tiers), st.maxTiers, { st.maxTiers = it },
                                    Modifier.weight(1f), unit = stringResource(R.string.fc_unit_short_pcs),
                                    fieldColor = c.bgSurface, error = tiersError,
                                )
                            }
                            val top = st.topLoad.toDoubleLoose()
                            val tiers = st.maxTiers.trim().toIntOrNull()
                            val weightKg = form.weight.toDoubleLoose()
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
                        }
                    } else {

                        FcToggleRow(
                            title = stringResource(R.string.fc_ontop_toggle_title),
                            hint = stringResource(R.string.fc_ontop_toggle_hint),
                            checked = st.canBeOnTop,
                            onCheckedChange = { st.canBeOnTop = it },
                        )
                    }
                }
            }
        }

        if (form.type == PalletType.CUSTOM) {
            FcButton(
                text = stringResource(R.string.fc_home_save_template),
                onClick = onSaveTemplate,
                style = FcButtonStyle.Outline,
                icon = FcIcons.Save,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (templatePickerOpen) {
        FcBottomSheet(
            title = stringResource(R.string.fc_from_template),
            onDismiss = { templatePickerOpen = false },
            actions = {
                FcButton(text = stringResource(R.string.fc_cancel), onClick = { templatePickerOpen = false }, style = FcButtonStyle.Ghost, modifier = Modifier.weight(1f))
            },
        ) {
            if (palletTemplates.isEmpty()) {
                Text(stringResource(R.string.fc_no_templates_short), style = FcType.bodyS, color = c.textSecondary)
            } else {
                palletTemplates.forEach { template ->
                    PalletTemplateRow(template = template, onClick = { form.loadTemplate(template); templatePickerOpen = false })
                }
            }
        }
    }
}


@Composable
private fun PalletTemplateRow(
    template: PalletTemplate,
    onClick: () -> Unit,
) {
    val c = FcTheme.colors
    val locale = LocalAppLocale.current
    val millimetres = stringResource(R.string.fc_unit_short_mm)
    val kilograms = stringResource(R.string.fc_unit_short_kg)
    val dimensions = buildString {
        append("${template.lengthMm} × ${template.widthMm} × ${template.heightMm} $millimetres")
        template.weightKg?.let { append(" · ${formatThousands(it, locale)} $kilograms") }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(FcShapes.md)
            .background(c.bgRaised)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(c.bgSurface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                FcIcons.Pallet,
                contentDescription = null,
                tint = c.onPrimaryContainer,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(template.name, style = FcType.titleS, color = c.textPrimary)
            Text(dimensions, style = FcType.bodyS, color = c.textSecondary, maxLines = 1)
        }
        Text("›", style = FcType.titleS, color = c.textSecondary)
    }
}
