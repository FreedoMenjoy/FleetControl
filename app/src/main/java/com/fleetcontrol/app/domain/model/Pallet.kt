package com.fleetcontrol.app.domain.model

data class Pallet(
    val type: PalletType,
    val lengthMm: Int,
    val widthMm: Int,
    val name: String? = null,
) {
    init {
        require(lengthMm > 0) { "Длина паллеты должна быть больше 0" }
        require(widthMm > 0) { "Ширина паллеты должна быть больше 0" }
    }

    val areaM2: Double get() = lengthMm.toDouble() * widthMm / 1_000_000.0

    companion object {
        fun standard(type: PalletType): Pallet {
            require(type.isStandard) { "Для CUSTOM нужно указать размеры вручную" }
            return Pallet(type, type.standardLengthMm!!, type.standardWidthMm!!)
        }
    }
}
