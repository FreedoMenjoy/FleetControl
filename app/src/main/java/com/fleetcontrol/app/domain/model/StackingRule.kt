package com.fleetcontrol.app.domain.model

data class StackingRule(
    val maxLoadOnTopKg: Double,
    val maxTiers: Int,
) {
    init {
        require(maxLoadOnTopKg > 0) { "Допустимый вес сверху должен быть больше 0" }
        require(maxTiers >= 2) { "Число ярусов должно быть не меньше 2" }
    }
}
