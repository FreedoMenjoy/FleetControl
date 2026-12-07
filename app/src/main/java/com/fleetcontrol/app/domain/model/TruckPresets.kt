package com.fleetcontrol.app.domain.model

object PresetNames {
    const val GAZELLE = "Газель"
    const val TRUCK_5T = "Грузовик 5 т"
    const val SEMI = "Фура 13,6 м"
}

object TruckPresets {

    val GAZELLE = Truck(
        lengthMm = 3000, widthMm = 2000, heightMm = 2000, maxLoadKg = 1500.0,
        name = PresetNames.GAZELLE,
        cabinLengthMm = 1800, cabinGapMm = 50,
        axles = AxleLayout.build(
            listOf(
                AxleLayout.Entry(-1100, 1, 1100.0, 1600.0),
                AxleLayout.Entry(1800, 1, 900.0, 2400.0),
            ),
        ),
    )

    val TRUCK_5T = Truck(
        lengthMm = 6200, widthMm = 2450, heightMm = 2500, maxLoadKg = 5000.0,
        name = PresetNames.TRUCK_5T,
        cabinLengthMm = 2000, cabinGapMm = 50,
        axles = AxleLayout.build(
            listOf(
                AxleLayout.Entry(-1100, 1, 2600.0, 3800.0),
                AxleLayout.Entry(4300, 2, 1900.0, 6500.0),
            ),
        ),
    )

    val SEMI_TRAILER = Truck(
        lengthMm = 13600, widthMm = 2450, heightMm = 2700, maxLoadKg = 20000.0,
        name = PresetNames.SEMI,
        cabinLengthMm = 2500, cabinGapMm = 50,
        axles = AxleLayout.build(
            listOf(
                AxleLayout.Entry(-1600, 1, 4600.0, 7500.0),
                AxleLayout.Entry(1900, 2, 4700.0, 11500.0),
                AxleLayout.Entry(9650, 2, 1560.0, 8000.0),
                AxleLayout.Entry(11000, 2, 1560.0, 8000.0),
                AxleLayout.Entry(12350, 2, 1560.0, 8000.0),
            ),
        ),
    )

    val all: List<Truck> = listOf(GAZELLE, TRUCK_5T, SEMI_TRAILER)
}
