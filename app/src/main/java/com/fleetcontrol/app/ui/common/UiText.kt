package com.fleetcontrol.app.ui.common

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.fleetcontrol.app.R

sealed interface UiText {
    data class Res(@param:StringRes val id: Int, val args: List<Any> = emptyList()) : UiText
    data class Raw(val value: String) : UiText
}

data class Notice(val text: UiText, val isError: Boolean = false, val id: Long = System.nanoTime())

fun uiText(@StringRes id: Int, vararg args: Any): UiText = UiText.Res(id, args.toList())

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Res -> stringResource(id, *args.toTypedArray())
    is UiText.Raw -> value
}

fun UiText.asString(context: Context): String = when (this) {
    is UiText.Res -> context.getString(id, *args.toTypedArray())
    is UiText.Raw -> value
}

class FormError(val text: UiText) : IllegalArgumentException()

fun Throwable.toUiText(): UiText = (this as? FormError)?.text ?: uiText(R.string.fc_err_check_values)

fun String.requireInt(@StringRes err: Int): Int = trim().toIntOrNull() ?: throw FormError(uiText(err))

fun String.requirePositiveInt(@StringRes err: Int): Int =
    requireInt(err).also { if (it <= 0) throw FormError(uiText(R.string.fc_err_positive)) }

fun String.requireDouble(@StringRes err: Int): Double = toDoubleLoose() ?: throw FormError(uiText(err))

fun String.requirePositiveDouble(@StringRes err: Int): Double =
    requireDouble(err).also { if (it <= 0.0) throw FormError(uiText(R.string.fc_err_positive)) }

fun String.requireNonNegativeDouble(@StringRes err: Int): Double =
    requireDouble(err).also { if (it < 0.0) throw FormError(uiText(R.string.fc_err_negative)) }

fun String.optionalPositiveInt(@StringRes err: Int): Int? = if (isBlank()) null else requirePositiveInt(err)

fun String.optionalNonNegativeDouble(@StringRes err: Int): Double? =
    if (isBlank()) null else requireNonNegativeDouble(err)

fun String.toDoubleLoose(): Double? = trim().replace(',', '.').toDoubleOrNull()
