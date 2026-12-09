package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fleetcontrol.app.R
import com.fleetcontrol.app.ui.common.ExportFormat

@Composable
fun ExportDialog(
    onDismiss: () -> Unit,
    onSave: (ExportFormat) -> Unit,
    onSaveAndShare: (ExportFormat) -> Unit,
) {
    var selectedFormat by remember { mutableStateOf(ExportFormat.PDF) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fc_export)) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { selectedFormat = ExportFormat.PDF },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = selectedFormat == ExportFormat.PDF, onClick = { selectedFormat = ExportFormat.PDF })
                    Text(stringResource(R.string.fc_export_pdf))
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { selectedFormat = ExportFormat.JSON },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = selectedFormat == ExportFormat.JSON, onClick = { selectedFormat = ExportFormat.JSON })
                    Text(stringResource(R.string.fc_export_json))
                }
            }
        },
        confirmButton = {
            Column {
                Button(onClick = { onSave(selectedFormat) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.fc_save))
                }
                TextButton(onClick = { onSaveAndShare(selectedFormat) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.fc_export_save_and_share))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_cancel)) }
        },
    )
}
