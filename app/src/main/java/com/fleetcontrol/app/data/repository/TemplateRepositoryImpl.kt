package com.fleetcontrol.app.data.repository

import com.fleetcontrol.app.data.local.JsonFileStore
import com.fleetcontrol.app.data.mapper.palletTemplatesToJson
import com.fleetcontrol.app.data.mapper.toPalletTemplates
import com.fleetcontrol.app.data.mapper.toTruckTemplates
import com.fleetcontrol.app.data.mapper.truckTemplatesToJson
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.domain.repository.TemplateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class TemplateRepositoryImpl(private val store: JsonFileStore) : TemplateRepository {

    private val writeLock = Mutex()

    private val _pallets = MutableStateFlow(
        runCatching { store.read(PALLETS_FILE)?.toPalletTemplates() }.getOrNull() ?: emptyList()
    )
    private val _trucks = MutableStateFlow(
        runCatching { store.read(TRUCKS_FILE)?.toTruckTemplates() }.getOrNull() ?: emptyList()
    )

    override val palletTemplates: StateFlow<List<PalletTemplate>> = _pallets.asStateFlow()
    override val truckTemplates: StateFlow<List<TruckTemplate>> = _trucks.asStateFlow()

    override suspend fun savePalletTemplate(template: PalletTemplate) {
        _pallets.update { list -> upsert(list, template) { it.id } }
        persist { store.write(PALLETS_FILE, _pallets.value.palletTemplatesToJson()) }
    }

    override suspend fun deletePalletTemplate(id: String) {
        _pallets.update { list -> list.filterNot { it.id == id } }
        persist { store.write(PALLETS_FILE, _pallets.value.palletTemplatesToJson()) }
    }

    override suspend fun saveTruckTemplate(template: TruckTemplate) {
        _trucks.update { list -> upsert(list, template) { it.id } }
        persist { store.write(TRUCKS_FILE, _trucks.value.truckTemplatesToJson()) }
    }

    override suspend fun deleteTruckTemplate(id: String) {
        _trucks.update { list -> list.filterNot { it.id == id } }
        persist { store.write(TRUCKS_FILE, _trucks.value.truckTemplatesToJson()) }
    }

    private suspend fun persist(block: () -> Unit) {
        writeLock.withLock { withContext(Dispatchers.IO) { block() } }
    }

    private inline fun <T> upsert(list: List<T>, item: T, id: (T) -> String): List<T> =
        if (list.any { id(it) == id(item) }) list.map { if (id(it) == id(item)) item else it } else list + item

    private companion object {
        const val PALLETS_FILE = "pallet_templates.json"
        const val TRUCKS_FILE = "truck_templates.json"
    }
}
