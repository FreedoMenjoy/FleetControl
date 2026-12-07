package com.fleetcontrol.app.domain.model

data class Axle(
    val positionMm: Int,
    val emptyLoadKg: Double,
    val maxLoadKg: Double,
    val wheelsPerSide: Int = 1,
) {
    init {
        require(maxLoadKg >= 0) { "Допустимая нагрузка на ось не может быть отрицательной" }
        require(emptyLoadKg in 0.0..maxLoadKg) { "Нагрузка без груза должна быть от 0 до допустимой" }
        require(wheelsPerSide in 1..2) { "Колёс на стороне может быть 1 или 2" }
    }

    val tireCount: Int get() = wheelsPerSide * 2

    val reserveKg: Double get() = maxLoadKg - emptyLoadKg
}
