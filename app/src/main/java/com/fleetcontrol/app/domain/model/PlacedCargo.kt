package com.fleetcontrol.app.domain.model

data class PlacedCargo(
    val cargoId: String,
    val xMm: Int,
    val yMm: Int,
    val zMm: Int,
    val lengthMm: Int,
    val widthMm: Int,
    val heightMm: Int,
    val weightKg: Double,
    val tier: Int,
)
