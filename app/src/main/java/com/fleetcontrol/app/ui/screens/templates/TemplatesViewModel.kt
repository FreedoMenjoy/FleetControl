package com.fleetcontrol.app.ui.screens.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.domain.repository.TemplateRepository
import com.fleetcontrol.app.domain.usecase.template.SavePalletTemplateUseCase
import com.fleetcontrol.app.domain.usecase.template.SaveTruckTemplateUseCase
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TemplatesViewModel(private val templates: TemplateRepository) : ViewModel() {

    private val savePallet = SavePalletTemplateUseCase(templates)
    private val saveTruck = SaveTruckTemplateUseCase(templates)

    val palletTemplates: StateFlow<List<PalletTemplate>> = templates.palletTemplates
    val truckTemplates: StateFlow<List<TruckTemplate>> = templates.truckTemplates

    fun savePalletTemplate(
        editId: String?, name: String, lengthMm: Int, widthMm: Int, heightMm: Int?, weightKg: Double?,
        stacking: StackingRule?, canBePlacedOnTop: Boolean, prefix: String,
    ) {
        viewModelScope.launch {
            runCatching {
                savePallet(name.ifBlank { null }, lengthMm, widthMm, heightMm, weightKg, stacking, canBePlacedOnTop, prefix, editId)
            }
        }
    }

    fun saveTruckTemplate(editId: String?, name: String, truck: Truck, prefix: String) {
        viewModelScope.launch { runCatching { saveTruck(name.ifBlank { null }, truck, prefix, editId) } }
    }

    fun deletePalletTemplate(id: String) {
        viewModelScope.launch { templates.deletePalletTemplate(id) }
    }

    fun deleteTruckTemplate(id: String) {
        viewModelScope.launch { templates.deleteTruckTemplate(id) }
    }
}
