package com.fleetcontrol.app.ui.screens.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.ui.AppViewModelProvider
import com.fleetcontrol.app.ui.common.orderSummaryLines
import com.fleetcontrol.app.ui.common.rememberOrderExporter
import com.fleetcontrol.app.ui.common.rememberOrderFilePicker
import com.fleetcontrol.app.ui.components.EmptyState
import com.fleetcontrol.app.ui.components.ExpandableCard
import com.fleetcontrol.app.ui.components.NameDialog
import com.fleetcontrol.app.ui.components.SideNotice

@Composable
fun SavedScreen(
    onOpenOrder: (SavedOrder) -> Unit,
    viewModel: SavedViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val orders by viewModel.orders.collectAsState()
    val notice by viewModel.notice.collectAsState()
    val exporter = rememberOrderExporter { viewModel.showNotice(it) }
    val pickFile = rememberOrderFilePicker { viewModel.importText(it) }
    val ctx = LocalContext.current
    var renaming by remember { mutableStateOf<SavedOrder?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            OutlinedButton(onClick = pickFile, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                Text(stringResource(R.string.fc_saved_import))
            }

            if (orders.isEmpty()) {
                EmptyState(stringResource(R.string.fc_saved_empty))
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(orders, key = { it.id }) { order ->
                        var exportMenu by remember { mutableStateOf(false) }
                        ExpandableCard(title = order.name) {
                            orderSummaryLines(ctx, order).forEach { line ->
                                if (line.isBlank()) Text("") else Text(line, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                                OutlinedButton(onClick = { renaming = order }) {
                                    Text(stringResource(R.string.fc_saved_rename))
                                }
                                OutlinedButton(onClick = { viewModel.delete(order.id) }) {
                                    Text(stringResource(R.string.fc_saved_delete))
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box {
                                    OutlinedButton(onClick = { exportMenu = true }) {
                                        Text(stringResource(R.string.fc_export) + "  ▾")
                                    }
                                    DropdownMenu(expanded = exportMenu, onDismissRequest = { exportMenu = false }) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.fc_export_json)) },
                                            onClick = { exportMenu = false; exporter.exportJson(order) },
                                        )
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.fc_export_pdf)) },
                                            onClick = { exportMenu = false; exporter.exportPdf(order) },
                                        )
                                    }
                                }
                                Button(onClick = { onOpenOrder(order) }) { Text(stringResource(R.string.fc_saved_open)) }
                            }
                        }
                    }
                }
            }
        }

        SideNotice(notice, viewModel::clearNotice, Modifier.align(Alignment.BottomEnd).padding(12.dp))
    }

    renaming?.let { order ->
        NameDialog(
            title = stringResource(R.string.fc_saved_rename_title),
            hint = stringResource(R.string.fc_saved_rename_hint),
            initial = order.name,
            required = true,
            onConfirm = { name ->
                viewModel.rename(order.id, name)
                renaming = null
            },
            onDismiss = { renaming = null },
        )
    }
}
