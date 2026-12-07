package com.fleetcontrol.app.domain.placement

import com.fleetcontrol.app.domain.model.Axle
import com.fleetcontrol.app.domain.model.AxleLoad
import com.fleetcontrol.app.domain.model.PlacedCargo

object AxleCalculator {
    private const val ARTICULATION_GAP_MM = 4000.0
    private const val KINGPIN_SETBACK_MM = 300.0

    fun loads(axles: List<Axle>, placed: List<PlacedCargo>): List<AxleLoad> {
        if (axles.size < 2) return emptyList()
        val sorted = axles.sortedBy { it.positionMm }
        val positions = DoubleArray(sorted.size) { sorted[it].positionMm.toDouble() }
        val extra = DoubleArray(sorted.size)

        val weight = placed.sumOf { it.weightKg }
        if (weight > 0.0) {
            val centre = placed.sumOf { (it.xMm + it.lengthMm / 2.0) * it.weightKg } / weight
            val split = articulationIndex(positions)
            if (split == null) {
                addRigidShares(extra, positions, 0, positions.size, centre, weight)
            } else {
                addArticulatedShares(extra, positions, split, centre, weight)
            }
        }
        return sorted.mapIndexed { i, axle -> AxleLoad(axle, axle.emptyLoadKg + extra[i]) }
    }

    private fun articulationIndex(positions: DoubleArray): Int? {
        for (i in 2 until positions.size) {
            if (positions[i] - positions[i - 1] > ARTICULATION_GAP_MM) return i
        }
        return null
    }

    private fun addRigidShares(
        extra: DoubleArray, positions: DoubleArray, from: Int, to: Int, forceX: Double, force: Double,
    ) {
        val count = to - from
        var mean = 0.0
        for (i in from until to) mean += positions[i]
        mean /= count
        var spread = 0.0
        for (i in from until to) spread += (positions[i] - mean) * (positions[i] - mean)
        for (i in from until to) {
            val moment = if (spread == 0.0) 0.0 else force * (forceX - mean) * (positions[i] - mean) / spread
            extra[i] += force / count + moment
        }
    }

    private fun addArticulatedShares(
        extra: DoubleArray, positions: DoubleArray, split: Int, centre: Double, weight: Double,
    ) {
        var tractorRear = 0.0
        for (i in 1 until split) tractorRear += positions[i]
        tractorRear /= (split - 1)
        val kingpin = tractorRear - KINGPIN_SETBACK_MM

        var trailerCentre = 0.0
        for (i in split until positions.size) trailerCentre += positions[i]
        trailerCentre /= (positions.size - split)

        if (trailerCentre <= kingpin || centre <= kingpin) {
            addRigidShares(extra, positions, 0, split, centre, weight)
            return
        }
        val trailerShare = weight * (centre - kingpin) / (trailerCentre - kingpin)
        val kingpinForce = weight - trailerShare
        for (i in split until positions.size) extra[i] += trailerShare / (positions.size - split)
        addRigidShares(extra, positions, 0, split, kingpin, kingpinForce)
    }
}
