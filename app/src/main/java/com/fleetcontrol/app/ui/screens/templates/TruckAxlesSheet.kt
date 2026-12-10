package com.fleetcontrol.app.ui.screens.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.ui.common.UiText
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.toUiText
import com.fleetcontrol.app.ui.components.FcAxleCard
import com.fleetcontrol.app.ui.components.FcBottomSheet
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcCard
import com.fleetcontrol.app.ui.components.FcTextField
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.formatDecimal1
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.visible
import com.fleetcontrol.app.ui.components.TimedErrorNotice
import com.fleetcontrol.app.ui.components.forms.AxleDraft
import com.fleetcontrol.app.ui.components.forms.TruckFormState
import com.fleetcontrol.app.domain.model.AxleLimits
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.screens.home.components.AxleHelpSheet
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun TruckAxlesSheet(
    form: TruckFormState,
    templateName: String,
    onClose: () -> Unit,
) {
    val c = FcTheme.colors
    val locale = LocalAppLocale.current
    var error by remember { mutableStateOf<UiText?>(null) }
    var helpOpen by remember { mutableStateOf(false) }
    val title = if (templateName.isBlank()) {
        stringResource(R.string.fc_axles_sheet_title)
    } else {
        stringResource(R.string.fc_axles_sheet_title_named, templateName.trim())
    }

    FcBottomSheet(
        title = title,
        onDismiss = onClose,
        actions = {
            FcButton(
                text = stringResource(R.string.fc_axles_save),
                onClick = {
                    runCatching { form.validateAxles() }
                        .onSuccess { onClose() }
                        .onFailure { error = it.toUiText() }
                },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        Text(
            stringResource(
                if (form.axleRows.isEmpty()) R.string.fc_axles_empty_hint else R.string.fc_axles_sheet_hint,
            ),
            style = FcType.bodyS,
            color = c.textSecondary,
        )
        TimedErrorNotice(error, onDismiss = { error = null })

        if (form.axleRows.isNotEmpty()) {
            val gapCm = form.cabinGap.toDoubleLoose()?.times(100.0)
            FcCard(
                Modifier.fillMaxWidth(),
                isError = form.submitted && (form.cabinLengthIssue() != null || form.cabinGapIssue() != null),
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(R.string.fc_home_cabin_title), style = FcType.titleS, color = c.textPrimary)
                        FcButton(text = stringResource(R.string.fc_home_axles_howto), onClick = { helpOpen = true }, style = FcButtonStyle.Ghost)
                    }
                    Text(stringResource(R.string.fc_home_cabin_sub), style = FcType.bodyS, color = c.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FcTextField(
                            stringResource(R.string.fc_home_cabin_length), form.cabinLength,
                            { form.updateCabinLength(it) }, Modifier.weight(1f),
                            unit = stringResource(R.string.fc_unit_short_m), keyboardType = KeyboardType.Decimal,
                            error = form.cabinLengthIssue().visible(form.submitted)?.asString(),
                        )
                        FcTextField(
                            stringResource(R.string.fc_home_cabin_gap), gapCm?.let { formatDecimal1(it, locale) }.orEmpty(),
                            { form.updateCabinGap(it.toDoubleLoose()?.div(100.0)?.toString().orEmpty()) }, Modifier.weight(1f),
                            unit = stringResource(R.string.fc_unit_short_cm), keyboardType = KeyboardType.Decimal,
                            error = form.cabinGapIssue().visible(form.submitted)?.asString(),
                        )
                    }
                }
            }
        }

        if (form.submitted && form.axleRows.size == 1) {
            Text(stringResource(R.string.fc_err_axles_min), style = FcType.bodyS, color = c.danger)
        }

        form.axleRows.forEachIndexed { index, row ->
            FcAxleCard(
                number = index + 1,
                draft = row,
                canDelete = form.axleRows.size > 2,
                positionError = form.positionIssue(index).visible(form.submitted)?.asString(),
                emptyError = form.emptyIssue(index).visible(form.submitted)?.asString(),
                maxError = form.maxIssue(index).visible(form.submitted)?.asString(),
                onChange = { form.axleRows[index] = it },
                onDelete = { form.axleRows.removeAt(index) },
            )
        }

        FcButton(
            text = stringResource(R.string.fc_axle_add),
            onClick = { repeat(if (form.axleRows.isEmpty()) 2 else 1) { if (form.axleRows.size < AxleLimits.MAX_AXLES) form.axleRows.add(AxleDraft()) } },
            style = FcButtonStyle.Tonal,
            icon = FcIcons.Plus,
            enabled = form.axleRows.size < AxleLimits.MAX_AXLES,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (form.axleRows.isNotEmpty()) {
                FcButton(
                    text = stringResource(R.string.fc_axles_clear),
                    onClick = { form.axleRows.clear() },
                    style = FcButtonStyle.Ghost,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (helpOpen) AxleHelpSheet(onDismiss = { helpOpen = false })
}
