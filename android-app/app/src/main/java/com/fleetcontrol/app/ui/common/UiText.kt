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

fun Throwable.toUiText(): UiText = uiText(R.string.fc_err_check_values)

fun String.toDoubleLoose(): Double? = trim().replace(',', '.').toDoubleOrNull()
