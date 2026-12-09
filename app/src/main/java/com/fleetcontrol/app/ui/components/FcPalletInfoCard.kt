package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType

@Composable
fun FcPalletInfoCard(
    color: Color,
    title: String,
    meta: String,
    tier: Int,
    distanceText: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = FcTheme.colors
    val shadowColor = Color(0xFF050F26)
    val closeDescription = stringResource(R.string.fc_sheet_close)
    Row(
        modifier
            .fillMaxWidth()
            .shadow(10.dp, FcShapes.lg, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(FcShapes.lg)
            .background(c.bgSurface)
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .width(6.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(color),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = FcType.titleS, color = c.textPrimary)
            Text(meta, style = FcType.bodyS, color = c.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Fact(FcIcons.Layers, stringResource(R.string.fc_pallet_info_tier, tier))
                Fact(FcIcons.Ruler, stringResource(R.string.fc_pallet_info_dist, distanceText))
            }
        }
        Box(
            Modifier
                .size(44.dp)
                .clip(FcShapes.md)
                .clickable(role = Role.Button, onClick = onClose)
                .semantics { contentDescription = closeDescription },
            contentAlignment = Alignment.Center,
        ) {
            Icon(FcIcons.Close, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun Fact(icon: ImageVector, text: String) {
    val c = FcTheme.colors
    Row(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(c.bgRaised)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(14.dp))
        Text(text, style = FcType.labelS, color = c.textPrimary, maxLines = 1)
    }
}
