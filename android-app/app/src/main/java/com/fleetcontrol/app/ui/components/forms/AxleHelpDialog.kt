package com.fleetcontrol.app.ui.components.forms

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fleetcontrol.app.R

@Composable
fun AxleHelpDialog(onDismiss: () -> Unit) {
    var isDiagramFullscreen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fc_help_title)) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.axle_measurement_diagram),
                    contentDescription = stringResource(R.string.fc_help_diagram_description),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                        .clickable { isDiagramFullscreen = true },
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

    if (isDiagramFullscreen) {
        Dialog(
            onDismissRequest = { isDiagramFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.axle_measurement_diagram),
                    contentDescription = stringResource(R.string.fc_help_diagram_description),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { isDiagramFullscreen = false },
                )
                TextButton(
                    onClick = { isDiagramFullscreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                ) {
                    Text("✕", color = Color.White, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}