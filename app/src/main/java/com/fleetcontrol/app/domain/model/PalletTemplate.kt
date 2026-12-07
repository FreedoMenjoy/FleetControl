package com.fleetcontrol.app.domain.model

import java.util.UUID

data class PalletTemplate(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val lengthMm: Int,
    val widthMm: Int,
    val heightMm: Int? = null,
    val weightKg: Double? = null,
    val stacking: StackingRule? = null,
    val canBePlacedOnTop: Boolean = false,
) {
    init {
        require(name.isNotBlank()) { "У шаблона должно быть название" }
        require(lengthMm > 0) { "Длина должна быть больше 0" }
        require(widthMm > 0) { "Ширина должна быть больше 0" }
        require(heightMm == null || heightMm > 0) { "Высота должна быть больше 0" }
        require(weightKg == null || weightKg >= 0) { "Вес не может быть отрицательным" }
    }

    fun toPallet(): Pallet = Pallet(PalletType.CUSTOM, lengthMm, widthMm, name)
}
