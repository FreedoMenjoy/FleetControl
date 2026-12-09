package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.PlacementResult
import com.fleetcontrol.app.domain.model.PlacementWarning
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.cargoTitle
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatThousands
import com.fleetcontrol.app.ui.common.textRes
import com.fleetcontrol.app.ui.components.FcAxleLoad
import com.fleetcontrol.app.ui.components.FcBanner
import com.fleetcontrol.app.ui.components.FcBannerType
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcCard
import com.fleetcontrol.app.ui.components.FcCardHead
import com.fleetcontrol.app.ui.components.FcCargoItem
import com.fleetcontrol.app.ui.components.FcSegmented
import com.fleetcontrol.app.ui.components.FcStatTile
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType
import kotlin.math.roundToInt

@Composable
fun ResultStep(
    truck: Truck,
    cargo: List<CargoItem>,
    result: PlacementResult?,
    isPlacing: Boolean,
    isSuggesting: Boolean,
    mode: Int,
    onModeChange: (Int) -> Unit,
    colorFor: (index: Int) -> Color,
    onAddCargo: () -> Unit,
    onRemove: (CargoItem) -> Unit,
    onPlace: (modeIndex: Int) -> Unit,
    onSuggest: () -> Unit,
    onSaveOrder: () -> Unit,
    onExport: () -> Unit,
) {
    val c = FcTheme.colors
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current

    val totalPallets = cargo.sumOf { it.quantity }
    val hasProblem = result != null && (
        result.notPlacedCount > 0 || result.hasOverload ||
            result.warnings.any { it != PlacementWarning.NO_AXLE_DATA }
        )

    if (result != null && result.notPlacedCount > 0) {
        val reasons = result.warnings
            .filter { it != PlacementWarning.SOME_NOT_PLACED && it != PlacementWarning.NO_AXLE_DATA }
            .joinToString(" ") { ctx.getString(it.textRes()) + "." }
        val hint = stringResource(R.string.fc_banner_hint)
        FcBanner(
            type = FcBannerType.Error,
            title = ctx.resources.getQuantityString(
                R.plurals.fc_banner_not_placed, result.notPlacedCount, result.notPlacedCount, totalPallets,
            ),
            body = if (reasons.isBlank()) hint else "$reasons $hint",
            action = stringResource(R.string.fc_suggest_button),
            onAction = onSuggest,
        )
    }

    if (result != null) {
        val placedLabel = if (result.placedCount == totalPallets) {
            result.placedCount.toString()
        } else {
            stringResource(R.string.fc_stat_x_of_y, result.placedCount, totalPallets)
        }
        val truckVolumeMm3 = truck.lengthMm.toDouble() * truck.widthMm * truck.heightMm
        val placedVolumeMm3 = result.placed.sumOf { it.lengthMm.toDouble() * it.widthMm * it.heightMm }
        val volumePercent = if (truckVolumeMm3 > 0) (placedVolumeMm3 / truckVolumeMm3 * 100).roundToInt() else 0
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FcStatTile(
                value = placedLabel,
                label = ctx.resources.getQuantityString(R.plurals.fc_stat_pallets, totalPallets),
                modifier = Modifier.weight(1f),
            )
            FcStatTile(
                value = stringResource(R.string.fc_unit_kg, formatThousands(result.placedWeightKg, locale)),
                label = stringResource(R.string.fc_stat_of_kg, formatThousands(truck.maxLoadKg, locale)),
                modifier = Modifier.weight(1f),
            )
            FcStatTile(
                value = "$volumePercent%",
                label = stringResource(R.string.fc_stat_volume),
                modifier = Modifier.weight(1f),
            )
        }
    }

    FcCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FcCardHead(
                title = stringResource(R.string.fc_result_cargo_title),
                subtitle = ctx.resources.getQuantityString(R.plurals.fc_cargo_groups, cargo.size, cargo.size),
                trailing = {
                    FcButton(
                        text = stringResource(R.string.fc_cargo_add),
                        onClick = onAddCargo,
                        style = FcButtonStyle.Ghost,
                        icon = FcIcons.Plus,
                    )
                },
            )
            if (cargo.isEmpty()) {
                Text(stringResource(R.string.fc_cargo_empty), style = FcType.bodyS, color = c.textSecondary)
            }
            cargo.forEachIndexed { index, item ->
                FcCargoItem(
                    color = colorFor(index),
                    title = cargoTitle(ctx, item),
                    meta = ctx.getString(
                        R.string.fc_cargo_details,
                        item.pallet.lengthMm, item.pallet.widthMm, item.heightMm, formatKg(item.weightKg),
                    ),
                    tag = item.stacking?.let {
                        ctx.resources.getQuantityString(R.plurals.fc_tag_tiers, it.maxTiers, it.maxTiers)
                    } ?: if (item.canBePlacedOnTop) ctx.getString(R.string.fc_tag_on_top) else null,
                    onDelete = { onRemove(item) },
                )
            }
        }
    }

    if (result != null) {
        FcCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.fc_result_how_title), style = FcType.titleS, color = c.textPrimary)
                if (hasProblem) {
                    FcSegmented(
                        options = listOf(
                            stringResource(R.string.fc_mode_seg_compact),
                            stringResource(R.string.fc_mode_seg_axle),
                        ),
                        selectedIndex = mode,
                        onSelect = onModeChange,
                    )
                }
                if (result.axleLoads.isEmpty() || PlacementWarning.NO_AXLE_DATA in result.warnings) {
                    Text(stringResource(R.string.fc_warn_no_axles), style = FcType.bodyS, color = c.textSecondary)
                } else {
                    Text(stringResource(R.string.fc_result_axles_lbl), style = FcType.labelS, color = c.textSecondary)
                    result.axleLoads.forEachIndexed { index, load ->
                        FcAxleLoad(
                            label = stringResource(R.string.fc_axle_title, index + 1),
                            value = stringResource(
                                R.string.fc_result_axle_value,
                                formatThousands(load.loadKg.roundToInt().toDouble(), locale),
                                formatThousands(load.axle.maxLoadKg.roundToInt().toDouble(), locale),
                            ),
                            ratio = load.ratio.toFloat(),
                            overloaded = load.isOverloaded,
                        )
                    }
                }
            }
        }
    }

    val applyMode = mode
    FcButton(
        text = when {
            isPlacing -> stringResource(R.string.fc_placing)
            applyMode == 1 -> stringResource(R.string.fc_place_axle_safe)
            else -> stringResource(R.string.fc_place_compact)
        },
        onClick = { onPlace(applyMode) },
        enabled = cargo.isNotEmpty(),
        loading = isPlacing,
        icon = FcIcons.Wand,
        modifier = Modifier.fillMaxWidth(),
    )
    FcButton(
        text = if (isSuggesting) stringResource(R.string.fc_suggesting) else stringResource(R.string.fc_suggest_button),
        onClick = onSuggest,
        style = FcButtonStyle.Outline,
        icon = FcIcons.Truck,
        enabled = cargo.isNotEmpty() && !isPlacing,
        loading = isSuggesting,
        modifier = Modifier.fillMaxWidth(),
    )
    if (cargo.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FcButton(
                text = stringResource(R.string.fc_save_order),
                onClick = onSaveOrder,
                style = FcButtonStyle.Tonal,
                icon = FcIcons.Save,
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier.weight(1f),
            )
            FcButton(
                text = stringResource(R.string.fc_save_and_send),
                onClick = onExport,
                style = FcButtonStyle.Tonal,
                icon = FcIcons.Export,
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier.weight(1f),
            )
        }
    }
}
