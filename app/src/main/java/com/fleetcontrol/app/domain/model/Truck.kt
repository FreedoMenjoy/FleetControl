package com.fleetcontrol.app.domain.model

data class Truck(
    val lengthMm: Int,
    val widthMm: Int,
    val heightMm: Int,
    val maxLoadKg: Double,
    val name: String? = null,
    val axles: List<Axle> = emptyList(),
    val cabinLengthMm: Int = 1800,
    val cabinGapMm: Int = 50,
) {
    init {
        require(lengthMm > 0) { "Длина кузова должна быть больше 0" }
        require(widthMm > 0) { "Ширина кузова должна быть больше 0" }
        require(heightMm > 0) { "Высота кузова должна быть больше 0" }
        require(maxLoadKg > 0) { "Грузоподъёмность должна быть больше 0" }
        require(cabinLengthMm in 1800..4000) { "Длина кабины должна быть от 1,8 до 4 м" }
        require(cabinGapMm in 20..2000) { "Расстояние от кабины до кузова должно быть от 2 до 200 см" }
    }

    val volumeM3: Double
        get() = lengthMm.toDouble() * widthMm * heightMm / 1_000_000_000.0

    val hasAxleData: Boolean get() = axles.size >= 2
}
