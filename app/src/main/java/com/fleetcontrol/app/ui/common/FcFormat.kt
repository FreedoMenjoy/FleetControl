package com.fleetcontrol.app.ui.common

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

fun formatThousands(value: Double, locale: Locale): String =
    DecimalFormat("#,##0.#", DecimalFormatSymbols(locale)).format(value)

fun formatMetersMin1(mm: Int, locale: Locale): String =
    DecimalFormat("0.0#", DecimalFormatSymbols(locale)).format(mm / 1000.0)
