package com.fleetcontrol.app.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.AppLanguage
import com.fleetcontrol.app.domain.model.ThemeMode
import com.fleetcontrol.app.ui.AppViewModelProvider
import com.fleetcontrol.app.ui.components.FcAppIcon
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcCard
import com.fleetcontrol.app.ui.components.FcListRow
import com.fleetcontrol.app.ui.components.FcLogoHorizontal
import com.fleetcontrol.app.ui.components.FcSegmented
import com.fleetcontrol.app.ui.components.FcToggleRow
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType
import com.fleetcontrol.app.ui.theme.OnestFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private const val SUPPORT_EMAIL = "norellagameyt@gmail.com"

private val themeModes = listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM)
private val languages = listOf(AppLanguage.RUSSIAN, AppLanguage.ENGLISH)

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val settings by viewModel.settings.collectAsState()
    val ctx = LocalContext.current
    val c = FcTheme.colors
    var aboutOpen by remember { mutableStateOf(false) }
    var supportError by remember { mutableStateOf(false) }
    val version = remember {
        runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "—"
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {

        Row(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(start = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.fc_settings_title), style = FcType.display, color = c.textPrimary)
        }

        FcCard(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(R.string.fc_set_theme), style = FcType.labelS, color = c.textSecondary)
                FcSegmented(
                    options = listOf(
                        stringResource(R.string.fc_theme_light),
                        stringResource(R.string.fc_theme_dark),
                        stringResource(R.string.fc_theme_system_short),
                    ),
                    selectedIndex = themeModes.indexOf(settings.themeMode).coerceAtLeast(0),
                    onSelect = { viewModel.setTheme(themeModes[it]) },
                )

                Text(stringResource(R.string.fc_set_language), style = FcType.labelS, color = c.textSecondary)
                FcSegmented(
                    options = listOf(
                        stringResource(R.string.fc_lang_ru),
                        stringResource(R.string.fc_lang_en),
                    ),
                    selectedIndex = languages.indexOf(settings.language).coerceAtLeast(0),
                    onSelect = { viewModel.setLanguage(languages[it]) },
                )

                FcToggleRow(
                    title = stringResource(R.string.fc_set_colorblind_mode),
                    hint = stringResource(R.string.fc_set_colorblind_hint_short),
                    checked = settings.colorBlindMode,
                    onCheckedChange = viewModel::setColorBlind,
                )
            }
        }

        FcCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 4.dp)) {
                FcListRow(
                    icon = FcIcons.Info,
                    title = stringResource(R.string.fc_set_about),
                    subtitle = stringResource(R.string.fc_set_version_row, version),
                    onClick = { aboutOpen = true },
                )
                FcListRow(
                    icon = FcIcons.Mail,
                    title = stringResource(R.string.fc_set_support),
                    subtitle = stringResource(R.string.fc_set_support_hint),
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
                )
            }
        }
        if (supportError) {
            Text(
                stringResource(R.string.fc_support_no_app),
                style = FcType.bodyS,
                color = c.danger,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }

        Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
            FcLogoHorizontal()
        }
    }

    if (aboutOpen) {
        AboutDialog(version = version, onDismiss = { aboutOpen = false })
    }
}

@Composable
private fun AboutDialog(version: String, onDismiss: () -> Unit) {
    val c = FcTheme.colors
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {

        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 340.dp)
                .fillMaxWidth(),
            shape = FcShapes.xl,
            color = c.bgSurface,
            shadowElevation = 12.dp,
        ) {
            Column(
                Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FcAppIcon()
                Text(
                    stringResource(R.string.fc_about_title),
                    style = TextStyle(
                        fontFamily = OnestFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        letterSpacing = (-0.3).sp,
                    ),
                    color = c.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(R.string.fc_set_version_row, version),
                    style = FcType.bodyS,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(R.string.fc_about_text_short),
                    style = FcType.bodyM,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center,
                )
                FcButton(
                    text = stringResource(R.string.fc_ok),
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
