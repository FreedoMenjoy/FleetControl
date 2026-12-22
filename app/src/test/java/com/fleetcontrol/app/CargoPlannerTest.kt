package com.fleetcontrol.app.domain.placement

import com.fleetcontrol.app.domain.model.Axle
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.Pallet
import com.fleetcontrol.app.domain.model.PalletType
import com.fleetcontrol.app.domain.model.PlacementMode
import com.fleetcontrol.app.domain.model.PlacementWarning
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.domain.model.Truck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CargoPlannerTest {

    private fun truck(
        lengthMm: Int = 6_000,
        widthMm: Int = 2_400,
        heightMm: Int = 2_500,
        maxLoadKg: Double = 10_000.0,
        axles: List<Axle> = emptyList(),
    ) = Truck(
        lengthMm = lengthMm,
        widthMm = widthMm,
        heightMm = heightMm,
        maxLoadKg = maxLoadKg,
        axles = axles,
    )

    private fun cargo(
        id: String = "cargo-1",
        quantity: Int = 1,
        lengthMm: Int = 1_200,
        widthMm: Int = 800,
        heightMm: Int = 1_000,
        weightKg: Double = 500.0,
        stacking: StackingRule? = null,
        canBePlacedOnTop: Boolean = false,
    ) = CargoItem(
        id = id,
        pallet = Pallet(PalletType.CUSTOM, lengthMm, widthMm),
        quantity = quantity,
        heightMm = heightMm,
        weightKg = weightKg,
        stacking = stacking,
        canBePlacedOnTop = canBePlacedOnTop,
    )

    @Test
    fun plan_compact_placesCargoThatFitsInsideTruck() {
        val result = CargoPlanner.plan(
            truck = truck(),
            cargo = listOf(cargo(quantity = 2)),
            mode = PlacementMode.COMPACT,
        )

        assertEquals(2, result.placedCount)
        assertEquals(0, result.notPlacedCount)
        assertEquals(PlacementMode.COMPACT, result.mode)
        assertFalse(result.warnings.contains(PlacementWarning.SOME_NOT_PLACED))
        result.placed.forEach {
            assertTrue(it.xMm >= 0)
            assertTrue(it.yMm >= 0)
            assertTrue(it.xMm + it.lengthMm <= 6_000)
            assertTrue(it.yMm + it.widthMm <= 2_400)
        }
    }

    @Test
    fun plan_skipsCargoThatIsTallerThanTruck() {
        val result = CargoPlanner.plan(
            truck = truck(heightMm = 1_000),
            cargo = listOf(cargo(heightMm = 1_001)),
            mode = PlacementMode.COMPACT,
        )

        assertEquals(0, result.placedCount)
        assertEquals(1, result.notPlacedCount)
        assertTrue(result.warnings.contains(PlacementWarning.SOME_NOT_PLACED))
    }

    @Test
    fun plan_reportsOverCapacity() {
        val result = CargoPlanner.plan(
            truck = truck(maxLoadKg = 500.0),
            cargo = listOf(cargo(quantity = 2, weightKg = 400.0)),
            mode = PlacementMode.COMPACT,
        )

        assertTrue(result.warnings.contains(PlacementWarning.OVER_CAPACITY))
    }

    @Test
    fun plan_axleSafeWithoutAxleDataFallsBackToCompact() {
        val result = CargoPlanner.plan(
            truck = truck(),
            cargo = listOf(cargo()),
            mode = PlacementMode.AXLE_SAFE,
        )

        assertEquals(PlacementMode.COMPACT, result.mode)
        assertTrue(result.warnings.contains(PlacementWarning.NO_AXLE_DATA))
    }

    @Test
    fun plan_axleSafeWithAxleDataKeepsRequestedModeAndCalculatesLoads() {
        val axles = listOf(
            Axle(positionMm = 1_000, emptyLoadKg = 1_000.0, maxLoadKg = 8_000.0),
            Axle(positionMm = 5_000, emptyLoadKg = 1_000.0, maxLoadKg = 8_000.0),
        )

        val result = CargoPlanner.plan(
            truck = truck(axles = axles),
            cargo = listOf(cargo(weightKg = 600.0)),
            mode = PlacementMode.AXLE_SAFE,
        )

        assertEquals(PlacementMode.AXLE_SAFE, result.mode)
        assertEquals(1, result.placedCount)
        assertEquals(2, result.axleLoads.size)
        assertFalse(result.warnings.contains(PlacementWarning.NO_AXLE_DATA))
    }

    @Test
    fun describe_calculatesNotPlacedCountAndOverCapacityWarning() {
        val result = CargoPlanner.describe(
            truck = truck(maxLoadKg = 500.0),
            cargo = listOf(cargo(quantity = 3, weightKg = 200.0)),
            placed = emptyList(),
            mode = PlacementMode.COMPACT,
        )

        assertEquals(3, result.notPlacedCount)
        assertEquals(0, result.placedCount)
        assertTrue(result.warnings.contains(PlacementWarning.SOME_NOT_PLACED))
        assertTrue(result.warnings.contains(PlacementWarning.OVER_CAPACITY))
    }

    @Test
    fun describe_doesNotMakeNotPlacedCountNegative() {
        val item = cargo()
        val placed = CargoPlanner.plan(
            truck = truck(),
            cargo = listOf(item),
            mode = PlacementMode.COMPACT,
        ).placed

        val result = CargoPlanner.describe(
            truck = truck(),
            cargo = listOf(item),
            placed = placed + placed,
            mode = PlacementMode.COMPACT,
        )

        assertEquals(0, result.notPlacedCount)
    }

    @Test
    fun buildStacks_skipsItemsAboveMaximumHeight() {
        val (stacks, skipped) = CargoPlanner.buildStacks(
            maxHeightMm = 900,
            cargo = listOf(cargo(heightMm = 1_000)),
        )

        assertTrue(stacks.isEmpty())
        assertEquals(1, skipped)
    }

    @Test
    fun buildStacks_stacksCompatibleCargoWhenRulesAllowIt() {
        val bottom = cargo(
            id = "bottom",
            heightMm = 800,
            weightKg = 300.0,
            stacking = StackingRule(maxLoadOnTopKg = 500.0, maxTiers = 2),
        )
        val top = cargo(
            id = "top",
            heightMm = 700,
            weightKg = 200.0,
            canBePlacedOnTop = true,
        )

        val (stacks, skipped) = CargoPlanner.buildStacks(
            maxHeightMm = 2_000,
            cargo = listOf(bottom, top),
        )

        assertEquals(0, skipped)
        assertEquals(1, stacks.size)
        assertEquals(2, stacks.single().units.size)
        assertEquals(1_500, stacks.single().heightMm)
    }

    @Test
    fun buildStacks_doesNotStackWhenBottomHasInsufficientTopLoadLimit() {
        val bottom = cargo(
            id = "bottom",
            stacking = StackingRule(maxLoadOnTopKg = 100.0, maxTiers = 2),
        )
        val top = cargo(id = "top", weightKg = 200.0, canBePlacedOnTop = true)

        val (stacks, _) = CargoPlanner.buildStacks(
            maxHeightMm = 2_500,
            cargo = listOf(bottom, top),
        )

        assertEquals(2, stacks.size)
        assertTrue(stacks.all { it.units.size == 1 })
    }
}
