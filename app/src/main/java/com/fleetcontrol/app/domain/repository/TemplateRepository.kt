package com.fleetcontrol.app.domain.repository

import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.TruckTemplate
import kotlinx.coroutines.flow.StateFlow

interface TemplateRepository {
    val palletTemplates: StateFlow<List<PalletTemplate>>
    val truckTemplates: StateFlow<List<TruckTemplate>>

    suspend fun savePalletTemplate(template: PalletTemplate)
    suspend fun deletePalletTemplate(id: String)
    suspend fun saveTruckTemplate(template: TruckTemplate)
    suspend fun deleteTruckTemplate(id: String)
}
