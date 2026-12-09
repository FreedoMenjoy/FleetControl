package com.fleetcontrol.app.domain.model

data class AxleLoad(
    val axle: Axle,
    val loadKg: Double,
) {
    val overloadKg: Double
        get() {
            val raw = loadKg - axle.maxLoadKg
            return if (raw > 0.5) raw else 0.0
        }

    val isOverloaded: Boolean get() = overloadKg > 0.0

    val ratio: Double
        get() = if (axle.maxLoadKg == 0.0) (if (loadKg > 0.0) 1e9 else 0.0) else loadKg / axle.maxLoadKg
}

enum class PlacementWarning {
    SOME_NOT_PLACED,

    OVER_CAPACITY,

    AXLES_OVERLOADED,

    NO_AXLE_DATA,
}

data class PlacementResult(
    val mode: PlacementMode,
    val placed: List<PlacedCargo>,
    val notPlacedCount: Int,
    val axleLoads: List<AxleLoad>,
    val warnings: Set<PlacementWarning>,
) {
    val placedCount: Int get() = placed.size
    val placedWeightKg: Double get() = placed.sumOf { it.weightKg }
    val hasOverload: Boolean get() = axleLoads.any { it.isOverloaded }
}
