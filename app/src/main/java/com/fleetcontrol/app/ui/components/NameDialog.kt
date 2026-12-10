package com.fleetcontrol.app.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import com.fleetcontrol.app.R

@Composable
fun NameDialog(
    title: String,
    hint: String,
    onConfirm: (name: String) -> Unit,
    onDismiss: () -> Unit,
    initial: String = "",
    required: Boolean = false,
) {
    var name by remember { mutableStateOf(initial) }
    var showError by remember { mutableStateOf(false) }
    val missing = required && name.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(hint, maxLines = 2) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    hintLocales = LocaleList(Locale("ru"), Locale("en")),
                ),
                isError = showError && missing,
                supportingText = if (showError && missing) {
                    { Text(stringResource(R.string.fc_err_name_required)) }
                } else {
                    null
                },
            )
        },
        confirmButton = {
            Button(onClick = {
                if (missing) showError = true else onConfirm(name)
            }) { Text(stringResource(R.string.fc_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_cancel)) } },
    )
}
