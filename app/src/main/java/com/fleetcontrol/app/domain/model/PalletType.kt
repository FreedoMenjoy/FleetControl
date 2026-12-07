package com.fleetcontrol.app.domain.model

enum class PalletType(
    val standardLengthMm: Int?,
    val standardWidthMm: Int?,
) {
    EURO(1200, 800),
    FINNISH(1200, 1000),
    AMERICAN(1200, 1200),
    CUSTOM(null, null);

    val isStandard: Boolean get() = this != CUSTOM
}
