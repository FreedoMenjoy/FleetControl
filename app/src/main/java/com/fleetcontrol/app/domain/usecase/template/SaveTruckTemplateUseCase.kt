package com.fleetcontrol.app.domain.usecase.template

import com.fleetcontrol.app.domain.model.AxleLimits
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckLimits
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.domain.repository.TemplateRepository
import com.fleetcontrol.app.domain.util.TemplateNaming

class SaveTruckTemplateUseCase(private val repository: TemplateRepository) {
    suspend operator fun invoke(
        name: String?,
        truck: Truck,
        namePrefix: String,
        editId: String? = null,
    ): TruckTemplate {
        require(TruckLimits.isWithin(truck)) { "Размеры кузова выходят за допустимые границы" }
        require(AxleLimits.isValid(truck.axles, truck.lengthMm, truck.cabinLengthMm, truck.cabinGapMm)) { "Параметры осей выходят за допустимые границы" }
        val others = repository.truckTemplates.value.filter { it.id != editId }.map { it.name }
        val template = TruckTemplate(
            id = editId ?: java.util.UUID.randomUUID().toString(),
            name = TemplateNaming.resolve(name, namePrefix, others),
            lengthMm = truck.lengthMm,
            widthMm = truck.widthMm,
            heightMm = truck.heightMm,
            maxLoadKg = truck.maxLoadKg,
            axles = truck.axles,
            cabinLengthMm = truck.cabinLengthMm,
            cabinGapMm = truck.cabinGapMm,
        )
        repository.saveTruckTemplate(template)
        return template
    }
}
