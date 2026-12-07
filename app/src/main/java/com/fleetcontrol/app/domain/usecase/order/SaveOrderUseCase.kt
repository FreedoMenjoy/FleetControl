package com.fleetcontrol.app.domain.usecase.order

import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.OrderValidationException
import com.fleetcontrol.app.domain.model.OrderValidator
import com.fleetcontrol.app.domain.model.PlacementResult
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.repository.SavedOrderRepository
import com.fleetcontrol.app.domain.util.OrderNaming

class SaveOrderUseCase(private val repository: SavedOrderRepository) {
    suspend operator fun invoke(
        name: String?,
        truck: Truck,
        cargo: List<CargoItem>,
        placement: PlacementResult?,
        namePrefix: String,
    ): SavedOrder {
        val order = SavedOrder(
            name = OrderNaming.resolve(name, namePrefix),
            truck = truck,
            cargo = cargo,
            placed = placement?.placed.orEmpty(),
            mode = placement?.mode,
        )
        if (!OrderValidator.isValid(order)) throw OrderValidationException()
        repository.save(order)
        return order
    }
}
