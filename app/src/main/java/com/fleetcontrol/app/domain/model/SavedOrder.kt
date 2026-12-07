package com.fleetcontrol.app.domain.model

import java.util.UUID

data class SavedOrder(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val truck: Truck,
    val cargo: List<CargoItem>,
    val placed: List<PlacedCargo> = emptyList(),
    val mode: PlacementMode? = null,
) {
    val totalPallets: Int get() = cargo.sumOf { it.quantity }

    val totalWeightKg: Double get() = cargo.sumOf { it.totalWeightKg }

    val totalVolumeM3: Double get() = cargo.sumOf { it.totalVolumeM3 }

    val isOverweight: Boolean get() = totalWeightKg > truck.maxLoadKg

    val hasPlacement: Boolean get() = placed.isNotEmpty()
}
