package com.fleetcontrol.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.PlacementMode
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckCatalog
import com.fleetcontrol.app.domain.model.TruckPresets
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.domain.placement.CargoPlanner
import com.fleetcontrol.app.domain.placement.TruckPicker
import com.fleetcontrol.app.domain.placement.TruckSuggestion
import com.fleetcontrol.app.domain.repository.SavedOrderRepository
import com.fleetcontrol.app.domain.repository.TemplateRepository
import com.fleetcontrol.app.domain.usecase.home.PlacePalletsUseCase
import com.fleetcontrol.app.domain.usecase.order.SaveOrderUseCase
import com.fleetcontrol.app.domain.usecase.template.SavePalletTemplateUseCase
import com.fleetcontrol.app.domain.usecase.template.SaveTruckTemplateUseCase
import com.fleetcontrol.app.domain.util.OrderNaming
import com.fleetcontrol.app.ui.common.Notice
import com.fleetcontrol.app.ui.common.UiText
import com.fleetcontrol.app.ui.common.toUiText
import com.fleetcontrol.app.ui.common.uiText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val DEFAULT_CUSTOM_TRUCK = Truck(lengthMm = 6000, widthMm = 2400, heightMm = 2400, maxLoadKg = 5000.0)

class HomeViewModel(
    templates: TemplateRepository,
    orders: SavedOrderRepository,
) : ViewModel() {

    private val placePallets = PlacePalletsUseCase()
    private val saveTruckTemplate = SaveTruckTemplateUseCase(templates)
    private val savePalletTemplate = SavePalletTemplateUseCase(templates)
    private val saveOrder = SaveOrderUseCase(orders)

    val truckTemplates: StateFlow<List<TruckTemplate>> = templates.truckTemplates
    val palletTemplates: StateFlow<List<PalletTemplate>> = templates.palletTemplates

    private var savedCustomTruck: Truck = DEFAULT_CUSTOM_TRUCK

    private val _frequentlyUsedTrucks = MutableStateFlow<List<Truck>>(emptyList())
    val frequentlyUsedTrucks: StateFlow<List<Truck>> = _frequentlyUsedTrucks.asStateFlow()
    val truckCatalog: StateFlow<TruckCatalog> = combine(templates.truckTemplates, _frequentlyUsedTrucks) { own, recent ->
        TruckCatalog(TruckPresets.all, own, recent)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TruckCatalog(TruckPresets.all, emptyList(), emptyList()))

    private fun rememberTruckUse(truck: Truck) {
        _frequentlyUsedTrucks.update { current ->
            (listOf(truck) + current.filterNot {
                it.name == truck.name && it.lengthMm == truck.lengthMm &&
                    it.widthMm == truck.widthMm && it.heightMm == truck.heightMm &&
                    it.cabinLengthMm == truck.cabinLengthMm && it.cabinGapMm == truck.cabinGapMm
            }).take(6)
        }
    }

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun selectTruck(truck: Truck) {
        rememberTruckUse(truck)
        _state.update { it.copy(truck = truck, isCustomTruck = false, result = null, truckError = null) }
    }

    fun selectCustomTruck() {
        _state.update {
            if (it.isCustomTruck) it
            else it.copy(truck = savedCustomTruck, isCustomTruck = true, result = null, truckError = null)
        }
    }

    fun copyTruckToCustom(truck: Truck = _state.value.truck) {
        val custom = truck.copy(name = null)
        savedCustomTruck = custom
        _state.update { it.copy(truck = custom, isCustomTruck = true, result = null, truckError = null) }
    }

    fun applyCustomTruck(truck: Truck) {
        savedCustomTruck = truck.copy(name = null)
        rememberTruckUse(truck)
        _state.update { it.copy(truck = truck, isCustomTruck = true, result = null, truckError = null) }
    }

    fun saveTruckAsTemplate(name: String, truck: Truck, prefix: String) {
        viewModelScope.launch {
            runCatching { saveTruckTemplate(name.ifBlank { null }, truck, prefix) }
                .onSuccess { t -> showNotice(uiText(R.string.fc_msg_template_saved, t.name)) }
                .onFailure { showNotice(it.toUiText(), isError = true) }
        }
    }

    fun savePalletAsTemplate(
        name: String,
        lengthMm: Int,
        widthMm: Int,
        heightMm: Int?,
        weightKg: Double?,
        stacking: StackingRule?,
        canBePlacedOnTop: Boolean,
        prefix: String,
    ) {
        viewModelScope.launch {
            runCatching {
                savePalletTemplate(name.ifBlank { null }, lengthMm, widthMm, heightMm, weightKg, stacking, canBePlacedOnTop, prefix)
            }
                .onSuccess { t -> showNotice(uiText(R.string.fc_msg_template_saved, t.name)) }
                .onFailure { showNotice(it.toUiText(), isError = true) }
        }
    }

    fun addCargo(item: CargoItem) {
        _state.update { it.copy(cargo = it.cargo + item, result = null, cargoError = null) }
    }

    fun removeCargo(id: String) {
        _state.update { it.copy(cargo = it.cargo.filterNot { c -> c.id == id }, result = null, cargoError = null) }
    }

    fun currentOrder(prefix: String): SavedOrder {
        val s = _state.value
        return SavedOrder(
            name = OrderNaming.defaultName(prefix), truck = s.truck, cargo = s.cargo,
            placed = s.result?.placed.orEmpty(), mode = s.result?.mode,
        )
    }

    fun saveCurrentOrder(name: String, prefix: String) {
        val s = _state.value
        if (s.cargo.isEmpty()) {
            showCargoError()
            return
        }
        viewModelScope.launch {
            runCatching { saveOrder(name.ifBlank { null }, s.truck, s.cargo, s.result, prefix) }
                .onSuccess { o -> showNotice(uiText(R.string.fc_msg_order_saved, o.name)) }
                .onFailure { showNotice(it.toUiText(), isError = true) }
        }
    }

    fun loadOrder(order: SavedOrder) {
        val result = if (order.hasPlacement) {
            CargoPlanner.describe(order.truck, order.cargo, order.placed, order.mode ?: PlacementMode.COMPACT)
        } else null
        _state.update {
            it.copy(
                truck = order.truck, isCustomTruck = true, cargo = order.cargo, result = result,
                cargoError = null, truckError = null,
            )
        }
    }

    fun placeCompact() = place(PlacementMode.COMPACT)

    fun placeAxleSafe() {
        val s = _state.value
        when {
            s.cargo.isEmpty() -> showCargoError()
            !s.truck.hasAxleData -> _state.update { it.copy(truckError = uiText(R.string.fc_err_need_axles)) }
            else -> place(PlacementMode.AXLE_SAFE)
        }
    }

    private fun place(mode: PlacementMode) {
        val snapshot = _state.value
        if (snapshot.cargo.isEmpty()) {
            showCargoError()
            return
        }
        _state.update { it.copy(isPlacing = true, cargoError = null, truckError = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) { placePallets(snapshot.truck, snapshot.cargo, mode) }
            _state.update { it.copy(result = result, isPlacing = false) }

            if (mode == PlacementMode.AXLE_SAFE && result.hasOverload) {
                _state.update { it.copy(isSuggesting = true) }
                val alternatives = withContext(Dispatchers.Default) {
                    TruckPicker.suggestAxleAlternatives(snapshot.cargo, snapshot.truck)
                }
                _state.update {
                    it.copy(
                        isSuggesting = false,
                        suggestion = Suggestion(alternatives, afterFailure = true),
                    )
                }
            }
        }
    }

    fun suggestTruck() = runSuggestion()


    private fun runSuggestion() {
        val cargo = _state.value.cargo
        if (cargo.isEmpty()) {
            showCargoError()
            return
        }
        _state.update { it.copy(isSuggesting = true, cargoError = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) { TruckPicker.suggest(cargo) }
            _state.update { it.copy(isSuggesting = false, suggestion = Suggestion(result, false)) }
        }
    }

    fun saveSuggestionOrders(names: List<String>, prefix: String) {
        val suggestion = _state.value.suggestion ?: return
        val assignments = when (val result = suggestion.result) {
            is TruckSuggestion.Single -> listOf(
                com.fleetcontrol.app.domain.placement.TruckAssignment(
                    result.size, _state.value.cargo.map { com.fleetcontrol.app.domain.placement.AssignedItem(it, it.quantity) },
                ),
            )
            is TruckSuggestion.Multiple -> result.trucks
            is TruckSuggestion.AxleAlternatives -> result.trucks.map { truck ->
                com.fleetcontrol.app.domain.placement.TruckAssignment(
                    com.fleetcontrol.app.domain.placement.TruckSize(truck.lengthMm, truck.widthMm, truck.heightMm, truck.maxLoadKg),
                    _state.value.cargo.map { com.fleetcontrol.app.domain.placement.AssignedItem(it, it.quantity) },
                    truck = truck,
                )
            }
            is TruckSuggestion.Impossible -> emptyList()
        }
        if (assignments.isEmpty()) return
        viewModelScope.launch {
            runCatching {
                assignments.forEachIndexed { index, assignment ->
                    val cargoPart = assignment.items.map { it.item.copy(quantity = it.quantity) }
                    val name = names.getOrNull(index)?.trim().takeUnless { it.isNullOrEmpty() }
                        ?: OrderNaming.defaultTruckName(prefix, index + 1)
                    saveOrder(name, assignment.truck ?: assignment.size.toTruck(), cargoPart, null, prefix)
                }
            }.onSuccess {
                showNotice(uiText(R.string.fc_msg_orders_saved, assignments.size))
                dismissSuggestion()
            }.onFailure { showNotice(it.toUiText(), isError = true) }
        }
    }

    fun acceptSuggestion() {
        val single = _state.value.suggestion?.result as? TruckSuggestion.Single
        if (single == null) {
            dismissSuggestion()
            return
        }
        _state.update {
            it.copy(
                truck = single.size.toTruck(), isCustomTruck = true, suggestion = null, result = null,
                cargoError = null, truckError = null,
            )
        }
        place(PlacementMode.COMPACT)
    }

    fun acceptAxleAlternative(truck: Truck) {
        rememberTruckUse(truck)
        _state.update {
            it.copy(
                truck = truck,
                isCustomTruck = false,
                suggestion = null,
                result = null,
                cargoError = null,
                truckError = null,
            )
        }
        place(PlacementMode.AXLE_SAFE)
    }

    fun dismissSuggestion() {
        _state.update { it.copy(suggestion = null) }
    }

    fun showNotice(text: UiText, isError: Boolean = false) {
        _state.update { it.copy(notice = Notice(text, isError)) }
    }

    fun showNotice(notice: Notice) {
        _state.update { it.copy(notice = notice) }
    }

    fun clearNotice() {
        _state.update { it.copy(notice = null) }
    }

    private fun showCargoError() {
        _state.update { it.copy(cargoError = uiText(R.string.fc_err_add_cargo_first)) }
    }
}
