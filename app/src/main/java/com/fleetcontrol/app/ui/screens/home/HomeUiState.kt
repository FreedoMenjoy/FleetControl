package com.fleetcontrol.app.ui.screens.home

import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.PlacementResult
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckPresets
import com.fleetcontrol.app.domain.placement.TruckSuggestion
import com.fleetcontrol.app.ui.common.Notice
import com.fleetcontrol.app.ui.common.UiText

data class HomeUiState(
    val truck: Truck = TruckPresets.all.first { it.name == "Фура 13,6 м" },
    val isCustomTruck: Boolean = false,
    val cargo: List<CargoItem> = emptyList(),
    val result: PlacementResult? = null,
    val isPlacing: Boolean = false,
    val cargoError: UiText? = null,
    val truckError: UiText? = null,
    val notice: Notice? = null,
    val isSuggesting: Boolean = false,
    val suggestion: Suggestion? = null,
)

data class Suggestion(val result: TruckSuggestion, val afterFailure: Boolean)
