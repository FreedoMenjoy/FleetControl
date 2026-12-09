package com.fleetcontrol.app.domain.usecase.template

import com.fleetcontrol.app.domain.model.PalletLimits
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.domain.repository.TemplateRepository
import com.fleetcontrol.app.domain.util.TemplateNaming

class SavePalletTemplateUseCase(private val repository: TemplateRepository) {
    suspend operator fun invoke(
        name: String?,
        lengthMm: Int,
        widthMm: Int,
        heightMm: Int?,
        weightKg: Double?,
        stacking: StackingRule?,
        canBePlacedOnTop: Boolean,
        namePrefix: String,
        editId: String? = null,
    ): PalletTemplate {
        require(PalletLimits.isValidSize(lengthMm, widthMm)) { "Размеры паллеты выходят за допустимые границы" }
        require(heightMm == null || heightMm in PalletLimits.MIN_HEIGHT_MM..PalletLimits.MAX_HEIGHT_MM) { "Высота выходит за допустимые границы" }
        require(weightKg == null || weightKg in PalletLimits.MIN_WEIGHT_KG..PalletLimits.MAX_WEIGHT_KG) { "Вес выходит за допустимые границы" }
        val others = repository.palletTemplates.value.filter { it.id != editId }.map { it.name }
        val template = PalletTemplate(
            id = editId ?: java.util.UUID.randomUUID().toString(),
            name = TemplateNaming.resolve(name, namePrefix, others),
            lengthMm = lengthMm,
            widthMm = widthMm,
            heightMm = heightMm,
            weightKg = weightKg,
            stacking = stacking,
            canBePlacedOnTop = canBePlacedOnTop,
        )
        repository.savePalletTemplate(template)
        return template
    }
}
