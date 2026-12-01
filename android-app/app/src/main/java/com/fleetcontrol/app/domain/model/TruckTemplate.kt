package com.fleetcontrol.app.domain.model

import java.util.UUID

data class TruckTemplate(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val lengthMm: Int,
    val widthMm: Int,
    val heightMm: Int,
    val maxLoadKg: Double,
    val axles: List<Axle> = emptyList(),
    val cabinLengthMm: Int = 1800,
    val cabinGapMm: Int = 50,
) {
    init {
        require(name.isNotBlank()) { "У шаблона должно быть название" }
    }

    fun toTruck(): Truck = Truck(
        lengthMm = lengthMm,
        widthMm = widthMm,
        heightMm = heightMm,
        maxLoadKg = maxLoadKg,
        name = name,
        axles = axles,
        cabinLengthMm = cabinLengthMm,
        cabinGapMm = cabinGapMm,
    )
}
