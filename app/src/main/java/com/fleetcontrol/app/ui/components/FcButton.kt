package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

enum class FcButtonStyle { Primary, Tonal, Outline, Ghost, Danger }

@Composable
fun FcButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: FcButtonStyle = FcButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp),
    wrapText: Boolean = false,
) {
    val c = FcTheme.colors
    val container: Color
    val content: Color
    var border: BorderStroke? = null
    when (style) {
        FcButtonStyle.Primary -> { container = c.primary; content = c.onPrimary }
        FcButtonStyle.Tonal -> { container = c.primaryContainer; content = c.onPrimaryContainer }
        FcButtonStyle.Outline -> {
            container = Color.Transparent; content = c.textPrimary
            border = BorderStroke(1.5.dp, c.borderDefault)
        }
        FcButtonStyle.Ghost -> { container = Color.Transparent; content = c.primary }
        FcButtonStyle.Danger -> { container = c.dangerContainer; content = c.danger }
    }
    val colors = ButtonDefaults.buttonColors(
        containerColor = container,
        contentColor = content,
        disabledContainerColor = container,
        disabledContentColor = content,
    )
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .then(if (wrapText) Modifier.heightIn(min = 48.dp) else Modifier.height(48.dp))
            .defaultMinSize(minWidth = 48.dp)
            .alpha(if (enabled) 1f else 0.38f),
        shape = FcShapes.md,
        colors = colors,
        border = border,
        elevation = null,
        contentPadding = contentPadding,
    ) {
        Row(
            if (wrapText) Modifier.fillMaxWidth() else Modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = content,
                )
            }
            if (icon != null && !loading) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            Text(
                text,
                style = FcType.labelM,
                maxLines = if (wrapText) 2 else 1,
                textAlign = TextAlign.Center,
                overflow = if (wrapText) TextOverflow.Clip else TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = wrapText),
            )
        }
    }
}
