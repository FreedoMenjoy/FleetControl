package com.fleetcontrol.app.data.mapper

import com.fleetcontrol.app.domain.model.Axle
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.Pallet
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.PalletType
import com.fleetcontrol.app.domain.model.PlacedCargo
import com.fleetcontrol.app.domain.model.PlacementMode
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckTemplate
import org.json.JSONArray
import org.json.JSONObject

private fun JSONObject.optStringOrNull(key: String): String? =
    if (has(key) && !isNull(key)) getString(key).takeIf { it.isNotBlank() } else null

private fun JSONObject.optIntOrNull(key: String): Int? = if (has(key) && !isNull(key)) getInt(key) else null

private fun JSONObject.optDoubleOrNull(key: String): Double? = if (has(key) && !isNull(key)) getDouble(key) else null

private inline fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
    List(length()) { transform(getJSONObject(it)) }

fun Axle.toJson(): JSONObject = JSONObject()
    .put("positionMm", positionMm)
    .put("emptyLoadKg", emptyLoadKg)
    .put("maxLoadKg", maxLoadKg)
    .put("wheelsPerSide", wheelsPerSide)

fun JSONObject.toAxle(): Axle = Axle(
    positionMm = getInt("positionMm"),
    emptyLoadKg = getDouble("emptyLoadKg"),
    maxLoadKg = getDouble("maxLoadKg"),
    wheelsPerSide = optInt("wheelsPerSide", 1),
)

private fun List<Axle>.toJsonArray(): JSONArray = JSONArray().also { arr -> forEach { arr.put(it.toJson()) } }

private fun JSONObject.readAxles(): List<Axle> =
    optJSONArray("axles")?.mapObjects { it.toAxle() } ?: emptyList()

private fun StackingRule.toJson(): JSONObject =
    JSONObject().put("maxLoadOnTopKg", maxLoadOnTopKg).put("maxTiers", maxTiers)

private fun JSONObject.readStacking(): StackingRule? =
    optJSONObject("stacking")?.let { StackingRule(it.getDouble("maxLoadOnTopKg"), it.getInt("maxTiers")) }

fun Truck.toJson(): JSONObject = JSONObject()
    .put("lengthMm", lengthMm)
    .put("widthMm", widthMm)
    .put("heightMm", heightMm)
    .put("maxLoadKg", maxLoadKg)
    .put("cabinLengthMm", cabinLengthMm)
    .put("cabinGapMm", cabinGapMm)
    .also { json -> name?.let { json.put("name", it) } }
    .put("axles", axles.toJsonArray())

fun JSONObject.toTruck(): Truck = Truck(
    lengthMm = getInt("lengthMm"),
    widthMm = getInt("widthMm"),
    heightMm = getInt("heightMm"),
    maxLoadKg = getDouble("maxLoadKg"),
    name = optStringOrNull("name"),
    axles = readAxles(),
    cabinLengthMm = optInt("cabinLengthMm", 1800),
    cabinGapMm = optInt("cabinGapMm", 50),
)

private fun Pallet.toJson(): JSONObject = JSONObject()
    .put("type", type.name)
    .put("lengthMm", lengthMm)
    .put("widthMm", widthMm)
    .also { json -> name?.let { json.put("name", it) } }

private fun JSONObject.toPallet(): Pallet = Pallet(
    type = PalletType.valueOf(getString("type")),
    lengthMm = getInt("lengthMm"),
    widthMm = getInt("widthMm"),
    name = optStringOrNull("name"),
)

fun CargoItem.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("pallet", pallet.toJson())
    .put("quantity", quantity)
    .put("heightMm", heightMm)
    .put("weightKg", weightKg)
    .also { json -> stacking?.let { json.put("stacking", it.toJson()) } }
    .put("canBePlacedOnTop", canBePlacedOnTop)

fun JSONObject.toCargoItem(): CargoItem = CargoItem(
    id = getString("id"),
    pallet = getJSONObject("pallet").toPallet(),
    quantity = getInt("quantity"),
    heightMm = getInt("heightMm"),
    weightKg = getDouble("weightKg"),
    stacking = readStacking(),
    canBePlacedOnTop = optBoolean("canBePlacedOnTop", false),
)

fun PlacedCargo.toJson(): JSONObject = JSONObject()
    .put("cargoId", cargoId)
    .put("xMm", xMm).put("yMm", yMm).put("zMm", zMm)
    .put("lengthMm", lengthMm).put("widthMm", widthMm).put("heightMm", heightMm)
    .put("weightKg", weightKg)
    .put("tier", tier)

fun JSONObject.toPlacedCargo(): PlacedCargo = PlacedCargo(
    cargoId = getString("cargoId"),
    xMm = getInt("xMm"), yMm = getInt("yMm"), zMm = getInt("zMm"),
    lengthMm = getInt("lengthMm"), widthMm = getInt("widthMm"), heightMm = getInt("heightMm"),
    weightKg = getDouble("weightKg"),
    tier = getInt("tier"),
)

fun SavedOrder.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("name", name)
    .put("createdAt", createdAt)
    .put("truck", truck.toJson())
    .put("cargo", JSONArray().also { arr -> cargo.forEach { arr.put(it.toJson()) } })
    .put("placed", JSONArray().also { arr -> placed.forEach { arr.put(it.toJson()) } })
    .also { json -> mode?.let { json.put("mode", it.name) } }

fun JSONObject.toSavedOrder(): SavedOrder = SavedOrder(
    id = getString("id"),
    name = getString("name"),
    createdAt = getLong("createdAt"),
    truck = getJSONObject("truck").toTruck(),
    cargo = getJSONArray("cargo").mapObjects { it.toCargoItem() },
    placed = optJSONArray("placed")?.mapObjects { it.toPlacedCargo() } ?: emptyList(),
    mode = optStringOrNull("mode")?.let { runCatching { PlacementMode.valueOf(it) }.getOrNull() },
)

fun PalletTemplate.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("name", name)
    .put("lengthMm", lengthMm)
    .put("widthMm", widthMm)
    .also { json ->
        heightMm?.let { json.put("heightMm", it) }
        weightKg?.let { json.put("weightKg", it) }
        stacking?.let { json.put("stacking", it.toJson()) }
    }
    .put("canBePlacedOnTop", canBePlacedOnTop)

fun JSONObject.toPalletTemplate(): PalletTemplate = PalletTemplate(
    id = getString("id"),
    name = getString("name"),
    lengthMm = getInt("lengthMm"),
    widthMm = getInt("widthMm"),
    heightMm = optIntOrNull("heightMm"),
    weightKg = optDoubleOrNull("weightKg"),
    stacking = readStacking(),
    canBePlacedOnTop = optBoolean("canBePlacedOnTop", false),
)

fun TruckTemplate.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("name", name)
    .put("lengthMm", lengthMm)
    .put("widthMm", widthMm)
    .put("heightMm", heightMm)
    .put("maxLoadKg", maxLoadKg)
    .put("cabinLengthMm", cabinLengthMm)
    .put("cabinGapMm", cabinGapMm)
    .put("axles", axles.toJsonArray())

fun JSONObject.toTruckTemplate(): TruckTemplate = TruckTemplate(
    id = getString("id"),
    name = getString("name"),
    lengthMm = getInt("lengthMm"),
    widthMm = getInt("widthMm"),
    heightMm = getInt("heightMm"),
    maxLoadKg = getDouble("maxLoadKg"),
    axles = readAxles(),
    cabinLengthMm = optInt("cabinLengthMm", 1800),
    cabinGapMm = optInt("cabinGapMm", 50),
)

fun List<PalletTemplate>.palletTemplatesToJson(): String =
    JSONObject().put("items", JSONArray().also { arr -> forEach { arr.put(it.toJson()) } }).toString()

fun String.toPalletTemplates(): List<PalletTemplate> =
    JSONObject(this).getJSONArray("items").mapObjects { it.toPalletTemplate() }

fun List<TruckTemplate>.truckTemplatesToJson(): String =
    JSONObject().put("items", JSONArray().also { arr -> forEach { arr.put(it.toJson()) } }).toString()

fun String.toTruckTemplates(): List<TruckTemplate> =
    JSONObject(this).getJSONArray("items").mapObjects { it.toTruckTemplate() }

fun List<SavedOrder>.ordersToJson(): String =
    JSONObject().put("items", JSONArray().also { arr -> forEach { arr.put(it.toJson()) } }).toString()

fun String.toOrders(): List<SavedOrder> =
    JSONObject(this).getJSONArray("items").mapObjects { it.toSavedOrder() }
