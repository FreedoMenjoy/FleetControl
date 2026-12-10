package com.fleetcontrol.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.AxleLimits
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckPresets
import com.fleetcontrol.app.domain.placement.TruckSuggestion
import com.fleetcontrol.app.domain.util.OrderNaming
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatMeters
import com.fleetcontrol.app.ui.common.formatMetersMin1
import com.fleetcontrol.app.ui.common.formatThousands
import com.fleetcontrol.app.ui.common.truckDisplayName
import java.text.SimpleDateFormat
import java.util.Date
import com.fleetcontrol.app.ui.AppViewModelProvider
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.Notice
import com.fleetcontrol.app.ui.common.cargoTitle
import com.fleetcontrol.app.ui.common.ExportFormat
import com.fleetcontrol.app.ui.common.rememberOrderExporter
import com.fleetcontrol.app.ui.common.toUiText
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcSnackbar
import com.fleetcontrol.app.ui.components.SideNotice
import com.fleetcontrol.app.ui.components.FcSegmented
import com.fleetcontrol.app.ui.components.FcNameSheet
import com.fleetcontrol.app.ui.components.FcPalletInfoCard
import com.fleetcontrol.app.ui.components.forms.AxleDraft
import com.fleetcontrol.app.ui.components.forms.TruckFormState
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.render.cargoColor
import com.fleetcontrol.app.ui.render.defaultAxleDraws
import com.fleetcontrol.app.ui.screens.home.components.HomeViewport
import com.fleetcontrol.app.ui.screens.home.components.CargoFormState
import com.fleetcontrol.app.ui.screens.home.components.ResultStep
import com.fleetcontrol.app.ui.screens.home.components.CargoStep
import com.fleetcontrol.app.ui.screens.home.components.PalletTemplateDraft
import com.fleetcontrol.app.ui.screens.home.components.AxleHelpSheet
import com.fleetcontrol.app.ui.screens.home.components.ExportSheet
import com.fleetcontrol.app.ui.screens.home.components.SaveOrderEntry
import com.fleetcontrol.app.ui.screens.home.components.SaveOrdersSheet
import com.fleetcontrol.app.ui.screens.home.components.SuggestionSheet
import com.fleetcontrol.app.ui.screens.home.components.SaveSuggestedOrdersDialog
import com.fleetcontrol.app.ui.screens.home.components.TruckPickerSheet
import com.fleetcontrol.app.ui.screens.home.components.TruckStep
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.LocalColorBlindMode

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.state.collectAsState()
    val truckTemplates by viewModel.truckTemplates.collectAsState()
    val palletTemplates by viewModel.palletTemplates.collectAsState()
    val colorBlind = LocalColorBlindMode.current
    val locale = LocalAppLocale.current
    val c = FcTheme.colors

    val templatePrefix = stringResource(R.string.fc_default_template_prefix)
    val orderPrefix = stringResource(R.string.fc_default_order_prefix)
    val exporter = rememberOrderExporter { viewModel.showNotice(it) }

    var step by rememberSaveable { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    LaunchedEffect(step) { scrollState.scrollTo(0) }
    var saveDialogOpen by remember { mutableStateOf(false) }
    var suggestionSaveOpen by remember { mutableStateOf(false) }
    var showBody by rememberSaveable { mutableStateOf(true) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var pickerOpen by remember { mutableStateOf(false) }
    var axleHelpOpen by remember { mutableStateOf(false) }
    var pendingTemplateTruck by remember { mutableStateOf<Truck?>(null) }
    var pendingPalletTemplate by remember { mutableStateOf<PalletTemplateDraft?>(null) }

    var mode by rememberSaveable { mutableIntStateOf(0) }
    var lastAppliedMode by rememberSaveable { mutableIntStateOf(0) }
    var removedItem by remember { mutableStateOf<CargoItem?>(null) }
    var exportOpen by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val cargoForm = remember { CargoFormState() }

    val form = remember(locale) { TruckFormState(state.truck, locale) }
    var edited by remember { mutableStateOf(state.isCustomTruck) }
    var skipNextFormRefresh by remember { mutableStateOf(false) }
    LaunchedEffect(state.truck, state.isCustomTruck) {
        if (skipNextFormRefresh) {
            skipNextFormRefresh = false
        } else {
            form.fill(state.truck, locale)
        }
        edited = state.isCustomTruck
    }

    fun truckDims(t: Truck): String = ctx.getString(
        R.string.fc_tpl_truck_sub,
        formatMetersMin1(t.lengthMm, locale), formatMetersMin1(t.widthMm, locale),
        formatMetersMin1(t.heightMm, locale), formatThousands(t.maxLoadKg, locale),
    )

    fun palletsText(count: Int): String = ctx.resources.getQuantityString(R.plurals.fc_pallets_count, count, count)

    fun orderDateName(): String = ctx.getString(
        R.string.fc_sheet_order_from, SimpleDateFormat("d MMMM", locale).format(Date()),
    )

    fun applyTruck(): Boolean {
        if (!edited && !state.isCustomTruck) return true
        if (!form.isValid()) {
            viewModel.showNotice(com.fleetcontrol.app.ui.common.uiText(R.string.fc_err_check_values), isError = true)
            return false
        }
        return runCatching { form.build() }.fold(
            onSuccess = { viewModel.applyCustomTruck(it); true },
            onFailure = { viewModel.showNotice(it.toUiText(), isError = true); false },
        )
    }

    fun placeByMode(modeIndex: Int) {
        if (modeIndex == 1) viewModel.placeAxleSafe() else viewModel.placeCompact()
    }

    fun goToResult() {
        if (!cargoForm.isValid()) {
            viewModel.showNotice(com.fleetcontrol.app.ui.common.uiText(R.string.fc_err_check_values), isError = true)
            return
        }
        if (state.cargo.isNotEmpty()) {
            val applied = mode
            lastAppliedMode = applied
            mode = 1 - applied
            placeByMode(applied)
        }
        step = 2
    }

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

    val topNotice = remember(state.notice, state.cargoError, state.truckError) {
        state.notice ?: (state.cargoError ?: state.truckError)?.let { Notice(it, isError = true) }
    }

    Box(Modifier.fillMaxSize()) {
        SideNotice(notice = topNotice, onDismiss = viewModel::clearNotice)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .imePadding(),
        ) {
            HomeViewport(
                truck = state.truck,
                placed = placed,
                colorFor = colorFor,
                axles = defaultAxleDraws(state.truck, overloaded),
                showBody = showBody,
                onToggleBody = { showBody = !showBody },
                selectedIndex = selectedIndex,
                onPalletTap = { selectedIndex = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                selectedPalletInfo = {
                    if (selectedPallet != null && selectedItem != null) {
                        FcPalletInfoCard(
                            color = colorFor(selectedItem.id),
                            title = cargoTitle(ctx, selectedItem),
                            meta = ctx.getString(
                                R.string.fc_cargo_details,
                                selectedPallet.lengthMm, selectedPallet.widthMm, selectedPallet.heightMm,
                                formatKg(selectedPallet.weightKg),
                            ),
                            tier = selectedPallet.tier + 1,
                            distanceText = formatMeters(selectedPallet.xMm, locale),
                            onClose = { selectedIndex = null },
                        )
                    }
                },
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp),
                color = c.bgSurface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            ) {
                Column(
                    Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {

                    if (selectedPallet != null && selectedItem != null) {
                        FcPalletInfoCard(
                            color = colorFor(selectedItem.id),
                            title = cargoTitle(ctx, selectedItem),
                            meta = ctx.getString(
                                R.string.fc_cargo_details,
                                selectedPallet.lengthMm, selectedPallet.widthMm, selectedPallet.heightMm,
                                formatKg(selectedPallet.weightKg),
                            ),
                            tier = selectedPallet.tier + 1,
                            distanceText = formatMeters(selectedPallet.xMm, locale),
                            onClose = { selectedIndex = null },
                        )
                    }

                    FcSegmented(
                        options = listOf(
                            stringResource(R.string.fc_home_step_truck),
                            stringResource(R.string.fc_home_step_cargo),
                            stringResource(R.string.fc_home_step_result),
                        ),
                        selectedIndex = step,
                        onSelect = { target ->
                            if (step == 0 && target != 0 && !applyTruck()) return@FcSegmented
                            if (target == 2 && step != 2) {
                                goToResult()
                            } else {
                                step = target
                            }
                        },
                        numbered = true,
                    )

                    when (step) {
                        0 -> TruckStep(
                            truck = state.truck,
                            isCustom = state.isCustomTruck,
                            edited = edited,
                            form = form,
                            onEdit = { edited = true },
                            onPickPreset = viewModel::selectTruck,
                            onPickCustom = {
                                if (!edited && !state.isCustomTruck) viewModel.copyTruckToCustom() else edited = true
                            },
                            onAllTrucks = { pickerOpen = true },
                            onToCargo = {
                                val fallbackTruck = TruckPresets.all.first { it.name == "Грузовик 5 т" }
                                viewModel.selectTruck(fallbackTruck)
                                edited = false
                                step = 1
                            },
                            onSaveTemplate = {
                                runCatching { form.build() }
                                    .onSuccess { pendingTemplateTruck = it }
                                    .onFailure { viewModel.showNotice(it.toUiText(), isError = true) }
                            },
                            onAxleHelp = { axleHelpOpen = true },
                            onApplyTruck = {
                                if (form.isValid()) {
                                    runCatching { form.build() }
                                        .onSuccess { skipNextFormRefresh = it != state.truck || !state.isCustomTruck; viewModel.applyCustomTruck(it) }
                                        .onFailure { viewModel.showNotice(it.toUiText(), isError = true) }
                                } else {
                                    viewModel.showNotice(com.fleetcontrol.app.ui.common.uiText(R.string.fc_err_check_values), isError = true)
                                }
                            },
                        )

                        1 -> CargoStep(
                            form = cargoForm,
                            cargo = state.cargo,
                            palletTemplates = palletTemplates,
                            onOpenList = { goToResult() },
                            onSaveTemplate = {
                                runCatching { cargoForm.buildTemplateDraft() }
                                    .onSuccess { pendingPalletTemplate = it }
                                    .onFailure { viewModel.showNotice(it.toUiText(), isError = true) }
                            },
                        )

                        else -> ResultStep(
                            truck = state.truck,
                            cargo = state.cargo,
                            result = state.result,
                            isPlacing = state.isPlacing,
                            isSuggesting = state.isSuggesting,
                            mode = mode,
                            colorFor = { cargoColor(it, colorBlind) },
                            onAddCargo = { step = 1 },
                            onRemove = { item ->
                                viewModel.removeCargo(item.id)
                                removedItem = item
                                if (state.cargo.size > 1) placeByMode(lastAppliedMode)
                            },
                            onPlace = { applied ->
                                lastAppliedMode = applied
                                mode = 1 - applied
                                placeByMode(applied)
                            },
                            onSuggest = viewModel::suggestTruck,
                            onSaveOrder = { saveDialogOpen = true },
                            onExport = { exportOpen = true },
                        )
                    }

                }
            }
        }

        if (step < 2) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.35f to c.bgSurface,
                            1f to c.bgSurface,
                        ),
                    )
                    .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (step == 0 && form.axleRows.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FcButton(
                                text = stringResource(R.string.fc_axle_add),
                                onClick = {
                                    if (form.axleRows.size < AxleLimits.MAX_AXLES) {
                                        form.axleRows.add(AxleDraft())
                                        edited = true
                                    }
                                },
                                style = FcButtonStyle.Tonal,
                                icon = FcIcons.Plus,
                                enabled = form.axleRows.size < AxleLimits.MAX_AXLES,
                                modifier = Modifier.weight(1f),
                            )
                            FcButton(
                                text = stringResource(R.string.fc_home_axles_clear),
                                onClick = {
                                    form.axleRows.clear()
                                    edited = true
                                },
                                style = FcButtonStyle.Outline,
                            )
                        }
                    }
                    if (step == 0) {
                        FcButton(
                            text = stringResource(R.string.fc_home_next_cargo),
                            onClick = { if (applyTruck()) step = 1 },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        val qty = cargoForm.quantity.trim().toIntOrNull()
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FcButton(
                                text = stringResource(R.string.fc_cargo_to_result),
                                onClick = { goToResult() },
                                style = FcButtonStyle.Tonal,
                                enabled = state.cargo.isNotEmpty() && !state.isPlacing,
                                loading = state.isPlacing,
                                modifier = Modifier.weight(1f),
                            )
                            FcButton(
                                text = if (qty != null && qty > 0) {
                                    stringResource(R.string.fc_cargo_add_n, qty)
                                } else {
                                    stringResource(R.string.fc_cargo_add)
                                },
                                onClick = {
                                    runCatching { cargoForm.buildItem() }
                                        .onSuccess { item ->
                                            viewModel.addCargo(item)
                                            viewModel.showNotice(
                                                com.fleetcontrol.app.ui.common.uiText(
                                                    R.string.fc_cargo_added_confirmation,
                                                    item.quantity,
                                                ),
                                            )
                                        }
                                        .onFailure { viewModel.showNotice(it.toUiText(), isError = true) }
                                },
                                icon = FcIcons.Plus,
                                modifier = Modifier.weight(1f),
                                wrapText = true,
                            )
                        }
                    }
                }
            }
        }

        if (step == 2) {
            removedItem?.let { item ->
                Box(Modifier.fillMaxSize()) {
                    FcSnackbar(
                        message = stringResource(R.string.fc_snack_removed, cargoTitle(LocalContext.current, item)),
                        action = stringResource(R.string.fc_snack_undo),
                        onAction = {
                            viewModel.addCargo(item)
                            removedItem = null
                            placeByMode(lastAppliedMode)
                        },
                        onTimeout = { removedItem = null },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    )
                }
            }
        }

        if (pickerOpen) {
            TruckPickerSheet(
                currentTruck = state.truck,
                currentIsCustom = state.isCustomTruck || edited,
                templates = truckTemplates,
                onSelect = { truck, fromTemplate ->
                    if (fromTemplate) viewModel.applyCustomTruck(truck) else viewModel.selectTruck(truck)
                },
                onEditAsCustom = { truck ->
                    viewModel.selectTruck(truck)
                    viewModel.copyTruckToCustom()
                },
                onDismiss = { pickerOpen = false },
            )
        }

        if (axleHelpOpen) AxleHelpSheet(onDismiss = { axleHelpOpen = false })

        pendingTemplateTruck?.let { built ->
            FcNameSheet(
                title = stringResource(R.string.fc_template_name_title),
                label = stringResource(R.string.fc_sheet_order_name),
                initial = "",
                placeholder = "$templatePrefix N",
                allowBlank = true,
                onSave = { name ->
                    viewModel.saveTruckAsTemplate(name, built, templatePrefix)
                    pendingTemplateTruck = null
                },
                onDismiss = { pendingTemplateTruck = null },
            )
        }

        pendingPalletTemplate?.let { p ->
            FcNameSheet(
                title = stringResource(R.string.fc_template_name_title),
                label = stringResource(R.string.fc_sheet_order_name),
                initial = "",
                placeholder = "$templatePrefix N",
                allowBlank = true,
                onSave = { name ->
                    viewModel.savePalletAsTemplate(
                        name, p.lengthMm, p.widthMm, p.heightMm, p.weightKg, p.stacking, p.canBePlacedOnTop, templatePrefix,
                    )
                    pendingPalletTemplate = null
                },
                onDismiss = { pendingPalletTemplate = null },
            )
        }

        state.suggestion?.let { suggestion ->
            SuggestionSheet(
                suggestion = suggestion,
                onApply = viewModel::acceptSuggestion,
                onApplyAxleAlternative = viewModel::acceptAxleAlternative,
                onSaveOrders = { suggestionSaveOpen = true },
                onDismiss = viewModel::dismissSuggestion,
            )
        }

        if (exportOpen) {
            val total = state.cargo.sumOf { it.quantity }
            val truckName = state.truck.name?.takeIf { it.isNotBlank() }?.let { truckDisplayName(ctx, it) + ", " }.orEmpty()
            ExportSheet(
                title = orderDateName() + ", " + palletsText(total),
                subtitle = truckName + truckDims(state.truck),
                onSave = { format ->
                    val order = viewModel.currentOrder(orderDateName())
                    if (format == 0) exporter.save(order, ExportFormat.PDF) else exporter.save(order, ExportFormat.JSON)
                },
                onShare = { format ->
                    val order = viewModel.currentOrder(orderDateName())
                    if (format == 0) exporter.share(order, ExportFormat.PDF) else exporter.share(order, ExportFormat.JSON)
                },
                onDismiss = { exportOpen = false },
            )
        }

        if (suggestionSaveOpen) {
            val suggestedCount = when (val result = state.suggestion?.result) {
                is TruckSuggestion.Single -> 1
                is TruckSuggestion.Multiple -> result.trucks.size
                is TruckSuggestion.AxleAlternatives -> result.trucks.size
                is TruckSuggestion.Impossible, null -> 0
            }
            if (suggestedCount > 0) {
                val defaults = remember(suggestedCount, orderPrefix) {
                    (1..suggestedCount).map { OrderNaming.defaultTruckName(orderPrefix, it) }
                }
                SaveSuggestedOrdersDialog(
                    count = suggestedCount,
                    defaultNames = defaults,
                    onSave = { names ->
                        viewModel.saveSuggestionOrders(names, orderPrefix)
                        suggestionSaveOpen = false
                    },
                    onDismiss = { suggestionSaveOpen = false },
                )
            }
        }

        if (saveDialogOpen) {
            SaveOrdersSheet(
                title = stringResource(R.string.fc_order_name_title),
                intro = stringResource(R.string.fc_sheet_save_order_intro),
                entries = listOf(
                    SaveOrderEntry(
                        label = stringResource(R.string.fc_sheet_order_name),
                        helper = stringResource(
                            R.string.fc_sheet_order_helper_single,
                            truckDims(state.truck), palletsText(state.cargo.sumOf { it.quantity }),
                        ),
                    ),
                ),
                placeholder = "$orderPrefix N",
                onSave = { names ->
                    viewModel.saveCurrentOrder(names.firstOrNull().orEmpty(), orderPrefix)
                    saveDialogOpen = false
                },
                onDismiss = { saveDialogOpen = false },
            )
        }
    }
}
