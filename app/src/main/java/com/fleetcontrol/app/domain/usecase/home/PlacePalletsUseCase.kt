package com.fleetcontrol.app.domain.usecase.home

import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.PlacementMode
import com.fleetcontrol.app.domain.model.PlacementResult
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.placement.CargoPlanner

class PlacePalletsUseCase {
    operator fun invoke(truck: Truck, cargo: List<CargoItem>, mode: PlacementMode): PlacementResult =
        CargoPlanner.plan(truck, cargo, mode)
}
