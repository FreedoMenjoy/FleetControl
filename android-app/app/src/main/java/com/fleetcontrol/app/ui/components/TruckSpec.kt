package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.ui.common.axleSpecLines
import com.fleetcontrol.app.ui.common.truckSpecLines

@Composable
fun TruckSpec(truck: Truck) {
    val ctx = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        truckSpecLines(ctx, truck).forEach { Text(it) }
        Text(stringResource(R.string.fc_cabin_spec, truck.cabinLengthMm / 1000.0, truck.cabinGapMm / 1000.0), style = MaterialTheme.typography.bodySmall)

        val axles = truck.axles
        if (axles.isEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.fc_axles_none), style = MaterialTheme.typography.bodySmall)
        }
        axles.indices.forEach { index ->
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.fc_axle_title, index + 1),
                fontWeight = FontWeight.Bold,
            )
            axleSpecLines(ctx, truck, index).forEach { line -> Text("• $line", style = MaterialTheme.typography.bodySmall) }
        }
    }
}
