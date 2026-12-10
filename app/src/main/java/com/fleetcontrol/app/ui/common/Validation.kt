package com.fleetcontrol.app.ui.common

import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.AxleLimits
import com.fleetcontrol.app.domain.model.PalletLimits
import com.fleetcontrol.app.domain.model.TruckLimits
import java.util.Locale

class FieldIssue(val text: UiText, val immediate: Boolean)

data class NumberRule(
    val min: Double,
    val max: Double,
    val minText: UiText,
    val maxText: UiText,
    val requiredText: UiText,
    val integerOnly: Boolean = false,
    val optional: Boolean = false,
) {
    fun check(raw: String): FieldIssue? {
        if (raw.isBlank()) return if (optional) null else FieldIssue(requiredText, false)
        val value = (if (integerOnly) raw.trim().toIntOrNull()?.toDouble() else raw.toDoubleLoose())
            ?: return FieldIssue(requiredText, false)
        if (value < min - EPSILON) return FieldIssue(minText, true)
        if (value > max + EPSILON) return FieldIssue(maxText, true)
        return null
    }

    private companion object {
        const val EPSILON = 1e-9
    }
}

fun FieldIssue?.visible(submitted: Boolean): UiText? = this?.takeIf { it.immediate || submitted }?.text

private fun minOf(id: Int, value: Double, locale: Locale) = uiText(id, formatNumber(value, locale))

private val required get() = uiText(R.string.fc_err_required)

class TruckRules(locale: Locale) {
    val length = NumberRule(
        TruckLimits.MIN_LENGTH_MM / 1000.0, TruckLimits.MAX_LENGTH_MM / 1000.0,
        minOf(R.string.fc_err_min_m, TruckLimits.MIN_LENGTH_MM / 1000.0, locale),
        minOf(R.string.fc_err_max_m, TruckLimits.MAX_LENGTH_MM / 1000.0, locale), required,
    )
    val width = NumberRule(
        TruckLimits.MIN_WIDTH_MM / 1000.0, TruckLimits.MAX_WIDTH_MM / 1000.0,
        minOf(R.string.fc_err_min_m, TruckLimits.MIN_WIDTH_MM / 1000.0, locale),
        minOf(R.string.fc_err_max_m, TruckLimits.MAX_WIDTH_MM / 1000.0, locale), required,
    )
    val height = NumberRule(
        TruckLimits.MIN_HEIGHT_MM / 1000.0, TruckLimits.MAX_HEIGHT_MM / 1000.0,
        minOf(R.string.fc_err_min_m, TruckLimits.MIN_HEIGHT_MM / 1000.0, locale),
        minOf(R.string.fc_err_max_m, TruckLimits.MAX_HEIGHT_MM / 1000.0, locale), required,
    )
    val load = NumberRule(
        TruckLimits.MIN_LOAD_KG, TruckLimits.MAX_LOAD_KG,
        minOf(R.string.fc_err_min_kg, TruckLimits.MIN_LOAD_KG, locale),
        minOf(R.string.fc_err_max_kg, TruckLimits.MAX_LOAD_KG, locale), required,
    )
    val axleDistance = NumberRule(
        AxleLimits.MIN_DISTANCE_MM / 1000.0, AxleLimits.MAX_DISTANCE_MM / 1000.0,
        minOf(R.string.fc_err_min_m, AxleLimits.MIN_DISTANCE_MM / 1000.0, locale),
        minOf(R.string.fc_err_max_m, AxleLimits.MAX_DISTANCE_MM / 1000.0, locale), required,
    )
    val axleLoad = NumberRule(
        AxleLimits.MIN_LOAD_KG, AxleLimits.MAX_LOAD_KG,
        minOf(R.string.fc_err_min_kg, AxleLimits.MIN_LOAD_KG, locale),
        minOf(R.string.fc_err_max_kg, AxleLimits.MAX_LOAD_KG, locale), required,
    )
}

class PalletRules(locale: Locale) {
    val length = NumberRule(
        PalletLimits.MIN_SIDE_MM.toDouble(), PalletLimits.MAX_LENGTH_MM.toDouble(),
        minOf(R.string.fc_err_min_mm, PalletLimits.MIN_SIDE_MM.toDouble(), locale),
        minOf(R.string.fc_err_max_mm, PalletLimits.MAX_LENGTH_MM.toDouble(), locale), required, integerOnly = true,
    )
    val width = NumberRule(
        PalletLimits.MIN_SIDE_MM.toDouble(), PalletLimits.MAX_WIDTH_MM.toDouble(),
        minOf(R.string.fc_err_min_mm, PalletLimits.MIN_SIDE_MM.toDouble(), locale),
        minOf(R.string.fc_err_max_mm, PalletLimits.MAX_WIDTH_MM.toDouble(), locale), required, integerOnly = true,
    )
    val height = NumberRule(
        PalletLimits.MIN_HEIGHT_MM.toDouble(), PalletLimits.MAX_HEIGHT_MM.toDouble(),
        minOf(R.string.fc_err_min_mm, PalletLimits.MIN_HEIGHT_MM.toDouble(), locale),
        minOf(R.string.fc_err_max_mm, PalletLimits.MAX_HEIGHT_MM.toDouble(), locale), required, integerOnly = true,
    )
    val weight = NumberRule(
        PalletLimits.MIN_WEIGHT_KG, PalletLimits.MAX_WEIGHT_KG,
        minOf(R.string.fc_err_min_kg, PalletLimits.MIN_WEIGHT_KG, locale),
        minOf(R.string.fc_err_max_kg, PalletLimits.MAX_WEIGHT_KG, locale), required,
    )
    val quantity = NumberRule(
        PalletLimits.MIN_QUANTITY.toDouble(), PalletLimits.MAX_QUANTITY.toDouble(),
        minOf(R.string.fc_err_min_count, PalletLimits.MIN_QUANTITY.toDouble(), locale),
        minOf(R.string.fc_err_max_count, PalletLimits.MAX_QUANTITY.toDouble(), locale), required, integerOnly = true,
    )
    val tiers = NumberRule(
        2.0, Double.MAX_VALUE,
        minOf(R.string.fc_err_min_count, 2.0, locale),
        minOf(R.string.fc_err_max_count, Double.MAX_VALUE, locale), required, integerOnly = true,
    )
}
