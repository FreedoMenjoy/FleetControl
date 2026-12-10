package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.fleetcontrol.app.R

@Composable
fun FcNameSheet(
    title: String,
    label: String,
    initial: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
    placeholder: String? = null,
    allowBlank: Boolean = false,
) {
    var name by remember { mutableStateOf(initial.take(100)) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    FcBottomSheet(
        title = title,
        onDismiss = onDismiss,
        actions = {
            FcButton(
                text = stringResource(R.string.fc_cancel),
                onClick = onDismiss,
                style = FcButtonStyle.Ghost,
                modifier = Modifier.weight(1f),
            )
            FcButton(
                text = stringResource(R.string.fc_save),
                onClick = { onSave(name) },
                enabled = allowBlank || name.isNotBlank(),
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        FcTextField(
            label = label,
            value = name,
            onValueChange = { name = it.take(100) },
            keyboardType = KeyboardType.Text,
            placeholder = placeholder,
            focusRequester = focus,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
