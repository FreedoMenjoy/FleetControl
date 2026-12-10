package com.fleetcontrol.app.ui.screens.saved

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.ui.AppViewModelProvider
import com.fleetcontrol.app.ui.common.LocalAppLocale
import com.fleetcontrol.app.ui.common.formatDecimal1
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatMetersMin1
import com.fleetcontrol.app.ui.common.formatThousands
import com.fleetcontrol.app.ui.common.fullLabelRes
import com.fleetcontrol.app.ui.common.ExportFormat
import com.fleetcontrol.app.ui.common.rememberOrderExporter
import com.fleetcontrol.app.ui.common.rememberOrderFilePicker
import com.fleetcontrol.app.ui.common.truckDisplayName
import com.fleetcontrol.app.ui.components.FcAccordionCard
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcEmptyState
import com.fleetcontrol.app.ui.components.FcIconButton
import com.fleetcontrol.app.ui.components.FcKeyValueRow
import com.fleetcontrol.app.ui.components.FcKeyValueRowWrap
import com.fleetcontrol.app.ui.components.FcNameSheet
import com.fleetcontrol.app.ui.components.FcTopBar
import com.fleetcontrol.app.ui.components.SideNotice
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.screens.home.components.ExportSheet
import com.fleetcontrol.app.ui.theme.FcShapes
import com.fleetcontrol.app.ui.theme.FcTheme
import com.fleetcontrol.app.ui.theme.FcType
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun SavedScreen(
    onOpenOrder: (SavedOrder) -> Unit,
    viewModel: SavedViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val orders by viewModel.orders.collectAsState()
    val notice by viewModel.notice.collectAsState()
    val exporter = rememberOrderExporter { viewModel.showNotice(it) }
    val pickFile = rememberOrderFilePicker { viewModel.importText(it) }
    val ctx = LocalContext.current
    val locale = LocalAppLocale.current
    val c = FcTheme.colors

    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    var renameTarget by remember { mutableStateOf<SavedOrder?>(null) }
    var exportTarget by remember { mutableStateOf<SavedOrder?>(null) }

    val dateFormat = remember(locale) { SimpleDateFormat("d MMMM", locale) }
    fun palletsText(count: Int): String = ctx.resources.getQuantityString(R.plurals.fc_pallets_count, count, count)
    fun subtitle(o: SavedOrder): String = ctx.getString(
        R.string.fc_orders_sub,
        dateFormat.format(Date(o.createdAt)),
        palletsText(o.totalPallets),
        ctx.getString(R.string.fc_unit_kg, formatThousands(o.totalWeightKg, locale)),
    )

    Box(Modifier.fillMaxSize()) {
        SideNotice(notice = notice, onDismiss = viewModel::clearNotice)
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FcTopBar(
                title = stringResource(R.string.fc_nav_orders),
                action = if (orders.isNotEmpty()) {
                    {
                        FcIconButton(
                            icon = FcIcons.Import,
                            contentDescription = stringResource(R.string.fc_saved_import),
                            onClick = pickFile,
                        )
                    }
                } else null,
            )

            if (orders.isEmpty()) {
                Spacer(Modifier.height(120.dp))
                FcEmptyState(
                    icon = FcIcons.Orders,
                    title = stringResource(R.string.fc_orders_empty_title),
                    text = stringResource(R.string.fc_orders_empty_text),
                    actionText = stringResource(R.string.fc_orders_import_json),
                    onAction = pickFile,
                    actionIcon = FcIcons.Import,
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(orders, key = { it.id }) { order ->
                        val truck = order.truck
                        FcAccordionCard(
                            icon = FcIcons.Orders,
                            title = order.name,
                            subtitle = subtitle(order),
                            expanded = expandedId == order.id,
                            onToggle = { expandedId = if (expandedId == order.id) null else order.id },
                            extraAction = {
                                val renameDescription = stringResource(R.string.fc_orders_rename)
                                Box(
                                    Modifier
                                        .size(44.dp)
                                        .clip(FcShapes.md)
                                        .clickable(role = Role.Button) { renameTarget = order }
                                        .semantics { contentDescription = renameDescription },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(FcIcons.Edit, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(22.dp))
                                }
                            },
                            params = {
                                SectionLabel(stringResource(R.string.fc_orders_sec_truck))
                                FcKeyValueRow(
                                    stringResource(R.string.fc_orders_machine),
                                    truckDisplayName(ctx, truck.name),
                                )
                                FcKeyValueRow(
                                    stringResource(R.string.fc_orders_dims),
                                    stringResource(
                                        R.string.fc_orders_dims_value,
                                        formatMetersMin1(truck.lengthMm, locale),
                                        formatMetersMin1(truck.widthMm, locale),
                                        formatMetersMin1(truck.heightMm, locale),
                                    ),
                                )
                                FcKeyValueRow(
                                    stringResource(R.string.fc_kv_payload),
                                    stringResource(R.string.fc_unit_kg, formatThousands(truck.maxLoadKg, locale)),
                                )
                                FcKeyValueRow(
                                    stringResource(R.string.fc_kv_volume),
                                    stringResource(R.string.fc_unit_m3, formatDecimal1(truck.volumeM3, locale)),
                                )

                                SectionLabel(stringResource(R.string.fc_orders_sec_cargo), topPadding = 12.dp)
                                order.cargo.forEach { item ->
                                    FcKeyValueRowWrap(
                                        ctx.getString(item.pallet.type.fullLabelRes()),
                                        ctx.getString(
                                            R.string.fc_orders_cargo_value,
                                            item.quantity, item.pallet.lengthMm, item.pallet.widthMm, item.heightMm,
                                            formatKg(item.weightKg),
                                        ),
                                    )
                                }

                                SectionLabel(stringResource(R.string.fc_orders_sec_total), topPadding = 12.dp)
                                FcKeyValueRow(
                                    stringResource(R.string.fc_orders_pallets_lbl),
                                    stringResource(R.string.fc_orders_pcs, order.totalPallets),
                                )
                                FcKeyValueRow(
                                    stringResource(R.string.fc_orders_weight_lbl),
                                    stringResource(R.string.fc_unit_kg, formatThousands(order.totalWeightKg, locale)),
                                )
                            },
                            actions = {
                                val deleteDescription = stringResource(R.string.fc_saved_delete)
                                Box(
                                    Modifier
                                        .size(44.dp)
                                        .clip(FcShapes.md)
                                        .border(BorderStroke(1.dp, c.borderDefault), FcShapes.md)
                                        .clickable(role = Role.Button) { viewModel.delete(order.id) }
                                        .semantics { contentDescription = deleteDescription },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(FcIcons.Trash, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(22.dp))
                                }
                                FcButton(
                                    text = stringResource(R.string.fc_export),
                                    onClick = { exportTarget = order },
                                    style = FcButtonStyle.Tonal,
                                    icon = FcIcons.Export,
                                    modifier = Modifier.weight(1f),
                                    wrapText = true,
                                )
                                FcButton(
                                    text = stringResource(R.string.fc_orders_open),
                                    onClick = { onOpenOrder(order) },
                                    modifier = Modifier.weight(1f),
                                )
                            },
                        )
                    }
                }
            }
        }

    }

    renameTarget?.let { order ->
        FcNameSheet(
            title = stringResource(R.string.fc_orders_rename_title),
            label = stringResource(R.string.fc_sheet_order_name),
            initial = order.name,
            onSave = { viewModel.rename(order.id, it); renameTarget = null },
            onDismiss = { renameTarget = null },
        )
    }

    exportTarget?.let { order ->
        val truck = order.truck
        val truckName = truck.name?.takeIf { it.isNotBlank() }?.let { truckDisplayName(ctx, it) + ", " }.orEmpty()
        ExportSheet(
            title = order.name,
            subtitle = truckName + ctx.getString(
                R.string.fc_tpl_truck_sub,
                formatMetersMin1(truck.lengthMm, locale), formatMetersMin1(truck.widthMm, locale),
                formatMetersMin1(truck.heightMm, locale), formatThousands(truck.maxLoadKg, locale),
            ),
            onSave = { format -> if (format == 0) exporter.save(order, ExportFormat.PDF) else exporter.save(order, ExportFormat.JSON) },
            onShare = { format -> if (format == 0) exporter.share(order, ExportFormat.PDF) else exporter.share(order, ExportFormat.JSON) },
            onDismiss = { exportTarget = null },
        )
    }
}

@Composable
private fun SectionLabel(text: String, topPadding: Dp = 0.dp) {
    Text(
        text.uppercase(),
        style = FcType.overline,
        color = FcTheme.colors.textSecondary,
        modifier = Modifier.padding(top = topPadding, bottom = 6.dp),
    )
}
