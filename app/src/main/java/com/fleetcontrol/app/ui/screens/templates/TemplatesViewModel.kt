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
import com.fleetcontrol.app.ui.common.Notice
import com.fleetcontrol.app.ui.common.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TemplatesViewModel(private val templates: TemplateRepository) : ViewModel() {

    private val savePallet = SavePalletTemplateUseCase(templates)
    private val saveTruck = SaveTruckTemplateUseCase(templates)

    val palletTemplates: StateFlow<List<PalletTemplate>> = templates.palletTemplates
    val truckTemplates: StateFlow<List<TruckTemplate>> = templates.truckTemplates

    private val _notice = MutableStateFlow<Notice?>(null)
    val notice: StateFlow<Notice?> = _notice.asStateFlow()

    fun savePalletTemplate(
        editId: String?, name: String, lengthMm: Int, widthMm: Int, heightMm: Int?, weightKg: Double?,
        stacking: StackingRule?, canBePlacedOnTop: Boolean, prefix: String,
    ) {
        viewModelScope.launch {
            runCatching {
                savePallet(name.ifBlank { null }, lengthMm, widthMm, heightMm, weightKg, stacking, canBePlacedOnTop, prefix, editId)
            }.onFailure { _notice.value = Notice(it.toUiText(), isError = true) }
        }
    }

    fun saveTruckTemplate(editId: String?, name: String, truck: Truck, prefix: String) {
        viewModelScope.launch {
            runCatching { saveTruck(name.ifBlank { null }, truck, prefix, editId) }
                .onFailure { _notice.value = Notice(it.toUiText(), isError = true) }
        }
    }

    fun deletePalletTemplate(id: String) {
        viewModelScope.launch {
            runCatching { templates.deletePalletTemplate(id) }
                .onFailure { _notice.value = Notice(it.toUiText(), isError = true) }
        }
    }

    fun deleteTruckTemplate(id: String) {
        viewModelScope.launch {
            runCatching { templates.deleteTruckTemplate(id) }
                .onFailure { _notice.value = Notice(it.toUiText(), isError = true) }
        }
    }

    fun clearNotice() { _notice.value = null }
}
