package com.fleetcontrol.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.util.OrderNaming
import com.fleetcontrol.app.ui.AppViewModelProvider
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.rememberOrderExporter
import com.fleetcontrol.app.ui.components.NameDialog
import com.fleetcontrol.app.ui.components.ExportDialog
import com.fleetcontrol.app.ui.components.SideNotice
import com.fleetcontrol.app.ui.screens.home.components.CargoList
import com.fleetcontrol.app.ui.screens.home.components.PalletBrief
import com.fleetcontrol.app.ui.screens.home.components.PalletPanel
import com.fleetcontrol.app.ui.screens.home.components.ResultPanel
import com.fleetcontrol.app.ui.screens.home.components.SuggestionDialog
import com.fleetcontrol.app.ui.screens.home.components.SaveSuggestedOrdersDialog
import com.fleetcontrol.app.domain.placement.TruckSuggestion
import com.fleetcontrol.app.ui.screens.home.components.TruckPanel
import com.fleetcontrol.app.ui.render.cargoColor
import com.fleetcontrol.app.ui.render.defaultAxleDraws
import com.fleetcontrol.app.ui.theme.LocalColorBlindMode

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.state.collectAsState()
    val truckCatalog by viewModel.truckCatalog.collectAsState()
    val palletTemplates by viewModel.palletTemplates.collectAsState()
    val colorBlind = LocalColorBlindMode.current

    val templatePrefix = stringResource(R.string.fc_default_template_prefix)
    val orderPrefix = stringResource(R.string.fc_default_order_prefix)
    val resetViewLabel = stringResource(R.string.fc_view_reset)
    val fullScreenLabel = stringResource(R.string.fc_view_fullscreen)
    val exitFullScreenLabel = stringResource(R.string.fc_view_exit_fullscreen)
    val defaultOrderName = remember(orderPrefix) { OrderNaming.defaultName(orderPrefix) }
    val exporter = rememberOrderExporter { viewModel.showNotice(it) }
    var saveDialogOpen by remember { mutableStateOf(false) }
    var saveSuggestedDialogOpen by remember { mutableStateOf(false) }
    var exportDialogOpen by remember { mutableStateOf(false) }
    var showBody by rememberSaveable { mutableStateOf(true) }
    var hintOpen by remember { mutableStateOf(false) }
    var fullScreenView by rememberSaveable { mutableStateOf(false) }
    val cameraState = rememberTruckCameraState()
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    val idToIndex = state.cargo.withIndex().associate { it.value.id to it.index }
    val colorFor: (String) -> Color = { id -> cargoColor(idToIndex[id] ?: 0, colorBlind) }

    val overloaded = state.result?.axleLoads
        ?.filter { it.isOverloaded }
        ?.map { it.axle.positionMm }
        ?.toSet()
        .orEmpty()

    val placed = state.result?.placed.orEmpty()
    LaunchedEffect(state.result) { selectedIndex = null }
    val selectedPallet = selectedIndex?.let { placed.getOrNull(it) }
    val selectedItem = selectedPallet?.let { pallet -> state.cargo.firstOrNull { it.id == pallet.cargoId } }

    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            TruckView(
                truck = state.truck,
                placed = placed,
                colorFor = colorFor,
                axles = defaultAxleDraws(state.truck, overloaded),
                showBody = showBody,
                selectedIndex = selectedIndex,
                onPalletTap = { selectedIndex = it },
                cameraState = cameraState,
                modifier = Modifier.fillMaxSize(),
            )
            FilledTonalButton(
                onClick = { showBody = !showBody },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp).height(32.dp),
            ) {
                Text(
                    stringResource(if (showBody) R.string.fc_body_hide else R.string.fc_body_show),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { cameraState.reset() }, modifier = Modifier.semantics { contentDescription = resetViewLabel }) {
                    Text("↺", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = { fullScreenView = true }, modifier = Modifier.semantics { contentDescription = fullScreenLabel }) {
                    Text("⛶", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = { hintOpen = !hintOpen }) {
                    Icon(Icons.Filled.Info, contentDescription = stringResource(R.string.fc_view_hint_title))
                }
            }
            if (hintOpen) {
                Card(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 48.dp, end = 8.dp)
                        .widthIn(max = 280.dp)
                        .clickable { hintOpen = false },
                ) {
                    Text(stringResource(R.string.fc_view_hint), Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
            if (selectedPallet != null && selectedItem != null) {
                PalletBrief(
                    placed = selectedPallet,
                    item = selectedItem,
                    onClose = { selectedIndex = null },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TruckPanel(
                truck = state.truck,
                isCustom = state.isCustomTruck,
                catalog = truckCatalog,
                onSelectPreset = viewModel::selectTruck,
                onSelectCustomTruck = viewModel::selectCustomTruck,
                errorText = state.truckError,
                onCopyToCustom = viewModel::copyTruckToCustom,
                onApplyCustom = viewModel::applyCustomTruck,
                onSaveTemplate = { name, truck -> viewModel.saveTruckAsTemplate(name, truck, templatePrefix) },
            )

            PalletPanel(
                palletTemplates = palletTemplates,
                onAdd = viewModel::addCargo,
                onSaveTemplate = { name, l, w, h, wt, st, top ->
                    viewModel.savePalletAsTemplate(name, l, w, h, wt, st, top, templatePrefix)
                },
            )

            CargoList(
                cargo = state.cargo,
                colorFor = { cargoColor(it, colorBlind) },
                errorText = state.cargoError,
                onRemove = viewModel::removeCargo,
            )

            OutlinedButton(
                onClick = viewModel::suggestTruck,
                enabled = !state.isPlacing && !state.isSuggesting,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.fc_suggest_button)) }

            if (state.isSuggesting) Text(stringResource(R.string.fc_suggesting))

            Button(
                onClick = viewModel::placeCompact,
                enabled = !state.isPlacing,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.fc_place_compact)) }

            OutlinedButton(
                onClick = viewModel::placeAxleSafe,
                enabled = !state.isPlacing,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.fc_place_axle_safe)) }

            if (state.isPlacing) Text(stringResource(R.string.fc_placing))

            state.result?.let { ResultPanel(it, totalPallets = state.cargo.sumOf { c -> c.quantity }) }

            if (state.cargo.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { saveDialogOpen = true }) { Text(stringResource(R.string.fc_save_order)) }
                    OutlinedButton(onClick = { exportDialogOpen = true }) {
                        Text(stringResource(R.string.fc_export))
                    }
                }
            }
        }
    }
        SideNotice(state.notice, viewModel::clearNotice, Modifier.align(Alignment.BottomEnd).padding(12.dp))
    }

    if (exportDialogOpen) {
        ExportDialog(
            onDismiss = { exportDialogOpen = false },
            onSave = { format ->
                exportDialogOpen = false
                exporter.save(viewModel.currentOrder(orderPrefix), format)
            },
            onSaveAndShare = { format ->
                exportDialogOpen = false
                exporter.share(viewModel.currentOrder(orderPrefix), format)
            },
        )
    }

    if (fullScreenView) {
        Dialog(
            onDismissRequest = { fullScreenView = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                TruckView(
                    truck = state.truck,
                    placed = placed,
                    colorFor = colorFor,
                    axles = defaultAxleDraws(state.truck, overloaded),
                    showBody = showBody,
                    selectedIndex = selectedIndex,
                    onPalletTap = { selectedIndex = it },
                    cameraState = cameraState,
                    modifier = Modifier.fillMaxSize(),
                )
                FilledTonalButton(
                    onClick = { showBody = !showBody },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp).height(36.dp),
                ) {
                    Text(stringResource(if (showBody) R.string.fc_body_hide else R.string.fc_body_show))
                }
                Row(
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { cameraState.reset() }, modifier = Modifier.semantics { contentDescription = resetViewLabel }) {
                        Text("↺", style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = { fullScreenView = false }, modifier = Modifier.semantics { contentDescription = exitFullScreenLabel }) {
                        Text("×", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }

    state.suggestion?.let { suggestion ->
        SuggestionDialog(
            suggestion = suggestion,
            onApply = viewModel::acceptSuggestion,
            onSave = { saveSuggestedDialogOpen = true },
            onDismiss = viewModel::dismissSuggestion,
        )
        if (saveSuggestedDialogOpen) {
            val count = when (val result = suggestion.result) {
                is TruckSuggestion.Single -> 1
                is TruckSuggestion.Multiple -> result.trucks.size
                is TruckSuggestion.AxleAlternatives -> result.trucks.size
                is TruckSuggestion.Impossible -> 0
            }
            val defaults = (1..count).map { OrderNaming.defaultTruckName(orderPrefix, it) }
            SaveSuggestedOrdersDialog(
                count = count,
                defaultNames = defaults,
                onSave = { names ->
                    viewModel.saveSuggestionOrders(names, orderPrefix)
                    saveSuggestedDialogOpen = false
                },
                onDismiss = { saveSuggestedDialogOpen = false },
            )
        }
    }

    if (saveDialogOpen) {
        NameDialog(
            title = stringResource(R.string.fc_order_name_title),
            hint = stringResource(R.string.fc_order_name_hint, defaultOrderName),
            onConfirm = { name ->
                viewModel.saveCurrentOrder(name, orderPrefix)
                saveDialogOpen = false
            },
            onDismiss = { saveDialogOpen = false },
        )
    }
}
