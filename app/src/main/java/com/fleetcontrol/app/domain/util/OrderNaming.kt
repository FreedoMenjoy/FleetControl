package com.fleetcontrol.app.domain.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OrderNaming {
    fun defaultName(prefix: String, nowMillis: Long = System.currentTimeMillis()): String =
        "$prefix ${SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).format(Date(nowMillis))}"

    fun defaultTruckName(prefix: String, truckNumber: Int, nowMillis: Long = System.currentTimeMillis()): String =
        "$prefix ${SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).format(Date(nowMillis))} — машина $truckNumber"

    fun resolve(userInput: String?, prefix: String, nowMillis: Long = System.currentTimeMillis()): String {
        val trimmed = userInput?.trim()
        return if (trimmed.isNullOrEmpty()) defaultName(prefix, nowMillis) else trimmed
    }
}
