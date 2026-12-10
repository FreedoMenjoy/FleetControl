package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import com.fleetcontrol.app.R

@Composable
fun SaveSuggestedOrdersDialog(
    count: Int,
    defaultNames: List<String>,
    onSave: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val names = remember(count, defaultNames) { mutableStateListOf<String>().apply {
        repeat(count) { add(defaultNames.getOrNull(it).orEmpty()) }
    } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fc_save_suggested_title)) },
        text = {
            Column(
                Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(count) { index ->
                    OutlinedTextField(
                        value = names[index],
                        onValueChange = { names[index] = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.fc_save_suggested_name, index + 1)) },
                        supportingText = { Text(stringResource(R.string.fc_save_suggested_default, defaultNames[index])) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            hintLocales = LocaleList(Locale("ru"), Locale("en")),
                        ),
                    )
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(names.toList()) }) { Text(stringResource(R.string.fc_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_cancel)) } },
    )
}
