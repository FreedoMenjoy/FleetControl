package com.fleetcontrol.app.ui.common

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.os.ConfigurationCompat
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.PalletType
import com.fleetcontrol.app.domain.model.PlacementWarning
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.domain.model.Truck
import com.fleetcontrol.app.domain.model.TruckLimits
import java.text.DateFormat
import java.text.DecimalFormatSymbols
import java.util.Date
import java.util.Locale

val LocalAppLocale = staticCompositionLocalOf { Locale.getDefault() }

fun Context.appLocale(): Locale =
    ConfigurationCompat.getLocales(resources.configuration).get(0) ?: Locale.getDefault()

fun formatMeters(mm: Int, locale: Locale): String {
    val text = String.format(locale, "%.2f", mm / 1000.0)
    val separator = DecimalFormatSymbols.getInstance(locale).decimalSeparator
    return text.trimEnd('0').trimEnd(separator)
}

fun formatNumber(value: Double, locale: Locale): String {
    val text = String.format(locale, "%.2f", value)
    val separator = DecimalFormatSymbols.getInstance(locale).decimalSeparator
    return text.trimEnd('0').trimEnd(separator)
}

fun formatDecimal1(value: Double, locale: Locale): String = String.format(locale, "%.1f", value)

fun formatKg(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.ROOT, "%.1f", value)

fun PalletType.shortLabelRes(): Int = when (this) {
    PalletType.EURO -> R.string.fc_pallet_euro_short
    PalletType.FINNISH -> R.string.fc_pallet_fin_short
    PalletType.AMERICAN -> R.string.fc_pallet_us_short
    PalletType.CUSTOM -> R.string.fc_pallet_custom_short
}

fun PalletType.fullLabelRes(): Int = when (this) {
    PalletType.EURO -> R.string.fc_pallet_euro
    PalletType.FINNISH -> R.string.fc_pallet_fin
    PalletType.AMERICAN -> R.string.fc_pallet_us
    PalletType.CUSTOM -> R.string.fc_pallet_custom
}

fun PlacementWarning.textRes(): Int = when (this) {
    PlacementWarning.SOME_NOT_PLACED -> R.string.fc_warn_not_placed
    PlacementWarning.OVER_CAPACITY -> R.string.fc_warn_over_capacity
    PlacementWarning.AXLES_OVERLOADED -> R.string.fc_warn_axles
    PlacementWarning.NO_AXLE_DATA -> R.string.fc_warn_no_axles
}

fun truckDisplayName(ctx: Context, name: String?): String = when (name) {
    null -> ctx.getString(R.string.fc_truck_unnamed)
    "Газель" -> ctx.getString(R.string.fc_preset_gazelle)
    "Грузовик 5 т" -> ctx.getString(R.string.fc_preset_truck5t)
    "Фура 13,6 м" -> ctx.getString(R.string.fc_preset_semi)
    "Грузовик 3,5 т" -> ctx.getString(R.string.fc_preset_truck3_5t)
    "Грузовик 7,5 т" -> ctx.getString(R.string.fc_preset_truck7_5t)
    "Грузовик 10 т" -> ctx.getString(R.string.fc_preset_truck10t)
    "Грузовик 12 т" -> ctx.getString(R.string.fc_preset_truck12t)
    "Грузовик 15 т" -> ctx.getString(R.string.fc_preset_truck15t)
    "Грузовик 18 т" -> ctx.getString(R.string.fc_preset_truck18t)
    "Грузовик 20 т" -> ctx.getString(R.string.fc_preset_truck20t)
    "Грузовик 26 т" -> ctx.getString(R.string.fc_preset_truck26t)
    "Грузовик 32 т" -> ctx.getString(R.string.fc_preset_truck32t)
    "Полуприцеп 12 м" -> ctx.getString(R.string.fc_preset_semi12)
    "Полуприцеп 13,6 м (рефрижератор)" -> ctx.getString(R.string.fc_preset_reefer)
    "Автопоезд 16,5 м" -> ctx.getString(R.string.fc_preset_roadtrain)
    else -> name
}

fun truckSpecLines(ctx: Context, truck: Truck): List<String> {
    val l = ctx.appLocale()
    val lines = listOf(
        ctx.getString(R.string.fc_spec_length, formatMeters(truck.lengthMm, l)),
        ctx.getString(R.string.fc_spec_width, formatMeters(truck.widthMm, l)),
        ctx.getString(R.string.fc_spec_height, formatMeters(truck.heightMm, l)),
        ctx.getString(R.string.fc_spec_load, formatKg(truck.maxLoadKg)),
        ctx.getString(R.string.fc_spec_volume, formatDecimal1(truck.volumeM3, l)),
    )
    return if (truck.widthMm > TruckLimits.REFRIGERATED_WIDTH_MM) lines + ctx.getString(R.string.fc_refrigerated_note) else lines
}

fun axleSpecLines(ctx: Context, truck: Truck, index: Int): List<String> {
    val l = ctx.appLocale()
    val axle = truck.axles[index]
    return buildList {
        add(ctx.getString(R.string.fc_axle_position_value, formatMeters(axle.positionMm, l)))
        add(
            ctx.getString(
                if (axle.wheelsPerSide == 2) R.string.fc_axle_wheels_dual else R.string.fc_axle_wheels_single,
                axle.tireCount,
            )
        )
        add(ctx.getString(R.string.fc_axle_empty, formatKg(axle.emptyLoadKg)))
        add(ctx.getString(R.string.fc_axle_max, formatKg(axle.maxLoadKg)))
    }
}

fun cargoTitle(ctx: Context, item: CargoItem): String {
    val type = ctx.getString(item.pallet.type.fullLabelRes())
    val label = item.pallet.name?.let { "$type «$it»" } ?: type
    return ctx.getString(R.string.fc_cargo_title, label, item.quantity)
}

fun cargoDetails(ctx: Context, item: CargoItem): String {
    val base = ctx.getString(
        R.string.fc_cargo_details,
        item.pallet.lengthMm, item.pallet.widthMm, item.heightMm, formatKg(item.weightKg),
    )
    val stacking = item.stacking?.let {
        ctx.getString(R.string.fc_cargo_stackable, it.maxTiers, formatKg(it.maxLoadOnTopKg))
    }
    val onTop = if (item.stacking == null && item.canBePlacedOnTop) ctx.getString(R.string.fc_cargo_on_top) else null
    return listOfNotNull(base, stacking, onTop).joinToString(" · ")
}

fun orderSummaryLines(ctx: Context, order: SavedOrder): List<String> {
    val locale = ctx.appLocale()
    return buildList {
        add(
            ctx.getString(
                R.string.fc_order_created,
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale).format(Date(order.createdAt)),
            )
        )
        add("")
        add(ctx.getString(R.string.fc_order_truck, truckDisplayName(ctx, order.truck.name)))
        truckSpecLines(ctx, order.truck).forEach { add("  $it") }
        order.truck.axles.indices.forEach { i ->
            add("  " + ctx.getString(R.string.fc_axle_title, i + 1))
            axleSpecLines(ctx, order.truck, i).forEach { add("      $it") }
        }
        add("")
        add(ctx.getString(R.string.fc_order_cargo))
        order.cargo.forEachIndexed { i, item ->
            add("  ${i + 1}. " + cargoTitle(ctx, item))
            add("      " + cargoDetails(ctx, item))
        }
        add("")
        add(ctx.getString(R.string.fc_order_total, order.totalPallets, formatKg(order.totalWeightKg)))
    }
}

fun palletTemplateLines(ctx: Context, t: PalletTemplate): List<String> = buildList {
    add(ctx.getString(R.string.fc_spec_p_length, t.lengthMm))
    add(ctx.getString(R.string.fc_spec_p_width, t.widthMm))
    t.heightMm?.let { add(ctx.getString(R.string.fc_spec_p_height, it)) }
    t.weightKg?.let { add(ctx.getString(R.string.fc_spec_p_weight, formatKg(it))) }
    t.stacking?.let { add(ctx.getString(R.string.fc_cargo_stackable, it.maxTiers, formatKg(it.maxLoadOnTopKg))) }
    if (t.stacking == null && t.canBePlacedOnTop) add(ctx.getString(R.string.fc_cargo_on_top))
}
