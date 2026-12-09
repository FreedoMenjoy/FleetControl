package com.fleetcontrol.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun FcAccordionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    extraAction: (@Composable () -> Unit)? = null,
    params: @Composable ColumnScope.() -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    val c = FcTheme.colors
    FcCard(modifier.fillMaxWidth()) {

        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = c.onPrimaryContainer, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = FcType.titleS, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = FcType.bodyS, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            extraAction?.invoke()
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                Icon(
                    if (expanded) FcIcons.ChevronUp else FcIcons.ChevronDown,
                    contentDescription = null,
                    tint = c.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.borderDefault))
                Column(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp), content = params)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
            }
        }
    }
}

@Composable
fun FcKeyValueRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(label, style = FcType.bodyM, color = FcTheme.colors.textSecondary, modifier = Modifier.weight(1f))
        Text(value, style = FcType.bodyMMedium, color = FcTheme.colors.textPrimary, textAlign = TextAlign.End)
    }
}

@Composable
fun FcKeyValueRowWrap(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(label, style = FcType.bodyM, color = FcTheme.colors.textSecondary, modifier = Modifier.weight(0.4f))
        Text(
            value,
            style = FcType.bodyMMedium,
            color = FcTheme.colors.textPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.6f),
        )
    }
}
