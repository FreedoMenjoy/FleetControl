package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckLimits
import com.fleetcontrol.app.domain.placement.TruckAssignment
import com.fleetcontrol.app.domain.placement.TruckSize
import com.fleetcontrol.app.domain.placement.TruckSuggestion
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.cargoTitle
import com.fleetcontrol.app.ui.common.formatDecimal1
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatMetersMin1
import com.fleetcontrol.app.ui.common.formatThousands
import com.fleetcontrol.app.ui.common.fullLabelRes
import com.fleetcontrol.app.ui.common.truckSpecLines
import com.fleetcontrol.app.ui.components.FcBottomSheet
import com.fleetcontrol.app.ui.components.AxleMeasurementImage
import com.fleetcontrol.app.ui.components.FcBanner
import com.fleetcontrol.app.ui.components.FcBannerType
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcKeyValueRow
import com.fleetcontrol.app.ui.components.FcRadioRow
import com.fleetcontrol.app.ui.components.FcTextField
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.screens.home.Suggestion
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun SuggestionSheet(
    suggestion: Suggestion,
    onApply: () -> Unit,
    onApplyAxleAlternative: (Truck) -> Unit,
    onSaveOrders: () -> Unit,
    onDismiss: () -> Unit,
) {
    when (val result = suggestion.result) {
        is TruckSuggestion.Single -> SingleTruckSheet(result.size, suggestion.afterFailure, onApply, onSaveOrders, onDismiss)
        is TruckSuggestion.Multiple -> MultipleTrucksSheet(result, onSaveOrders, onDismiss)
        is TruckSuggestion.AxleAlternatives -> AxleAlternativesSheet(
            result = result,
            afterFailure = suggestion.afterFailure,
            onSaveOrders = onSaveOrders,
            onApply = onApplyAxleAlternative,
            onDismiss = onDismiss,
        )
        is TruckSuggestion.Impossible -> ImpossibleSheet(result.items, onDismiss)
    }
}


@Composable
private fun AxleAlternativesSheet(
    result: TruckSuggestion.AxleAlternatives,
    afterFailure: Boolean,
    onSaveOrders: () -> Unit,
    onApply: (Truck) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = FcTheme.colors
    val ctx = LocalContext.current
    var selectedIndex by remember(result.trucks) { mutableIntStateOf(0) }
    FcBottomSheet(
        title = stringResource(
            if (result.hasTwoSafeOptions) R.string.fc_axle_alternatives_title
            else R.string.fc_axle_alternatives_closest_title,
        ),
        onDismiss = onDismiss,
        actions = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FcButton(
                    text = stringResource(R.string.fc_save_all_as_orders),
                    onClick = onSaveOrders,
                    modifier = Modifier.weight(1f),
                    style = FcButtonStyle.Outline,
                )
                FcButton(
                    text = stringResource(R.string.fc_axle_alternative_apply),
                    onClick = { result.trucks.getOrNull(selectedIndex)?.let(onApply) },
                    modifier = Modifier.weight(1f),
                    enabled = result.trucks.isNotEmpty(),
                )
            }
        },
    ) {
        if (afterFailure) {
            FcBanner(
                type = FcBannerType.Error,
                title = stringResource(R.string.fc_suggest_title),
                body = stringResource(R.string.fc_axle_overload_notice),
            )
        }
        Text(
            stringResource(
                if (result.hasTwoSafeOptions) R.string.fc_axle_alternatives_intro
                else R.string.fc_axle_alternatives_closest_intro,
            ),
            style = FcType.bodyM,
            color = c.textSecondary,
        )
        result.trucks.forEachIndexed { index, truck ->
            FcRadioRow(
                title = stringResource(R.string.fc_suggest_truck_number, index + 1),
                subtitle = truckSpecLines(ctx, truck).joinToString(" · "),
                selected = selectedIndex == index,
                onClick = { selectedIndex = index },
            )
            truck.axles.forEachIndexed { axleIndex, axle ->
                Text(
                    stringResource(
                        R.string.fc_axle_alternative_line,
                        axleIndex + 1,
                        formatKg(axle.maxLoadKg),
                        axle.wheelsPerSide * 2,
                    ),
                    style = FcType.bodyS,
                    color = c.textSecondary,
                    modifier = Modifier.padding(start = 16.dp, bottom = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun SingleTruckSheet(size: TruckSize, afterFailure: Boolean, onApply: () -> Unit, onSaveOrders: () -> Unit, onDismiss: () -> Unit) {
    val c = FcTheme.colors
    val locale = LocalAppLocale.current
    val length = formatMetersMin1(size.lengthMm, locale)
    val width = formatMetersMin1(size.widthMm, locale)
    val height = formatMetersMin1(size.heightMm, locale)
    val volume = formatDecimal1(size.lengthMm / 1000.0 * size.widthMm / 1000.0 * size.heightMm / 1000.0, locale)

    FcBottomSheet(
        title = stringResource(R.string.fc_suggest_title),
        onDismiss = onDismiss,
        actions = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FcButton(text = stringResource(R.string.fc_save_as_order), onClick = onSaveOrders, modifier = Modifier.weight(1f), style = FcButtonStyle.Outline)
                FcButton(text = stringResource(R.string.fc_suggest_apply), onClick = onApply, modifier = Modifier.weight(1f))
            }
        },
    ) {
        Text(
            stringResource(if (afterFailure) R.string.fc_sheet_suggest_failed_intro else R.string.fc_suggest_single_intro),
            style = FcType.bodyM,
            color = c.textSecondary,
        )
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(c.bgRaised)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(FcIcons.Truck, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(22.dp))
                Text(stringResource(R.string.fc_sheet_suggest_fit), style = FcType.titleS, color = c.textPrimary)
            }
            FcKeyValueRow(stringResource(R.string.fc_kv_length), stringResource(R.string.fc_unit_m, length))
            FcKeyValueRow(stringResource(R.string.fc_kv_width), stringResource(R.string.fc_unit_m, width))
            FcKeyValueRow(stringResource(R.string.fc_kv_height), stringResource(R.string.fc_unit_m, height))
            FcKeyValueRow(
                stringResource(R.string.fc_kv_payload),
                stringResource(R.string.fc_unit_kg, formatThousands(size.maxLoadKg, locale)),
            )
            FcKeyValueRow(stringResource(R.string.fc_kv_volume), stringResource(R.string.fc_unit_m3, volume))
        }
        Text(stringResource(R.string.fc_sheet_suggest_note), style = FcType.bodyS, color = c.textSecondary)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultipleTrucksSheet(
    result: TruckSuggestion.Multiple,
    onSaveOrders: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = FcTheme.colors
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current
    val count = result.trucks.size

    FcBottomSheet(
        title = ctx.resources.getQuantityString(R.plurals.fc_sheet_multi_title, count, count),
        onDismiss = onDismiss,
        actions = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FcButton(text = stringResource(R.string.fc_save_all_as_orders), onClick = onSaveOrders, modifier = Modifier.weight(1f), style = FcButtonStyle.Outline)
                FcButton(text = stringResource(R.string.fc_ok), onClick = onDismiss, modifier = Modifier.weight(1f))
            }
        },
    ) {
        Text(
            stringResource(
                R.string.fc_sheet_multi_intro,
                formatMetersMin1(TruckLimits.MAX_LENGTH_MM, locale),
                formatMetersMin1(TruckLimits.MAX_WIDTH_MM, locale),
                formatMetersMin1(TruckLimits.MAX_HEIGHT_MM, locale),
                formatKg(TruckLimits.MAX_LOAD_KG / 1000),
            ),
            style = FcType.bodyS,
            color = c.textSecondary,
        )
        FcBanner(
            type = FcBannerType.Warning,
            title = ctx.resources.getQuantityString(R.plurals.fc_sheet_multi_warn_title, count, count),
            body = stringResource(R.string.fc_sheet_multi_warn_body),
        )
        result.trucks.forEachIndexed { index, truck ->
            TruckAssignmentCard(index + 1, truck)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TruckAssignmentCard(number: Int, truck: TruckAssignment) {
    val c = FcTheme.colors
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current
    val size = truck.size
    val weight = truck.items.sumOf { it.item.weightKg * it.quantity }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.bgRaised)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(FcIcons.Truck, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.fc_sheet_truck_n, number), style = FcType.titleS, color = c.textPrimary)
                Text(
                    stringResource(
                        R.string.fc_tpl_truck_sub,
                        formatMetersMin1(size.lengthMm, locale),
                        formatMetersMin1(size.widthMm, locale),
                        formatMetersMin1(size.heightMm, locale),
                        formatThousands(size.maxLoadKg, locale),
                    ),
                    style = FcType.bodyS,
                    color = c.textSecondary,
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            truck.items.forEach { assigned ->
                val item = assigned.item
                Text(
                    ctx.getString(
                        R.string.fc_sheet_tag_cargo,
                        ctx.getString(item.pallet.type.fullLabelRes()),
                        item.pallet.lengthMm, item.pallet.widthMm, item.heightMm,
                        formatKg(item.weightKg), assigned.quantity,
                    ),
                    style = FcType.labelS,
                    color = c.textPrimary,
                    modifier = Modifier
                        .clip(FcShapes.sm)
                        .background(c.bgSurface)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Text(
            stringResource(R.string.fc_sheet_cargo_weight, formatThousands(weight, locale)),
            style = FcType.bodyS,
            color = c.textSecondary,
        )
    }
}

@Composable
private fun ImpossibleSheet(items: List<CargoItem>, onDismiss: () -> Unit) {
    val c = FcTheme.colors
    val ctx = LocalContext.current
    FcBottomSheet(
        title = stringResource(R.string.fc_suggest_title),
        onDismiss = onDismiss,
        actions = {
            FcButton(text = stringResource(R.string.fc_ok), onClick = onDismiss, modifier = Modifier.weight(1f))
        },
    ) {
        Text(stringResource(R.string.fc_suggest_impossible), style = FcType.bodyM, color = c.textSecondary)
        items.forEach { Text("• " + cargoTitle(ctx, it), style = FcType.bodyM, color = c.textPrimary) }
    }
}

@Composable
fun AxleHelpSheet(onDismiss: () -> Unit) {
    val c = FcTheme.colors
    FcBottomSheet(
        title = stringResource(R.string.fc_sheet_axle_help_title),
        onDismiss = onDismiss,
        showClose = false,
        actions = {
            FcButton(text = stringResource(R.string.fc_ok), onClick = onDismiss, modifier = Modifier.weight(1f))
        },
    ) {

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(androidx.compose.ui.graphics.Color.White)
                .padding(12.dp),
        ) {
            AxleMeasurementImage(modifier = Modifier.fillMaxWidth())
        }
        HelpItem(R.string.fc_help_first_title, R.string.fc_help_first_text)
        HelpItem(R.string.fc_help_dist_title, R.string.fc_help_dist_text)
        HelpItem(R.string.fc_help_wheels_title, R.string.fc_help_wheels_text)
        HelpItem(R.string.fc_help_empty_title, R.string.fc_help_empty_text)
        HelpItem(R.string.fc_help_max_title, R.string.fc_help_max_text)
    }
}

@Composable
private fun HelpItem(titleRes: Int, textRes: Int) {
    val c = FcTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(stringResource(titleRes), style = FcType.titleS, color = c.textPrimary)
        Text(stringResource(textRes), style = FcType.bodyS, color = c.textSecondary)
    }
}

@Composable
fun ExportSheet(
    title: String,
    subtitle: String,
    onSave: (format: Int) -> Unit,
    onShare: ((format: Int) -> Unit)?,
    onDismiss: () -> Unit,
) {
    val c = FcTheme.colors
    var format by remember { mutableIntStateOf(0) }
    FcBottomSheet(
        title = stringResource(R.string.fc_sheet_export_title),
        onDismiss = onDismiss,
        actions = {
            FcButton(
                text = stringResource(R.string.fc_save),
                onClick = { onSave(format); onDismiss() },
                style = if (onShare != null) FcButtonStyle.Tonal else FcButtonStyle.Primary,
                icon = FcIcons.Save,
                modifier = Modifier.weight(1f),
            )
            if (onShare != null) {
                FcButton(
                    text = stringResource(R.string.fc_sheet_send),
                    onClick = { onShare(format); onDismiss() },
                    icon = FcIcons.Share,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = FcType.titleS, color = c.textPrimary)
            Text(subtitle, style = FcType.bodyS, color = c.textSecondary)
        }
        Text(stringResource(R.string.fc_sheet_format), style = FcType.labelS, color = c.textSecondary)
        FcRadioRow(
            title = "PDF",
            subtitle = stringResource(R.string.fc_sheet_format_pdf),
            selected = format == 0,
            onClick = { format = 0 },
        )
        FcRadioRow(
            title = "JSON",
            subtitle = stringResource(R.string.fc_sheet_format_json),
            selected = format == 1,
            onClick = { format = 1 },
        )
    }
}

class SaveOrderEntry(val label: String, val helper: String, val initialName: String = "")

@Composable
fun SaveOrdersSheet(
    title: String,
    intro: String,
    entries: List<SaveOrderEntry>,
    placeholder: String,
    onSave: (names: List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = FcTheme.colors
    val names = remember { mutableStateListOf<String>().apply { entries.forEach { add(it.initialName.take(100)) } } }
    FcBottomSheet(
        title = title,
        onDismiss = onDismiss,
        actions = {
            FcButton(
                text = stringResource(R.string.fc_sheet_save_to_orders),
                onClick = { onSave(names.toList()) },
                icon = FcIcons.Orders,
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        Text(intro, style = FcType.bodyS, color = c.textSecondary)
        entries.forEachIndexed { index, entry ->
            FcTextField(
                label = entry.label,
                value = names[index],
                onValueChange = { names[index] = it.take(100) },
                keyboardType = KeyboardType.Text,
                placeholder = placeholder,
                helper = entry.helper,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
