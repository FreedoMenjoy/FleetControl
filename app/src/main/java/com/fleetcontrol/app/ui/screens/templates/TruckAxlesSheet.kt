package com.fleetcontrol.app.ui.screens.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.fleetcontrol.app.ui.components.FcSegmented
import com.fleetcontrol.app.ui.components.FcTextField
import com.fleetcontrol.app.ui.components.TimedErrorNotice
import com.fleetcontrol.app.ui.components.forms.AxleDraft
import com.fleetcontrol.app.ui.components.forms.TruckFormState
import com.fleetcontrol.app.domain.model.AxleLimits
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.screens.home.components.AxleHelpSheet
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun TruckAxlesSheet(
    form: TruckFormState,
    templateName: String,
    onClose: () -> Unit,
) {
    val c = FcTheme.colors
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

        form.axleRows.forEachIndexed { index, row ->
            FcAxleCard(
                number = index + 1,
                draft = row,
                canDelete = form.axleRows.size > 2,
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
            FcButton(
                text = stringResource(R.string.fc_axle_howto),
                onClick = { helpOpen = true },
                style = FcButtonStyle.Ghost,
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (helpOpen) AxleHelpSheet(onDismiss = { helpOpen = false })
}
