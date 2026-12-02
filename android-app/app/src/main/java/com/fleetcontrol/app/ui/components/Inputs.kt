package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number,
    errorText: String? = null,
    noteText: String? = null,
    integerOnly: Boolean = false,
    allowNegative: Boolean = false,
) {
    val support: (@Composable () -> Unit)? = if (errorText != null) {
        { Text(errorText) }
    } else if (noteText != null) {
        { Text(noteText) }
    } else {
        null
    }
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            onValueChange(
                if (integerOnly) input.filter { it.isDigit() } else if (allowNegative) input.replace('−', '-').filter { it.isDigit() || it == '-' || it == '.' || it == ',' } else input.filter { it != '-' && it != '−' }
            )
        },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        isError = errorText != null,
        supportingText = support,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier,
    )
}

@Composable
fun SelectButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val padding = PaddingValues(horizontal = 4.dp)
    if (selected) {
        Button(onClick = onClick, modifier = modifier, contentPadding = padding) { Text(text, maxLines = 1) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier, contentPadding = padding) { Text(text, maxLines = 1) }
    }
}
