package com.fleetcontrol.app.domain.model

object AxleLayout {

    class Entry(
        val positionMm: Int,
        val wheelsPerSide: Int,
        val emptyLoadKg: Double,
        val maxLoadKg: Double,
    )

    fun build(entries: List<Entry>): List<Axle> {
        require(entries.size in 2..10) { "Количество осей должно быть от 2 до 10" }
        return entries.map { entry ->
            Axle(entry.positionMm, entry.emptyLoadKg, entry.maxLoadKg, entry.wheelsPerSide)
        }
    }
}
