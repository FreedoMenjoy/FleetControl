package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.PlacementMode
import com.fleetcontrol.app.domain.model.PlacementResult
import com.fleetcontrol.app.ui.common.UiText
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.cargoDetails
import com.fleetcontrol.app.ui.common.cargoTitle
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.textRes

@Composable
fun CargoList(
    cargo: List<CargoItem>,
    colorFor: (index: Int) -> Color,
    errorText: UiText?,
    onRemove: (id: String) -> Unit,
) {
    val ctx = LocalContext.current
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.fc_cargo_header, cargo.sumOf { it.quantity }, formatKg(cargo.sumOf { it.totalWeightKg })),
                style = MaterialTheme.typography.titleMedium,
            )
            if (cargo.isEmpty()) Text(stringResource(R.string.fc_cargo_empty), style = MaterialTheme.typography.bodySmall)
            if (errorText != null) Text(errorText.asString(), color = MaterialTheme.colorScheme.error)

            cargo.forEachIndexed { index, item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.size(14.dp).background(colorFor(index), CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(cargoTitle(ctx, item))
                        Text(cargoDetails(ctx, item), style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onRemove(item.id) }) { Text(stringResource(R.string.fc_delete)) }
                }
            }
        }
    }
}

@Composable
fun ResultPanel(result: PlacementResult, totalPallets: Int) {
    val ctx = LocalContext.current
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val mode = stringResource(
                if (result.mode == PlacementMode.AXLE_SAFE) R.string.fc_mode_axle else R.string.fc_mode_compact
            )
            Text(stringResource(R.string.fc_result_title, mode), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.fc_result_placed, result.placedCount, totalPallets, result.notPlacedCount))
            Text(stringResource(R.string.fc_result_weight, formatKg(result.placedWeightKg)))

            result.axleLoads.forEachIndexed { index, load ->
                Text(
                    stringResource(
                        R.string.fc_result_axle,
                        stringResource(R.string.fc_axle_title, index + 1), formatKg(load.loadKg), formatKg(load.axle.maxLoadKg),
                    ),
                    color = if (load.isOverloaded) MaterialTheme.colorScheme.error else Color.Unspecified,
                )
            }
            result.warnings.forEach { warning ->
                Text("⚠ " + stringResource(warning.textRes()), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
