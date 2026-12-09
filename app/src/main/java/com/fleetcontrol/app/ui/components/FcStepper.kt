package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun FcStepper(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 10000,
    errorText: String? = null,
) {
    val c = FcTheme.colors
    val current = value.trim().toIntOrNull() ?: min
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = FcType.labelS, color = c.textSecondary)
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(FcShapes.md)
                .background(c.bgField)
                .border(BorderStroke(1.dp, c.borderDefault), FcShapes.md)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepButton(FcIcons.Minus, stringResource(R.string.fc_stepper_minus)) {
                onValueChange(maxOf(min, current - 1).toString())
            }
            BasicTextField(
                value = value,
                onValueChange = { input -> onValueChange(input.filter { it.isDigit() }) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = FcType.bodyMMedium.copy(color = c.textPrimary, textAlign = TextAlign.Center),
                cursorBrush = SolidColor(c.primary),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            )
            StepButton(FcIcons.Plus, stringResource(R.string.fc_stepper_plus)) {
                onValueChange(minOf(max, current + 1).toString())
            }
        }
        if (errorText != null) Text(errorText, style = FcType.bodyS, color = c.danger)
    }
}

@Composable
private fun StepButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    val c = FcTheme.colors
    Box(
        Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(c.bgRaised)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(20.dp))
    }
}
