package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.PlacedCargo
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.cargoTitle
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatMeters

@Composable
fun PalletBrief(
    placed: PlacedCargo,
    item: CargoItem,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current
    Card(modifier) {
        Row(Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(cargoTitle(ctx, item), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(
                    stringResource(R.string.fc_pallet_brief, placed.lengthMm, placed.widthMm, placed.heightMm, formatKg(placed.weightKg)),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    stringResource(R.string.fc_pallet_brief_pos, placed.tier + 1, formatMeters(placed.xMm, locale)),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            TextButton(onClick = onClose) { Text("✕") }
        }
    }
}
