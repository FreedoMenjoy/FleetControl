package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun FcTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    unit: String = "",
    keyboardType: KeyboardType = KeyboardType.Number,
    error: String? = null,
    helper: String? = null,
    placeholder: String? = null,
    allowNegative: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    fieldColor: Color? = null,
    focusRequester: FocusRequester? = null,
) {
    val c = FcTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val isText = keyboardType == KeyboardType.Text
    val borderColor = when {
        error != null -> c.danger
        focused -> c.borderFocus
        else -> c.borderDefault
    }
    val borderWidth = if (focused || error != null) 2.dp else 1.dp

    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = FcType.labelS, color = if (focused) c.primary else c.textSecondary)
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(FcShapes.md)
                .background(fieldColor ?: c.bgField)
                .border(BorderStroke(borderWidth, borderColor), FcShapes.md)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = value,
                onValueChange = { input ->
                    onValueChange(
                        when {
                            isText -> input
                            allowNegative -> input.replace('−', '-')
                            else -> input.filter { it != '-' && it != '−' }
                        },
                    )
                },
                modifier = Modifier.weight(1f).then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                singleLine = true,
                textStyle = FcType.bodyMMedium.copy(color = c.textPrimary),
                cursorBrush = SolidColor(c.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = if (isText) KeyboardCapitalization.Sentences else KeyboardCapitalization.None,
                    autoCorrectEnabled = isText,
                    keyboardType = if (allowNegative) KeyboardType.Text else keyboardType,
                    imeAction = imeAction,
                    hintLocales = if (isText) LocaleList(Locale("ru"), Locale("en")) else null,
                ),
                interactionSource = interaction,
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(placeholder, style = FcType.bodyMMedium, color = c.textDisabled, maxLines = 1)
                        }
                        inner()
                    }
                },
            )
            if (unit.isNotEmpty()) {
                Text(unit, style = FcType.bodyS, color = c.textSecondary, maxLines = 1)
            }
        }
        when {
            error != null -> Text(error, style = FcType.bodyS, color = c.danger)
            helper != null -> Text(helper, style = FcType.bodyS, color = c.textSecondary)
        }
    }
}
