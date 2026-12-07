package com.fleetcontrol.app.ui.screens.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.ui.AppViewModelProvider
import com.fleetcontrol.app.ui.common.palletTemplateLines
import com.fleetcontrol.app.ui.components.EmptyState
import com.fleetcontrol.app.ui.components.ExpandableCard
import com.fleetcontrol.app.ui.components.TruckSpec

private class PalletEditor(val template: PalletTemplate?)
private class TruckEditor(val template: TruckTemplate?)

@Composable
fun TemplatesScreen(viewModel: TemplatesViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val pallets by viewModel.palletTemplates.collectAsState()
    val trucks by viewModel.truckTemplates.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var palletEditor by remember { mutableStateOf<PalletEditor?>(null) }
    var truckEditor by remember { mutableStateOf<TruckEditor?>(null) }
    val prefix = stringResource(R.string.fc_default_template_prefix)
    val ctx = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.fc_tpl_tab_pallets)) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.fc_tpl_tab_trucks)) })
        }

        if (tab == 0) {
            if (pallets.isEmpty()) {
                EmptyState(stringResource(R.string.fc_tpl_empty_pallets)) {
                    Button(onClick = { palletEditor = PalletEditor(null) }) { Text(stringResource(R.string.fc_tpl_add)) }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(pallets, key = { it.id }) { t ->
                        ExpandableCard(title = t.name) {
                            palletTemplateLines(ctx, t).forEach { Text(it) }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                                OutlinedButton(onClick = { viewModel.deletePalletTemplate(t.id) }) {
                                    Text(stringResource(R.string.fc_tpl_delete))
                                }
                                Button(onClick = { palletEditor = PalletEditor(t) }) { Text(stringResource(R.string.fc_tpl_edit)) }
                            }
                        }
                    }
                    item { Button(onClick = { palletEditor = PalletEditor(null) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.fc_tpl_add)) } }
                }
            }
        } else {
            if (trucks.isEmpty()) {
                EmptyState(stringResource(R.string.fc_tpl_empty_trucks)) {
                    Button(onClick = { truckEditor = TruckEditor(null) }) { Text(stringResource(R.string.fc_tpl_add)) }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(trucks, key = { it.id }) { t ->
                        ExpandableCard(title = t.name) {
                            TruckSpec(t.toTruck())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                                OutlinedButton(onClick = { viewModel.deleteTruckTemplate(t.id) }) {
                                    Text(stringResource(R.string.fc_tpl_delete))
                                }
                                Button(onClick = { truckEditor = TruckEditor(t) }) { Text(stringResource(R.string.fc_tpl_edit)) }
                            }
                        }
                    }
                    item { Button(onClick = { truckEditor = TruckEditor(null) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.fc_tpl_add)) } }
                }
            }
        }
    }

    palletEditor?.let { editor ->
        PalletTemplateDialog(
            initial = editor.template,
            onSave = { name, l, w, h, wt, st, top ->
                viewModel.savePalletTemplate(editor.template?.id, name, l, w, h, wt, st, top, prefix)
                palletEditor = null
            },
            onDismiss = { palletEditor = null },
        )
    }
    truckEditor?.let { editor ->
        TruckTemplateDialog(
            initial = editor.template,
            onSave = { name, truck ->
                viewModel.saveTruckTemplate(editor.template?.id, name, truck, prefix)
                truckEditor = null
            },
            onDismiss = { truckEditor = null },
        )
    }
}
