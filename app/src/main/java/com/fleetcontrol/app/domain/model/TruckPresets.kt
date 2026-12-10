package com.fleetcontrol.app.domain.model

object TruckPresets {

    private data class Preset(
        val name: String,
        val lengthMm: Int,
        val widthMm: Int,
        val heightMm: Int,
        val maxLoadKg: Double,
        val cabinLengthMm: Int,
        val axles: List<AxleLayout.Entry>,
        val cabinGapMm: Int = DEFAULT_CABIN_GAP_MM,
    )

    private const val DEFAULT_CABIN_GAP_MM = 50

    private val catalog = listOf(
        Preset(
            name = "Газель",
            lengthMm = 3_000,
            widthMm = 2_000,
            heightMm = 2_000,
            maxLoadKg = 1_500.0,
            cabinLengthMm = 1_800,
            axles = listOf(
                AxleLayout.Entry(-1_100, 1, 1_100.0, 2_400.0),
                AxleLayout.Entry(2_300, 1, 900.0, 2_400.0),
            ),
        ),
        Preset(
            name = "Грузовик 5 т",
            lengthMm = 6_200,
            widthMm = 2_450,
            heightMm = 2_500,
            maxLoadKg = 5_000.0,
            cabinLengthMm = 2_000,
            axles = listOf(
                AxleLayout.Entry(-1_100, 1, 1_800.0, 3_800.0),
                AxleLayout.Entry(5_500, 2, 2_200.0, 6_500.0),
            ),
        ),
        Preset(
            name = "Фура 13,6 м",
            lengthMm = 13_600,
            widthMm = 2_450,
            heightMm = 2_700,
            maxLoadKg = 20_000.0,
            cabinLengthMm = 2_500,
            axles = listOf(
                AxleLayout.Entry(-1_600, 1, 4_600.0, 7_500.0),
                AxleLayout.Entry(1_900, 2, 4_700.0, 11_500.0),
                AxleLayout.Entry(9_650, 2, 1_560.0, 8_000.0),
                AxleLayout.Entry(11_000, 2, 1_560.0, 8_000.0),
                AxleLayout.Entry(12_350, 2, 1_560.0, 8_000.0),
            ),
        ),
        Preset(
            name = "Грузовик 3,5 т",
            lengthMm = 4_200,
            widthMm = 2_400,
            heightMm = 2_400,
            maxLoadKg = 3_500.0,
            cabinLengthMm = 1_900,
            axles = listOf(
                AxleLayout.Entry(-1_100, 1, 1_500.0, 3_000.0),
                AxleLayout.Entry(3_500, 2, 1_800.0, 5_500.0),
            ),
        ),
        Preset(
            name = "Грузовик 7,5 т",
            lengthMm = 5_600,
            widthMm = 2_450,
            heightMm = 2_500,
            maxLoadKg = 7_500.0,
            cabinLengthMm = 2_000,
            axles = listOf(
                AxleLayout.Entry(-1_100, 1, 2_000.0, 4_000.0),
                AxleLayout.Entry(4_900, 2, 2_500.0, 8_000.0),
            ),
        ),
        Preset(
            name = "Грузовик 10 т",
            lengthMm = 7_000,
            widthMm = 2_450,
            heightMm = 2_600,
            maxLoadKg = 10_000.0,
            cabinLengthMm = 2_000,
            axles = listOf(
                AxleLayout.Entry(-1_100, 1, 2_200.0, 7_500.0),
                AxleLayout.Entry(4_900, 2, 1_800.0, 11_500.0),
                AxleLayout.Entry(6_300, 2, 1_800.0, 11_500.0),
            ),
        ),
        Preset(
            name = "Грузовик 12 т",
            lengthMm = 7_600,
            widthMm = 2_450,
            heightMm = 2_600,
            maxLoadKg = 12_000.0,
            cabinLengthMm = 2_000,
            axles = listOf(
                AxleLayout.Entry(-1_100, 1, 2_300.0, 7_500.0),
                AxleLayout.Entry(5_500, 2, 1_900.0, 11_500.0),
                AxleLayout.Entry(6_900, 2, 1_900.0, 11_500.0),
            ),
        ),
        Preset(
            name = "Грузовик 15 т",
            lengthMm = 8_200,
            widthMm = 2_450,
            heightMm = 2_600,
            maxLoadKg = 15_000.0,
            cabinLengthMm = 2_100,
            axles = listOf(
                AxleLayout.Entry(-1_200, 1, 2_500.0, 7_500.0),
                AxleLayout.Entry(5_800, 2, 2_000.0, 11_500.0),
                AxleLayout.Entry(7_500, 2, 2_000.0, 11_500.0),
            ),
        ),
        Preset(
            name = "Грузовик 18 т",
            lengthMm = 9_000,
            widthMm = 2_450,
            heightMm = 2_600,
            maxLoadKg = 18_000.0,
            cabinLengthMm = 2_100,
            axles = listOf(
                AxleLayout.Entry(-1_200, 1, 2_700.0, 7_500.0),
                AxleLayout.Entry(6_200, 2, 2_200.0, 11_500.0),
                AxleLayout.Entry(8_200, 2, 2_200.0, 11_500.0),
            ),
        ),
        Preset(
            name = "Грузовик 20 т",
            lengthMm = 9_600,
            widthMm = 2_450,
            heightMm = 2_600,
            maxLoadKg = 20_000.0,
            cabinLengthMm = 2_100,
            axles = listOf(
                AxleLayout.Entry(-1_200, 1, 2_800.0, 7_500.0),
                AxleLayout.Entry(6_500, 2, 2_300.0, 11_500.0),
                AxleLayout.Entry(8_800, 2, 2_300.0, 11_500.0),
            ),
        ),
        Preset(
            name = "Грузовик 26 т",
            lengthMm = 10_200,
            widthMm = 2_450,
            heightMm = 2_700,
            maxLoadKg = 26_000.0,
            cabinLengthMm = 2_200,
            axles = listOf(
                AxleLayout.Entry(-1_300, 1, 3_000.0, 7_500.0),
                AxleLayout.Entry(7_000, 2, 2_400.0, 11_500.0),
                AxleLayout.Entry(8_400, 2, 2_400.0, 11_500.0),
                AxleLayout.Entry(9_700, 2, 2_400.0, 11_500.0),
            ),
        ),
        Preset(
            name = "Грузовик 32 т",
            lengthMm = 11_200,
            widthMm = 2_450,
            heightMm = 2_700,
            maxLoadKg = 32_000.0,
            cabinLengthMm = 2_200,
            axles = listOf(
                AxleLayout.Entry(-1_300, 1, 3_200.0, 7_500.0),
                AxleLayout.Entry(7_600, 2, 2_600.0, 11_500.0),
                AxleLayout.Entry(9_000, 2, 2_600.0, 11_500.0),
                AxleLayout.Entry(10_700, 2, 2_600.0, 11_500.0),
            ),
        ),
        Preset(
            name = "Полуприцеп 12 м",
            lengthMm = 12_000,
            widthMm = 2_450,
            heightMm = 2_700,
            maxLoadKg = 18_000.0,
            cabinLengthMm = 2_500,
            axles = listOf(
                AxleLayout.Entry(-1_600, 1, 4_500.0, 7_500.0),
                AxleLayout.Entry(1_800, 2, 4_500.0, 11_500.0),
                AxleLayout.Entry(8_500, 2, 1_600.0, 8_000.0),
                AxleLayout.Entry(9_900, 2, 1_600.0, 8_000.0),
                AxleLayout.Entry(11_300, 2, 1_600.0, 8_000.0),
            ),
        ),
        Preset(
            name = "Полуприцеп 13,6 м (рефрижератор)",
            lengthMm = 13_600,
            widthMm = TruckLimits.REFRIGERATED_WIDTH_MM,
            heightMm = 2_700,
            maxLoadKg = 19_000.0,
            cabinLengthMm = 2_500,
            axles = listOf(
                AxleLayout.Entry(-1_600, 1, 4_800.0, 7_500.0),
                AxleLayout.Entry(1_900, 2, 4_800.0, 11_500.0),
                AxleLayout.Entry(9_650, 2, 1_700.0, 8_000.0),
                AxleLayout.Entry(11_000, 2, 1_700.0, 8_000.0),
                AxleLayout.Entry(12_350, 2, 1_700.0, 8_000.0),
            ),
        ),
        Preset(
            name = "Автопоезд 16,5 м",
            lengthMm = 16_500,
            widthMm = 2_450,
            heightMm = 2_700,
            maxLoadKg = 24_000.0,
            cabinLengthMm = 2_500,
            axles = listOf(
                AxleLayout.Entry(-1_600, 1, 4_800.0, 7_500.0),
                AxleLayout.Entry(1_900, 2, 4_800.0, 11_500.0),
                AxleLayout.Entry(11_800, 2, 1_700.0, 8_000.0),
                AxleLayout.Entry(13_200, 2, 1_700.0, 8_000.0),
                AxleLayout.Entry(14_600, 2, 1_700.0, 8_000.0),
            ),
        ),
    )

    val all: List<Truck> = catalog.map { preset ->
        Truck(
            lengthMm = preset.lengthMm,
            widthMm = preset.widthMm,
            heightMm = preset.heightMm,
            maxLoadKg = preset.maxLoadKg,
            name = preset.name,
            axles = AxleLayout.build(preset.axles),
            cabinLengthMm = preset.cabinLengthMm,
            cabinGapMm = preset.cabinGapMm,
        )
    }

    init {
        require(all.size == 15) { "В каталоге должно быть 15 готовых машин" }
        require(all.all(TruckLimits::isWithin)) {
            "Один или несколько шаблонов выходят за допустимые габариты или грузоподъёмность"
        }
        require(all.all { truck ->
            AxleLimits.isValid(
                axles = truck.axles,
                bodyLengthMm = truck.lengthMm,
                cabinLengthMm = truck.cabinLengthMm,
                cabinGapMm = truck.cabinGapMm,
            )
        }) {
            "В одном или нескольких шаблонах некорректно расположены оси"
        }
    }
}
