package com.fleetcontrol.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme

@Composable
fun FcCard(
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = FcShapes.lg,
        color = FcTheme.colors.bgSurface,
        border = BorderStroke(if (isError) 1.5.dp else 1.dp, if (isError) FcTheme.colors.danger else FcTheme.colors.borderSubtle),
    ) {
        Column(content = content)
    }
}
