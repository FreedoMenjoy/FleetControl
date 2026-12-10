package com.fleetcontrol.app.domain.placement

import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.Pallet
import com.fleetcontrol.app.domain.model.PlacedCargo
import com.fleetcontrol.app.domain.model.PlacementMode
import com.fleetcontrol.app.domain.model.PlacementResult
import com.fleetcontrol.app.domain.model.PlacementWarning
import com.fleetcontrol.app.domain.model.Truck
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object CargoPlanner {

    private const val RANDOM_ORDERS_COMPACT = 100
    private const val RANDOM_ORDERS_AXLE = 150
    private val OFFSET_STEPS = listOf(0.0, 0.25, 0.5, 0.75, 1.0)

    fun plan(truck: Truck, cargo: List<CargoItem>, mode: PlacementMode): PlacementResult {
        val warnings = mutableSetOf<PlacementWarning>()
        val (stacks, skipped) = buildStacks(truck.heightMm, cargo)

        val useAxles = mode == PlacementMode.AXLE_SAFE && truck.hasAxleData
        if (mode == PlacementMode.AXLE_SAFE && !truck.hasAxleData) warnings += PlacementWarning.NO_AXLE_DATA

        val layout = if (useAxles) planAxleSafe(truck, stacks) else planCompact(truck, stacks)

        val notPlaced = skipped + layout.notPlaced
        if (notPlaced > 0) warnings += PlacementWarning.SOME_NOT_PLACED
        if (cargo.sumOf { it.totalWeightKg } > truck.maxLoadKg) warnings += PlacementWarning.OVER_CAPACITY

        val axleLoads = if (truck.hasAxleData) AxleCalculator.loads(truck.axles, layout.placed) else emptyList()
        if (axleLoads.any { it.isOverloaded }) warnings += PlacementWarning.AXLES_OVERLOADED

        return PlacementResult(
            mode = if (useAxles) PlacementMode.AXLE_SAFE else PlacementMode.COMPACT,
            placed = layout.placed,
            notPlacedCount = notPlaced,
            axleLoads = axleLoads,
            warnings = warnings,
        )
    }

    fun describe(truck: Truck, cargo: List<CargoItem>, placed: List<PlacedCargo>, mode: PlacementMode): PlacementResult {
        val warnings = mutableSetOf<PlacementWarning>()
        val notPlaced = (cargo.sumOf { it.quantity } - placed.size).coerceAtLeast(0)
        if (notPlaced > 0) warnings += PlacementWarning.SOME_NOT_PLACED
        if (cargo.sumOf { it.totalWeightKg } > truck.maxLoadKg) warnings += PlacementWarning.OVER_CAPACITY
        val axleLoads = if (truck.hasAxleData) AxleCalculator.loads(truck.axles, placed) else emptyList()
        if (axleLoads.any { it.isOverloaded }) warnings += PlacementWarning.AXLES_OVERLOADED
        return PlacementResult(mode, placed, notPlaced, axleLoads, warnings)
    }

    internal class Stack(first: CargoItem) {
        val units = mutableListOf(first)
        var heightMm = first.heightMm
            private set

        val bottom: CargoItem get() = units.first()
        val weightKg: Double get() = units.sumOf { it.weightKg }
        val footprintArea: Long get() = bottom.pallet.lengthMm.toLong() * bottom.pallet.widthMm
        val longSide: Int get() = max(bottom.pallet.lengthMm, bottom.pallet.widthMm)
        val shortSide: Int get() = min(bottom.pallet.lengthMm, bottom.pallet.widthMm)

        fun canAdd(p: CargoItem, maxHeightMm: Int): Boolean {
            if (!p.canSitOnTop) return false
            if (heightMm + p.heightMm > maxHeightMm) return false
            if (!fitsOn(p.pallet, units.last().pallet)) return false

            val newSize = units.size + 1
            var weightAbove = p.weightKg
            for (i in units.indices.reversed()) {
                val unit = units[i]
                val rule = unit.stacking ?: return false
                if (weightAbove > rule.maxLoadOnTopKg || newSize > rule.maxTiers) return false
                weightAbove += unit.weightKg
            }
            return true
        }

        fun add(p: CargoItem) {
            units += p
            heightMm += p.heightMm
        }
    }

    private fun fitsOn(upper: Pallet, lower: Pallet): Boolean =
        max(upper.lengthMm, upper.widthMm) <= max(lower.lengthMm, lower.widthMm) &&
                min(upper.lengthMm, upper.widthMm) <= min(lower.lengthMm, lower.widthMm)

    internal fun buildStacks(maxHeightMm: Int, cargo: List<CargoItem>): Pair<List<Stack>, Int> {
        val pallets = cargo
            .flatMap { item -> List(item.quantity) { item } }
            .sortedWith(
                compareByDescending<CargoItem> { it.pallet.areaM2 }
                    .thenByDescending { it.isStackable }
                    .thenByDescending { it.weightKg }
                    .thenBy { it.id }
            )

        val stacks = mutableListOf<Stack>()
        var skipped = 0
        for (p in pallets) {
            if (p.heightMm > maxHeightMm) {
                skipped++
                continue
            }
            val target = stacks.filter { it.canAdd(p, maxHeightMm) }.maxByOrNull { it.heightMm }
            if (target != null) target.add(p) else stacks += Stack(p)
        }
        return stacks to skipped
    }

    private class Layout(val placed: List<PlacedCargo>, val notPlaced: Int, val endX: Int) {
        fun isBetterThan(o: Layout): Boolean =
            if (notPlaced != o.notPlaced) notPlaced < o.notPlaced else endX < o.endX
    }

    private fun placeStack(stack: Stack, x: Int, y: Int, dx: Int, dy: Int, out: MutableList<PlacedCargo>) {
        var z = 0
        stack.units.forEachIndexed { tier, unit ->
            val u = unit.pallet
            val (ux, uy) =
                if (u.lengthMm <= dx && u.widthMm <= dy) u.lengthMm to u.widthMm
                else u.widthMm to u.lengthMm
            out += PlacedCargo(
                cargoId = unit.id,
                xMm = x + (dx - ux) / 2,
                yMm = y + (dy - uy) / 2,
                zMm = z,
                lengthMm = ux,
                widthMm = uy,
                heightMm = unit.heightMm,
                weightKg = unit.weightKg,
                tier = tier,
            )
            z += unit.heightMm
        }
    }

    private fun packMaxRects(truck: Truck, stacks: List<Stack>, startX: Int, heuristic: FitHeuristic): Layout {
        val placed = mutableListOf<PlacedCargo>()
        var notPlaced = 0
        var endX = startX
        val binLength = truck.lengthMm - startX
        val packer = if (binLength > 0) MaxRectsPacker(binLength, truck.widthMm) else null

        for (stack in stacks) {
            val p = stack.bottom.pallet
            val r = packer?.insert(p.lengthMm, p.widthMm, heuristic)
            if (r == null) {
                notPlaced += stack.units.size
            } else {
                placeStack(stack, startX + r.x, r.y, r.dx, r.dy, placed)
                endX = max(endX, startX + r.x + r.dx)
            }
        }
        return Layout(placed, notPlaced, endX)
    }

    private fun packRows(truck: Truck, stacks: List<Stack>, startX: Int): Layout {
        val placed = mutableListOf<PlacedCargo>()
        var notPlaced = 0
        var rowX = startX
        var rowDepth = 0
        var cursorY = 0
        var rowOpen = false

        for (stack in stacks) {
            val p = stack.bottom.pallet
            val orientations = listOf(p.lengthMm to p.widthMm, p.widthMm to p.lengthMm)
                .distinct()
                .filter { (dx, dy) -> dx <= truck.lengthMm && dy <= truck.widthMm }
            if (orientations.isEmpty()) {
                notPlaced += stack.units.size
                continue
            }

            var chosen: Pair<Int, Int>? = null
            if (rowOpen) {
                chosen = orientations
                    .filter { (dx, dy) -> cursorY + dy <= truck.widthMm && rowX + max(rowDepth, dx) <= truck.lengthMm }
                    .minByOrNull { (dx, _) -> max(rowDepth, dx) - rowDepth }
            }
            if (chosen == null) {
                if (rowOpen) rowX += rowDepth
                rowDepth = 0
                cursorY = 0
                rowOpen = true
                chosen = orientations
                    .filter { (dx, _) -> rowX + dx <= truck.lengthMm }
                    .maxWithOrNull(
                        compareBy<Pair<Int, Int>>({ truck.widthMm / it.second * it.second }, { -it.first })
                    )
                if (chosen == null) {
                    notPlaced += stack.units.size
                    continue
                }
            }
            val (dx, dy) = chosen
            placeStack(stack, rowX, cursorY, dx, dy, placed)
            cursorY += dy
            rowDepth = max(rowDepth, dx)
        }
        return Layout(placed, notPlaced, rowX + rowDepth)
    }

    internal val compactOrder: Comparator<Stack> =
        compareByDescending<Stack> { it.footprintArea }
            .thenByDescending { it.heightMm }
            .thenBy { it.bottom.id }

    internal fun orderVariants(stacks: List<Stack>): List<List<Stack>> {
        val variants = mutableListOf(
            stacks.sortedWith(compactOrder),
            stacks.sortedWith(compareByDescending<Stack> { it.longSide }.thenByDescending { it.shortSide }),
            stacks.sortedWith(compareByDescending<Stack> { it.shortSide }.thenByDescending { it.longSide }),
            stacks.sortedByDescending { it.weightKg },
            stacks.sortedBy { it.weightKg },
        )
        // Different item orders can produce very different MaxRects layouts.
        // Keep the seed fixed so the suggested truck is reproducible.
        val random = Random(19)
        repeat(40) { variants += stacks.shuffled(random) }
        return variants.distinctBy { order -> order.joinToString("|") { it.bottom.id } }
    }

    internal fun fitsFloor(stacks: List<Stack>, lengthMm: Int, widthMm: Int, heuristic: FitHeuristic): Boolean {
        val packer = MaxRectsPacker(lengthMm, widthMm)
        for (stack in stacks) {
            val p = stack.bottom.pallet
            if (packer.insert(p.lengthMm, p.widthMm, heuristic) == null) return false
        }
        return true
    }

    private fun planCompact(truck: Truck, stacks: List<Stack>): Layout {
        val orders = mutableListOf(
            stacks.sortedWith(compactOrder),
            stacks.sortedWith(compareByDescending<Stack> { it.longSide }.thenByDescending { it.shortSide }),
            stacks.sortedWith(compareByDescending<Stack> { it.shortSide }.thenByDescending { it.longSide }),
            stacks.sortedByDescending { it.weightKg },
        )
        var best = packRows(truck, orders[0], 0)
        for (order in orders) {
            for (h in FitHeuristic.entries) {
                val layout = packMaxRects(truck, order, 0, h)
                if (layout.isBetterThan(best)) best = layout
            }
        }
        val random = Random(7)
        repeat(RANDOM_ORDERS_COMPACT) {
            val order = stacks.shuffled(random)
            for (h in FitHeuristic.entries) {
                val layout = packMaxRects(truck, order, 0, h)
                if (layout.isBetterThan(best)) best = layout
            }
        }
        return best
    }

    private class Candidate(val layout: Layout, val overloadKg: Double, val maxRatio: Double) {
        fun isBetterThan(other: Candidate): Boolean {
            if (layout.notPlaced != other.layout.notPlaced) return layout.notPlaced < other.layout.notPlaced
            if (abs(overloadKg - other.overloadKg) > 1e-6) return overloadKg < other.overloadKg
            return maxRatio < other.maxRatio - 1e-9
        }
    }

    private fun evaluate(truck: Truck, layout: Layout): Candidate {
        val loads = AxleCalculator.loads(truck.axles, layout.placed)
        return Candidate(
            layout = layout,
            overloadKg = loads.sumOf { it.overloadKg },
            maxRatio = loads.maxOfOrNull { it.ratio } ?: 0.0,
        )
    }

    private fun planAxleSafe(truck: Truck, stacks: List<Stack>): Layout {
        val orders = buildList {
            add(stacks.sortedWith(compactOrder))
            add(stacks.sortedByDescending { it.weightKg })
            add(stacks.sortedBy { it.weightKg })
            val random = Random(42)
            repeat(RANDOM_ORDERS_AXLE) { add(stacks.shuffled(random)) }
        }

        var best: Candidate? = null
        for (order in orders) {
            for (h in listOf(FitHeuristic.SHORT_SIDE, FitHeuristic.FRONT)) {
                val base = packMaxRects(truck, order, 0, h)
                val free = (truck.lengthMm - base.endX).coerceAtLeast(0)
                for (step in OFFSET_STEPS) {
                    val start = (free * step).toInt()
                    val layout = if (start == 0) base else packMaxRects(truck, order, start, h)
                    val candidate = evaluate(truck, layout)
                    val currentBest = best
                    if (currentBest == null || candidate.isBetterThan(currentBest)) best = candidate
                }
            }
        }
        return best!!.layout
    }
}
