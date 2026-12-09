package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.TruckLimits
import com.fleetcontrol.app.domain.placement.TruckSuggestion
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.cargoTitle
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatMeters
import com.fleetcontrol.app.ui.common.truckSpecLines
import com.fleetcontrol.app.ui.screens.home.Suggestion

@Composable
fun SuggestionDialog(
    suggestion: Suggestion,
    onApply: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current

    when (val result = suggestion.result) {
        is TruckSuggestion.Single -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.fc_suggest_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (suggestion.afterFailure) {
                        Text(stringResource(R.string.fc_suggest_failed), color = MaterialTheme.colorScheme.error)
                    }
                    Text(stringResource(R.string.fc_suggest_single_intro))
                    truckSpecLines(ctx, result.size.toTruck()).forEach { Text("• $it") }
                    Text(stringResource(R.string.fc_suggest_note), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = onApply) { Text(stringResource(R.string.fc_suggest_apply)) }
                    TextButton(onClick = onSave) { Text(stringResource(R.string.fc_save_as_order)) }
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_suggest_decline)) }
                }
            },
        )

        is TruckSuggestion.Multiple -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.fc_suggest_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (suggestion.afterFailure) {
                        Text(stringResource(R.string.fc_suggest_failed), color = MaterialTheme.colorScheme.error)
                    }
                    Text(
                        stringResource(
                            R.string.fc_suggest_multi_intro,
                            formatMeters(TruckLimits.MAX_LENGTH_MM, locale),
                            formatMeters(TruckLimits.MAX_WIDTH_MM, locale),
                            formatMeters(TruckLimits.MAX_HEIGHT_MM, locale),
                            formatKg(TruckLimits.MAX_LOAD_KG / 1000),
                        ),
                    )
                    result.trucks.forEachIndexed { index, truck ->
                        val size = truck.size
                        Text(
                            stringResource(
                                R.string.fc_suggest_truck_header,
                                index + 1,
                                formatMeters(size.lengthMm, locale),
                                formatMeters(size.widthMm, locale),
                                formatMeters(size.heightMm, locale),
                                formatKg(size.maxLoadKg / 1000),
                            ),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        if (size.widthMm > TruckLimits.REFRIGERATED_WIDTH_MM) {
                            Text(stringResource(R.string.fc_refrigerated_note), style = MaterialTheme.typography.bodySmall)
                        }
                        truck.items.forEach { assigned ->
                            Text("• " + cargoTitle(ctx, assigned.item.copy(quantity = assigned.quantity)))
                        }
                        val weight = truck.items.sumOf { it.item.weightKg * it.quantity }
                        Text(stringResource(R.string.fc_suggest_truck_weight, formatKg(weight)), style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Column {
                    TextButton(onClick = onSave) { Text(stringResource(R.string.fc_save_all_as_orders)) }
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_ok)) }
                }
            },
        )

        is TruckSuggestion.AxleAlternatives -> AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(stringResource(if (result.hasTwoSafeOptions) R.string.fc_axle_alternatives_title else R.string.fc_axle_alternatives_closest_title))
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(if (result.hasTwoSafeOptions) R.string.fc_axle_alternatives_intro else R.string.fc_axle_alternatives_closest_intro))
                    result.trucks.forEachIndexed { index, truck ->
                        Text(stringResource(R.string.fc_suggest_truck_number, index + 1), fontWeight = FontWeight.Bold)
                        truckSpecLines(ctx, truck).forEach { Text("• $it") }
                        truck.axles.forEachIndexed { axleIndex, axle ->
                            Text(
                                stringResource(
                                    R.string.fc_axle_alternative_line,
                                    axleIndex + 1,
                                    formatKg(axle.maxLoadKg),
                                    axle.wheelsPerSide * 2,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Column {
                    TextButton(onClick = onSave) { Text(stringResource(R.string.fc_save_all_as_orders)) }
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_ok)) }
                }
            },
        )

        is TruckSuggestion.Impossible -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.fc_suggest_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.fc_suggest_impossible))
                    result.items.forEach { Text("• " + cargoTitle(ctx, it)) }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_ok)) } },
        )
    }
}
