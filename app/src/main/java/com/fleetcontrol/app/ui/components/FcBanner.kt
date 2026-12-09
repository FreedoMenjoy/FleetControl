package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

enum class FcBannerType { Info, Error, Warning }

@Composable
fun FcBanner(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    type: FcBannerType = FcBannerType.Info,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val c = FcTheme.colors
    val container = when (type) {
        FcBannerType.Error -> c.dangerContainer
        FcBannerType.Warning -> c.warningContainer
        FcBannerType.Info -> c.primaryContainer
    }
    val accent = when (type) {
        FcBannerType.Error -> c.danger
        FcBannerType.Warning -> c.warning
        FcBannerType.Info -> c.onPrimaryContainer
    }
    Row(
        modifier
            .fillMaxWidth()
            .clip(FcShapes.md)
            .background(container)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            if (type == FcBannerType.Info) FcIcons.Info else FcIcons.Alert,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = FcType.labelM, color = accent)
            Text(body, style = FcType.bodyS, color = c.textPrimary)
            if (action != null && onAction != null) {
                Text(
                    action,
                    style = FcType.labelM,
                    color = accent,
                    modifier = Modifier.clickable(role = Role.Button, onClick = onAction),
                )
            }
        }
    }
}
