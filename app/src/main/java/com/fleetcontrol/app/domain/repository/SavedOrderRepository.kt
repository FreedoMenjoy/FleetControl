package com.fleetcontrol.app.domain.repository

import com.fleetcontrol.app.domain.model.SavedOrder
import kotlinx.coroutines.flow.StateFlow

interface SavedOrderRepository {
    val orders: StateFlow<List<SavedOrder>>

    suspend fun save(order: SavedOrder)
    suspend fun delete(id: String)
}
