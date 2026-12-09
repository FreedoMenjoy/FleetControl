package com.fleetcontrol.app.domain.model

import java.util.UUID
import kotlin.math.floor

data class CargoItem(
    val id: String = UUID.randomUUID().toString(),
    val pallet: Pallet,
    val quantity: Int,
    val heightMm: Int,
    val weightKg: Double,
    val stacking: StackingRule? = null,
    val canBePlacedOnTop: Boolean = false,
) {
    init {
        require(quantity > 0) { "Количество должно быть больше 0" }
        require(heightMm > 0) { "Высота должна быть больше 0" }
        require(weightKg >= 0) { "Вес не может быть отрицательным" }
    }

    val isStackable: Boolean get() = stacking != null

    val canSitOnTop: Boolean get() = stacking != null || canBePlacedOnTop

    val maxIdenticalTiers: Int
        get() {
            val rule = stacking ?: return 1
            val byWeight = if (weightKg > 0) 1 + floor(rule.maxLoadOnTopKg / weightKg).toInt() else rule.maxTiers
            return minOf(rule.maxTiers, byWeight)
        }

    val totalWeightKg: Double get() = weightKg * quantity

    val totalVolumeM3: Double
        get() = pallet.lengthMm.toDouble() * pallet.widthMm * heightMm * quantity / 1_000_000_000.0
}
