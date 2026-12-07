package com.fleetcontrol.app.data.repository

import com.fleetcontrol.app.data.local.JsonFileStore
import com.fleetcontrol.app.data.mapper.ordersToJson
import com.fleetcontrol.app.data.mapper.toOrders
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.domain.repository.SavedOrderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class SavedOrderRepositoryImpl(private val store: JsonFileStore) : SavedOrderRepository {

    private val writeLock = Mutex()

    private val _orders = MutableStateFlow(
        runCatching { store.read(FILE)?.toOrders() }.getOrNull() ?: emptyList()
    )
    override val orders: StateFlow<List<SavedOrder>> = _orders.asStateFlow()

    override suspend fun save(order: SavedOrder) {
        _orders.update { list ->
            if (list.any { it.id == order.id }) list.map { if (it.id == order.id) order else it } else list + order
        }
        persist()
    }

    override suspend fun delete(id: String) {
        _orders.update { list -> list.filterNot { it.id == id } }
        persist()
    }

    private suspend fun persist() {
        writeLock.withLock { withContext(Dispatchers.IO) { store.write(FILE, _orders.value.ordersToJson()) } }
    }

    private companion object {
        const val FILE = "saved_orders.json"
    }
}
