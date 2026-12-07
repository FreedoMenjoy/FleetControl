package com.fleetcontrol.app.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.AppLanguage
import com.fleetcontrol.app.domain.model.ThemeMode
import com.fleetcontrol.app.ui.AppViewModelProvider

private const val SUPPORT_EMAIL = "norellagameyt@gmail.com"

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val settings by viewModel.settings.collectAsState()
    val ctx = LocalContext.current
    var aboutOpen by remember { mutableStateOf(false) }
    var supportError by remember { mutableStateOf(false) }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.fc_set_theme), style = MaterialTheme.typography.titleMedium)
                ThemeOption(R.string.fc_theme_light, settings.themeMode == ThemeMode.LIGHT) { viewModel.setTheme(ThemeMode.LIGHT) }
                ThemeOption(R.string.fc_theme_dark, settings.themeMode == ThemeMode.DARK) { viewModel.setTheme(ThemeMode.DARK) }
                ThemeOption(R.string.fc_theme_system, settings.themeMode == ThemeMode.SYSTEM) { viewModel.setTheme(ThemeMode.SYSTEM) }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.fc_set_language), style = MaterialTheme.typography.titleMedium)
                ThemeOption(R.string.fc_lang_ru, settings.language == AppLanguage.RUSSIAN) { viewModel.setLanguage(AppLanguage.RUSSIAN) }
                ThemeOption(R.string.fc_lang_en, settings.language == AppLanguage.ENGLISH) { viewModel.setLanguage(AppLanguage.ENGLISH) }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.fc_set_colorblind), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Switch(checked = settings.colorBlindMode, onCheckedChange = viewModel::setColorBlind)
                }
                Text(stringResource(R.string.fc_set_colorblind_hint), style = MaterialTheme.typography.bodySmall)
            }
        }

        OutlinedButton(onClick = { aboutOpen = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.fc_set_about))
        }
        OutlinedButton(
            onClick = {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:")
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                    putExtra(Intent.EXTRA_SUBJECT, ctx.getString(R.string.fc_support_subject))
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    ctx.startActivity(intent)
                    supportError = false
                } catch (e: ActivityNotFoundException) {
                    supportError = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.fc_set_support)) }
        if (supportError) Text(stringResource(R.string.fc_support_no_app), color = MaterialTheme.colorScheme.error)
    }

    if (aboutOpen) {
        val version = remember {
            runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "—"
        }
        AlertDialog(
            onDismissRequest = { aboutOpen = false },
            title = { Text(stringResource(R.string.fc_about_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.fc_about_version, version))
                    Text(stringResource(R.string.fc_about_text))
                }
            },
            confirmButton = { TextButton(onClick = { aboutOpen = false }) { Text(stringResource(R.string.fc_ok)) } },
        )
    }
}

@Composable
private fun ThemeOption(@StringRes labelRes: Int, selected: Boolean, onSelect: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(stringResource(labelRes), Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp))
    }
}
