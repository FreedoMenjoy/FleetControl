package com.fleetcontrol.app

import com.fleetcontrol.app.domain.model.Axle
import com.fleetcontrol.app.domain.model.AxleLimits
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.util.TemplateNaming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FleetControlRegressionTest {
    @Test
    fun firstAxleRangeUsesCabLengthMinusSevenHundredAndGapPlusFiveHundred() {
        val truck = Truck(
            lengthMm = 6000,
            widthMm = 2400,
            heightMm = 2400,
            maxLoadKg = 5000.0,
            cabinLengthMm = 4000,
            cabinGapMm = 20,
        )

        assertEquals(-3300, AxleLimits.firstAxleMinMm(truck))
        assertEquals(-520, AxleLimits.firstAxleMaxMm(truck))
    }

    @Test
    fun rearAxleCanBePlacedHalfAMeterFromEndOfBody() {
        val axles = listOf(
            Axle(positionMm = -3300, emptyLoadKg = 0.0, maxLoadKg = 10000.0),
            Axle(positionMm = 5500, emptyLoadKg = 0.0, maxLoadKg = 10000.0),
        )

        assertTrue(
            AxleLimits.isValid(
                axles = axles,
                bodyLengthMm = 6000,
                cabinLengthMm = 4000,
                cabinGapMm = 20,
            ),
        )
    }

    @Test
    fun templateNamesKeepCyrillicCharacters() {
        assertEquals(
            "Моя машина №1",
            TemplateNaming.resolve("Моя машина №1", "Шаблон", emptyList()),
        )
    }
}
