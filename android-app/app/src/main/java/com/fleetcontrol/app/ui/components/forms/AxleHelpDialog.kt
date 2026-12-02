package com.fleetcontrol.app.ui.components.forms

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R

@Composable
fun AxleHelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fc_help_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = painterResource(R.drawable.axle_measurement_diagram),
                    contentDescription = stringResource(R.string.fc_help_diagram_description),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(178.dp),
                )
                Text(stringResource(R.string.fc_help_caption), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.fc_help_first_title), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.fc_help_first_text), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.fc_help_dist_title), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.fc_help_dist_text), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.fc_help_wheels_title), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.fc_help_wheels_text), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.fc_help_empty_title), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.fc_help_empty_text), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.fc_help_max_title), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.fc_help_max_text), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.fc_ok)) } },
    )
}

