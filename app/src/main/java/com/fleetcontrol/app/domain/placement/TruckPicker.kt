package com.fleetcontrol.app.domain.placement

import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.PlacementMode
import com.fleetcontrol.app.domain.model.PlacementWarning
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckLimits
import com.fleetcontrol.app.domain.model.TruckPresets
import kotlin.math.ceil
import kotlin.math.max

data class TruckSize(
    val lengthMm: Int,
    val widthMm: Int,
    val heightMm: Int,
    val maxLoadKg: Double,
) {
    fun toTruck(): Truck = Truck(lengthMm, widthMm, heightMm, maxLoadKg)
}

data class AssignedItem(val item: CargoItem, val quantity: Int)

data class TruckAssignment(val size: TruckSize, val items: List<AssignedItem>, val truck: Truck? = null)

sealed interface TruckSuggestion {
    data class Single(val size: TruckSize) : TruckSuggestion
    data class Multiple(val trucks: List<TruckAssignment>) : TruckSuggestion
    data class Impossible(val items: List<CargoItem>) : TruckSuggestion
    data class AxleAlternatives(val trucks: List<Truck>, val hasTwoSafeOptions: Boolean) : TruckSuggestion
}

object TruckPicker {
    private const val MIN_LENGTH_MM = TruckLimits.MIN_LENGTH_MM
    private const val MIN_WIDTH_MM = TruckLimits.MIN_WIDTH_MM
    private const val MIN_HEIGHT_MM = TruckLimits.MIN_HEIGHT_MM
    private const val MIN_LOAD_KG = TruckLimits.MIN_LOAD_KG

    private const val LENGTH_STEP_MM = 100
    private const val WIDTH_STEP_MM = 50
    private const val HEIGHT_STEP_MM = 100
    private const val LOAD_STEP_KG = 500.0

    private const val AREA_TOLERANCE = 0.02
    private const val MAX_TRUCKS = 500

    private val QUICK_HEURISTICS = listOf(FitHeuristic.SHORT_SIDE, FitHeuristic.AREA, FitHeuristic.FRONT)

    fun suggest(cargo: List<CargoItem>): TruckSuggestion {
        if (cargo.isEmpty()) {
            return TruckSuggestion.Single(TruckSize(MIN_LENGTH_MM, MIN_WIDTH_MM, MIN_HEIGHT_MM, MIN_LOAD_KG))
        }
        val impossible = cargo.filter { !canTravelAlone(it) }
        if (impossible.isNotEmpty()) return TruckSuggestion.Impossible(impossible)
        pickSingle(cargo)?.let { return TruckSuggestion.Single(it) }
        return TruckSuggestion.Multiple(split(cargo))
    }

    fun suggestAxleAlternatives(
        cargo: List<CargoItem>,
        currentTruck: Truck? = null,
    ): TruckSuggestion.AxleAlternatives {
        val candidateTrucks = TruckPresets.all.filterNot { candidate ->
            currentTruck != null && (
                candidate.name == currentTruck.name ||
                    (candidate.lengthMm == currentTruck.lengthMm &&
                        candidate.widthMm == currentTruck.widthMm &&
                        candidate.heightMm == currentTruck.heightMm &&
                        candidate.maxLoadKg == currentTruck.maxLoadKg &&
                        candidate.axles == currentTruck.axles)
                )
        }
        val candidates = candidateTrucks.map { truck ->
            val result = CargoPlanner.plan(truck, cargo, PlacementMode.AXLE_SAFE)
            val overload = result.axleLoads.sumOf { it.overloadKg }
            val maxRatio = result.axleLoads.maxOfOrNull { it.ratio } ?: Double.MAX_VALUE
            Triple(truck, result, overload + maxRatio * 0.001)
        }.sortedWith(
            compareBy<Triple<Truck, com.fleetcontrol.app.domain.model.PlacementResult, Double>> { it.second.notPlacedCount }
                .thenBy { it.second.warnings.contains(PlacementWarning.OVER_CAPACITY) }
                .thenBy { it.third },
        )
        val safe = candidates.filter { (_, result, _) ->
            result.notPlacedCount == 0 &&
                PlacementWarning.OVER_CAPACITY !in result.warnings &&
                !result.hasOverload
        }
        val selected = if (safe.size >= 2) safe.take(2) else candidates.take(2)
        return TruckSuggestion.AxleAlternatives(
            trucks = selected.map { it.first },
            hasTwoSafeOptions = safe.size >= 2,
        )
    }

    private fun canTravelAlone(item: CargoItem): Boolean {
        val p = item.pallet
        return item.weightKg <= TruckLimits.MAX_LOAD_KG &&
            item.heightMm <= TruckLimits.MAX_HEIGHT_MM &&
            minOf(p.lengthMm, p.widthMm) <= TruckLimits.MAX_WIDTH_MM &&
            max(p.lengthMm, p.widthMm) <= TruckLimits.MAX_LENGTH_MM
    }

    private fun roundUp(value: Int, step: Int): Int = (value + step - 1) / step * step

    private fun roundUp(value: Double, step: Double): Double = ceil(value / step) * step

    private fun floorFits(stacks: List<CargoPlanner.Stack>, length: Int, width: Int): Boolean {
        for (order in CargoPlanner.orderVariants(stacks)) {
            for (h in QUICK_HEURISTICS) {
                if (CargoPlanner.fitsFloor(order, length, width, h)) return true
            }
        }
        return false
    }

    private fun minLength(stacks: List<CargoPlanner.Stack>, width: Int): Int? {
        if (!floorFits(stacks, TruckLimits.MAX_LENGTH_MM, width)) return null
        val totalArea = stacks.sumOf { it.footprintArea }
        val areaBound = ceil(totalArea.toDouble() / width).toInt()
        val sideBound = stacks.maxOf { it.longSide }.coerceAtMost(TruckLimits.MAX_LENGTH_MM)
        var lo = roundUp(max(MIN_LENGTH_MM, max(areaBound, sideBound)), LENGTH_STEP_MM) / LENGTH_STEP_MM
        var hi = TruckLimits.MAX_LENGTH_MM / LENGTH_STEP_MM
        if (lo > hi) return null
        while (lo < hi) {
            val mid = (lo + hi) / 2
            if (floorFits(stacks, mid * LENGTH_STEP_MM, width)) hi = mid else lo = mid + 1
        }
        return lo * LENGTH_STEP_MM
    }

    private fun verify(size: TruckSize, cargo: List<CargoItem>): Boolean {
        val result = CargoPlanner.plan(size.toTruck(), cargo, PlacementMode.COMPACT)
        return result.notPlacedCount == 0 && PlacementWarning.OVER_CAPACITY !in result.warnings
    }

    private fun pickSingle(cargo: List<CargoItem>): TruckSize? {
        val totalWeight = cargo.sumOf { it.totalWeightKg }
        if (totalWeight > TruckLimits.MAX_LOAD_KG) return null
        val (stacks, skipped) = CargoPlanner.buildStacks(TruckLimits.MAX_HEIGHT_MM, cargo)
        if (skipped > 0 || stacks.isEmpty()) return null

        val height = roundUp(max(stacks.maxOf { it.heightMm }, MIN_HEIGHT_MM), HEIGHT_STEP_MM)
        if (height > TruckLimits.MAX_HEIGHT_MM) return null
        val load = roundUp(max(totalWeight, MIN_LOAD_KG), LOAD_STEP_KG).coerceAtMost(TruckLimits.MAX_LOAD_KG)
        val minWidth = max(MIN_WIDTH_MM, roundUp(stacks.maxOf { it.shortSide }, WIDTH_STEP_MM))

        var bestLength = -1
        var bestWidth = -1
        var width = minWidth
        while (width <= TruckLimits.MAX_WIDTH_MM) {
            val length = minLength(stacks, width)
            if (length != null) {
                val area = length.toLong() * width
                val bestArea = if (bestLength < 0) Long.MAX_VALUE else bestLength.toLong() * bestWidth
                val clearlyBetter = area < bestArea * (1 - AREA_TOLERANCE)
                val similarButShorter = area <= bestArea * (1 + AREA_TOLERANCE) && length < bestLength
                if (bestLength < 0 || clearlyBetter || similarButShorter) {
                    bestLength = length
                    bestWidth = width
                }
            }
            width += WIDTH_STEP_MM
        }
        if (bestLength < 0) return null

        var length = bestLength
        while (length <= TruckLimits.MAX_LENGTH_MM) {
            val size = TruckSize(length, bestWidth, height, load)
            if (verify(size, cargo)) return size
            length += LENGTH_STEP_MM
        }
        return null
    }

    private fun fitsMaxTruck(cargo: List<CargoItem>): Boolean {
        if (cargo.sumOf { it.totalWeightKg } > TruckLimits.MAX_LOAD_KG) return false
        val (stacks, skipped) = CargoPlanner.buildStacks(TruckLimits.MAX_HEIGHT_MM, cargo)
        if (skipped > 0) return false
        return floorFits(stacks, TruckLimits.MAX_LENGTH_MM, TruckLimits.MAX_WIDTH_MM)
    }

    private fun prefix(sorted: List<Pair<CargoItem, Int>>, count: Int): List<AssignedItem> {
        var left = count
        val result = mutableListOf<AssignedItem>()
        for ((item, qty) in sorted) {
            if (left <= 0) break
            val take = minOf(qty, left)
            if (take > 0) result += AssignedItem(item, take)
            left -= take
        }
        return result
    }

    private fun asCargo(items: List<AssignedItem>): List<CargoItem> = items.map { it.item.copy(quantity = it.quantity) }

    private fun largestFullGroup(sorted: List<Pair<CargoItem, Int>>): List<AssignedItem> {
        val total = sorted.sumOf { it.second }
        var good = 1
        var bad = -1
        var probe = 2
        while (probe <= total) {
            if (fitsMaxTruck(asCargo(prefix(sorted, probe)))) {
                good = probe
                probe *= 2
            } else {
                bad = probe
                break
            }
        }
        if (bad == -1) {
            if (good >= total || fitsMaxTruck(asCargo(prefix(sorted, total)))) return prefix(sorted, total)
            bad = total
        }
        var lo = good
        var hi = bad
        while (hi - lo > 1) {
            val mid = (lo + hi) / 2
            if (fitsMaxTruck(asCargo(prefix(sorted, mid)))) lo = mid else hi = mid
        }
        return prefix(sorted, lo)
    }

    private fun split(cargo: List<CargoItem>): List<TruckAssignment> {
        var remaining = cargo
            .sortedWith(
                compareByDescending<CargoItem> { it.pallet.areaM2 }
                    .thenByDescending { it.weightKg }
                    .thenBy { it.id }
            )
            .map { it to it.quantity }
        val maxSize = TruckSize(
            TruckLimits.MAX_LENGTH_MM, TruckLimits.MAX_WIDTH_MM, TruckLimits.MAX_HEIGHT_MM, TruckLimits.MAX_LOAD_KG,
        )
        val trucks = mutableListOf<TruckAssignment>()
        while (remaining.any { it.second > 0 } && trucks.size < MAX_TRUCKS) {
            val group = largestFullGroup(remaining.filter { it.second > 0 })
            val taken = group.associate { it.item.id to it.quantity }
            remaining = remaining.map { (item, qty) -> item to qty - (taken[item.id] ?: 0) }
            val size = pickSingle(asCargo(group)) ?: maxSize
            trucks += TruckAssignment(size, group)
        }
        return trucks
    }
}
