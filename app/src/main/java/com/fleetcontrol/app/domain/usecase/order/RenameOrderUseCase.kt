package com.fleetcontrol.app.domain.usecase.order

import com.fleetcontrol.app.domain.repository.SavedOrderRepository

class RenameOrderUseCase(private val repository: SavedOrderRepository) {
    suspend operator fun invoke(id: String, newName: String): Boolean {
        val name = newName.trim()
        if (name.isEmpty()) return false
        val order = repository.orders.value.firstOrNull { it.id == id } ?: return false
        repository.save(order.copy(name = name))
        return true
    }
}
