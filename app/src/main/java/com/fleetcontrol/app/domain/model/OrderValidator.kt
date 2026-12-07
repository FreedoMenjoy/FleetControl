package com.fleetcontrol.app.domain.model

class OrderValidationException : IllegalArgumentException("Значения заказа выходят за допустимые границы")

object OrderValidator {
    fun isValid(order: SavedOrder): Boolean =
        TruckLimits.isWithin(order.truck) &&
            AxleLimits.isValid(order.truck.axles, order.truck.lengthMm, order.truck.cabinLengthMm, order.truck.cabinGapMm) &&
            order.cargo.all { PalletLimits.isValid(it) }
}
