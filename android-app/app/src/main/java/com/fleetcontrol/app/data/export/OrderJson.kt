package com.fleetcontrol.app.data.export

import com.fleetcontrol.app.data.mapper.toJson
import com.fleetcontrol.app.data.mapper.toSavedOrder
import com.fleetcontrol.app.domain.model.OrderValidationException
import com.fleetcontrol.app.domain.model.OrderValidator
import com.fleetcontrol.app.domain.model.SavedOrder
import org.json.JSONObject
import java.util.UUID

object OrderJson {
    private const val FORMAT = "fleetcontrol-order"
    private const val VERSION = 1

    fun encode(order: SavedOrder): String =
        JSONObject()
            .put("format", FORMAT)
            .put("version", VERSION)
            .put("order", order.toJson())
            .toString(2)

    fun decode(text: String): Result<SavedOrder> = runCatching {
        val root = JSONObject(text)
        require(root.optString("format") == FORMAT) { "Not a FleetControl order file" }
        require(root.optInt("version", 0) <= VERSION) { "Unsupported file version" }
        val order = root.getJSONObject("order").toSavedOrder()
        if (!OrderValidator.isValid(order)) throw OrderValidationException()
        val newIds = order.cargo.associate { it.id to UUID.randomUUID().toString() }
        order.copy(
            id = UUID.randomUUID().toString(),
            cargo = order.cargo.map { it.copy(id = newIds.getValue(it.id)) },
            placed = order.placed.map { it.copy(cargoId = newIds[it.cargoId] ?: it.cargoId) },
        )
    }
}
