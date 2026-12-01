package com.fleetcontrol.app.domain.model

object TruckLimits {
    const val MIN_LENGTH_MM = 1_800
    const val MAX_LENGTH_MM = 20_000
    const val MIN_WIDTH_MM = 1_500
    const val MAX_WIDTH_MM = 2_600
    const val MIN_HEIGHT_MM = 1_400
    const val MAX_HEIGHT_MM = 3_200
    const val MIN_LOAD_KG = 500.0
    const val MAX_LOAD_KG = 44_000.0
    const val REFRIGERATED_WIDTH_MM = 2_550

    fun isWithin(lengthMm: Int, widthMm: Int, heightMm: Int, maxLoadKg: Double): Boolean =
        lengthMm in MIN_LENGTH_MM..MAX_LENGTH_MM &&
            widthMm in MIN_WIDTH_MM..MAX_WIDTH_MM &&
            heightMm in MIN_HEIGHT_MM..MAX_HEIGHT_MM &&
            maxLoadKg in MIN_LOAD_KG..MAX_LOAD_KG

    fun isWithin(truck: Truck): Boolean = isWithin(truck.lengthMm, truck.widthMm, truck.heightMm, truck.maxLoadKg)
}

object PalletLimits {
    const val MIN_SIDE_MM = 10
    const val MAX_LENGTH_MM = 20_000
    const val MAX_WIDTH_MM = 2_600
    const val MIN_HEIGHT_MM = 10
    const val MAX_HEIGHT_MM = 3_200
    const val MIN_WEIGHT_KG = 0.01
    const val MAX_WEIGHT_KG = 44_000.0
    const val MIN_QUANTITY = 1
    const val MAX_QUANTITY = 10_000

    fun isValidSize(lengthMm: Int, widthMm: Int): Boolean =
        lengthMm in MIN_SIDE_MM..MAX_LENGTH_MM && widthMm in MIN_SIDE_MM..MAX_WIDTH_MM

    fun isValid(item: CargoItem): Boolean =
        isValidSize(item.pallet.lengthMm, item.pallet.widthMm) &&
            item.heightMm in MIN_HEIGHT_MM..MAX_HEIGHT_MM &&
            item.weightKg in MIN_WEIGHT_KG..MAX_WEIGHT_KG &&
            item.quantity in MIN_QUANTITY..MAX_QUANTITY
}

object AxleLimits {
    const val MIN_DISTANCE_MM = 200
    const val MAX_DISTANCE_MM = 15_000
    const val MAX_AXLES = 10
    const val FIRST_AXLE_CLEARANCE_MM = 500
    const val REAR_AXLE_END_CLEARANCE_MM = 500
    const val MIN_LOAD_KG = 0.0
    const val MAX_LOAD_KG = 44_000.0

    fun firstAxleMinMm(truck: Truck): Int = -(truck.cabinLengthMm + truck.cabinGapMm)
    fun firstAxleMaxMm(truck: Truck): Int = -(truck.cabinGapMm + FIRST_AXLE_CLEARANCE_MM)

    fun isValid(axles: List<Axle>, bodyLengthMm: Int, cabinLengthMm: Int = 1800, cabinGapMm: Int = 50): Boolean {
        if (axles.isEmpty()) return true
        if (axles.size !in 2..MAX_AXLES) return false
        if (axles.any { it.emptyLoadKg !in MIN_LOAD_KG..MAX_LOAD_KG || it.maxLoadKg !in MIN_LOAD_KG..MAX_LOAD_KG }) return false
        val firstMin = -(cabinLengthMm + cabinGapMm)
        val firstMax = -(cabinGapMm + FIRST_AXLE_CLEARANCE_MM)
        if (axles.first().positionMm !in firstMin..firstMax) return false
        if (axles.drop(1).any { it.positionMm !in 0..(bodyLengthMm - REAR_AXLE_END_CLEARANCE_MM) }) return false
        return axles.zipWithNext().all { (a, b) ->
            (b.positionMm - a.positionMm) in MIN_DISTANCE_MM..MAX_DISTANCE_MM
        }
    }
}
