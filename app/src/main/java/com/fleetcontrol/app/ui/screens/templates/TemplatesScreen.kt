package com.fleetcontrol.app.ui.screens.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.TruckTemplate
import com.fleetcontrol.app.ui.AppViewModelProvider
import com.fleetcontrol.app.ui.common.appLocale
import com.fleetcontrol.app.ui.common.formatDecimal1
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.formatMetersMin1
import com.fleetcontrol.app.ui.common.formatThousands
import com.fleetcontrol.app.ui.components.FcAccordionCard
import com.fleetcontrol.app.ui.components.FcButtonStyle
import com.fleetcontrol.app.ui.components.FcButton
import com.fleetcontrol.app.ui.components.FcConfirmDialog
import com.fleetcontrol.app.ui.components.FcEmptyState
import com.fleetcontrol.app.ui.components.FcIconButton
import com.fleetcontrol.app.ui.components.FcKeyValueRow
import com.fleetcontrol.app.ui.components.FcKeyValueRowWrap
import com.fleetcontrol.app.ui.components.FcSegmented
import com.fleetcontrol.app.ui.components.FcTopBar
import com.fleetcontrol.app.ui.components.SideNotice
import com.fleetcontrol.app.ui.icons.FcIcons
import com.fleetcontrol.app.ui.theme.FcType

private class PalletEditor(val template: PalletTemplate?)
private class TruckEditor(val template: TruckTemplate?)

private sealed interface DeleteTarget {
    val name: String
    class Pallet(val template: PalletTemplate) : DeleteTarget { override val name get() = template.name }
    class Truck(val template: TruckTemplate) : DeleteTarget { override val name get() = template.name }
}

@Composable
fun TemplatesScreen(viewModel: TemplatesViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val pallets by viewModel.palletTemplates.collectAsState()
    val trucks by viewModel.truckTemplates.collectAsState()
    val notice by viewModel.notice.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var palletEditor by remember { mutableStateOf<PalletEditor?>(null) }
    var truckEditor by remember { mutableStateOf<TruckEditor?>(null) }
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    val prefix = stringResource(R.string.fc_default_template_prefix)
    val ctx = LocalContext.current
    val locale = ctx.appLocale()

    val isEmpty = if (tab == 0) pallets.isEmpty() else trucks.isEmpty()
    val addAction = { if (tab == 0) palletEditor = PalletEditor(null) else truckEditor = TruckEditor(null) }

    SideNotice(notice = notice, onDismiss = viewModel::clearNotice)

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FcTopBar(
            title = stringResource(R.string.fc_nav_templates),
            action = if (isEmpty) null else {
                {
                    FcIconButton(
                        icon = FcIcons.Plus,
                        contentDescription = stringResource(R.string.fc_tpl_add),
                        onClick = addAction,
                    )
                }
            },
        )
        FcSegmented(
            options = listOf(
                stringResource(R.string.fc_tpl_seg_pallets),
                stringResource(R.string.fc_tpl_seg_trucks),
            ),
            selectedIndex = tab,
            onSelect = { tab = it },
        )

        if (isEmpty) {
            Spacer(Modifier.height(80.dp))
            if (tab == 0) {
                FcEmptyState(
                    icon = FcIcons.Pallet,
                    title = stringResource(R.string.fc_tpl_empty_pallets_title),
                    text = stringResource(R.string.fc_tpl_empty_pallets_text),
                    actionText = stringResource(R.string.fc_tpl_add),
                    onAction = addAction,
                )
            } else {
                FcEmptyState(
                    icon = FcIcons.Truck,
                    title = stringResource(R.string.fc_tpl_empty_trucks_title),
                    text = stringResource(R.string.fc_tpl_empty_trucks_text),
                    actionText = stringResource(R.string.fc_tpl_add),
                    onAction = addAction,
                )
            }
        } else if (tab == 0) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(pallets, key = { it.id }) { t ->
                    val dims = stringResource(R.string.fc_tpl_dims_mm, t.lengthMm, t.widthMm)
                    val subtitle = if (t.heightMm != null && t.weightKg != null) {
                        stringResource(
                            R.string.fc_cargo_details,
                            t.lengthMm,
                            t.widthMm,
                            t.heightMm,
                            formatKg(t.weightKg),
                        )
                    } else {
                        t.weightKg?.let {
                            stringResource(
                                R.string.fc_tpl_sub_join, dims,
                                stringResource(R.string.fc_unit_kg, formatThousands(it, locale)),
                            )
                        } ?: dims
                    }
                    FcAccordionCard(
                        icon = FcIcons.Pallet,
                        title = t.name,
                        subtitle = subtitle,
                        expanded = expandedId == t.id,
                        onToggle = { expandedId = if (expandedId == t.id) null else t.id },
                        params = {
                            FcKeyValueRow(stringResource(R.string.fc_kv_length), stringResource(R.string.fc_unit_mm, t.lengthMm.toString()))
                            FcKeyValueRow(stringResource(R.string.fc_kv_width), stringResource(R.string.fc_unit_mm, t.widthMm.toString()))
                            t.heightMm?.let {
                                FcKeyValueRow(stringResource(R.string.fc_kv_height), stringResource(R.string.fc_unit_mm, it.toString()))
                            }
                            t.weightKg?.let {
                                FcKeyValueRow(stringResource(R.string.fc_kv_weight), stringResource(R.string.fc_unit_kg, formatKg(it)))
                            }
                            FcKeyValueRowWrap(stringResource(R.string.fc_kv_stacking), stackingText(t))
                        },
                        actions = {
                            FcButton(
                                text = stringResource(R.string.fc_delete),
                                onClick = { deleteTarget = DeleteTarget.Pallet(t) },
                                style = FcButtonStyle.Ghost,
                                icon = FcIcons.Trash,
                                modifier = Modifier.weight(1f),
                            )
                            FcButton(
                                text = stringResource(R.string.fc_tpl_edit),
                                onClick = { palletEditor = PalletEditor(t) },
                                style = FcButtonStyle.Tonal,
                                icon = FcIcons.Edit,
                                modifier = Modifier.weight(1f),
                            )
                        },
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(trucks, key = { it.id }) { t ->
                    val length = formatMetersMin1(t.lengthMm, locale)
                    val width = formatMetersMin1(t.widthMm, locale)
                    val height = formatMetersMin1(t.heightMm, locale)
                    val payload = formatThousands(t.maxLoadKg, locale)
                    FcAccordionCard(
                        icon = FcIcons.Truck,
                        title = t.name,
                        subtitle = stringResource(R.string.fc_tpl_truck_sub, length, width, height, payload),
                        expanded = expandedId == t.id,
                        onToggle = { expandedId = if (expandedId == t.id) null else t.id },
                        params = {
                            FcKeyValueRow(stringResource(R.string.fc_kv_length), stringResource(R.string.fc_unit_m, length))
                            FcKeyValueRow(stringResource(R.string.fc_kv_width), stringResource(R.string.fc_unit_m, width))
                            FcKeyValueRow(stringResource(R.string.fc_kv_height), stringResource(R.string.fc_unit_m, height))
                            FcKeyValueRow(stringResource(R.string.fc_kv_payload), stringResource(R.string.fc_unit_kg, payload))
                            FcKeyValueRow(
                                stringResource(R.string.fc_kv_volume),
                                stringResource(R.string.fc_unit_m3, formatDecimal1(t.toTruck().volumeM3, locale)),
                            )
                        },
                        actions = {
                            FcButton(
                                text = stringResource(R.string.fc_delete),
                                onClick = { deleteTarget = DeleteTarget.Truck(t) },
                                style = FcButtonStyle.Ghost,
                                icon = FcIcons.Trash,
                                modifier = Modifier.weight(1f),
                            )
                            FcButton(
                                text = stringResource(R.string.fc_tpl_edit),
                                onClick = { truckEditor = TruckEditor(t) },
                                style = FcButtonStyle.Tonal,
                                icon = FcIcons.Edit,
                                modifier = Modifier.weight(1f),
                            )
                        },
                    )
                }
            }
        }
    }

    deleteTarget?.let { target ->
        FcConfirmDialog(
            title = stringResource(R.string.fc_tpl_delete_title),
            body = stringResource(R.string.fc_tpl_delete_body, target.name),
            cancelText = stringResource(R.string.fc_cancel),
            confirmText = stringResource(R.string.fc_delete),
            onCancel = { deleteTarget = null },
            onConfirm = {
                when (target) {
                    is DeleteTarget.Pallet -> viewModel.deletePalletTemplate(target.template.id)
                    is DeleteTarget.Truck -> viewModel.deleteTruckTemplate(target.template.id)
                }
                deleteTarget = null
            },
        )
    }

    palletEditor?.let { editor ->
        PalletTemplateSheet(
            initial = editor.template,
            onSave = { name, l, w, h, wt, st, top ->
                viewModel.savePalletTemplate(editor.template?.id, name, l, w, h, wt, st, top, prefix)
                palletEditor = null
            },
            onDismiss = { palletEditor = null },
        )
    }
    truckEditor?.let { editor ->
        TruckTemplateSheet(
            initial = editor.template,
            onSave = { name, truck ->
                viewModel.saveTruckTemplate(editor.template?.id, name, truck, prefix)
                truckEditor = null
            },
            onDismiss = { truckEditor = null },
        )
    }
}

@Composable
private fun stackingText(t: PalletTemplate): String = when {
    t.stacking != null -> stringResource(
        R.string.fc_stack_yes, t.stacking.maxTiers, formatKg(t.stacking.maxLoadOnTopKg),
    )
    t.canBePlacedOnTop -> stringResource(R.string.fc_stack_on_top)
    else -> stringResource(R.string.fc_stack_no)
}
