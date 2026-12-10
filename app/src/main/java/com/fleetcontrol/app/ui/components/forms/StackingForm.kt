package com.fleetcontrol.app.ui.components.forms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.ui.common.FieldIssue
import com.fleetcontrol.app.ui.common.PalletRules
import com.fleetcontrol.app.ui.common.asString
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.visible
import com.fleetcontrol.app.ui.components.NumberField
import kotlin.math.floor

class StackingFormState(initial: StackingRule? = null, initialOnTop: Boolean = false) {
    var stackable by mutableStateOf(initial != null)
    var topLoad by mutableStateOf(initial?.let { formatKg(it.maxLoadOnTopKg) } ?: "1000")
    var maxTiers by mutableStateOf(initial?.maxTiers?.toString() ?: "3")
    var canBeOnTop by mutableStateOf(initialOnTop)
    var submitted by mutableStateOf(false)

    fun load(rule: StackingRule?, onTop: Boolean) {
        stackable = rule != null
        if (rule != null) {
            topLoad = formatKg(rule.maxLoadOnTopKg)
            maxTiers = rule.maxTiers.toString()
        }
        canBeOnTop = onTop
    }

    fun reset() {
        stackable = false
        topLoad = "1000"
        maxTiers = "3"
        canBeOnTop = false
        submitted = false
    }

    fun topLoadIssue(rules: PalletRules): FieldIssue? = if (stackable) rules.weight.check(topLoad) else null

    fun tiersIssue(rules: PalletRules): FieldIssue? = if (stackable) rules.tiers.check(maxTiers) else null

    fun isValid(rules: PalletRules): Boolean {
        submitted = true
        return topLoadIssue(rules) == null && tiersIssue(rules) == null
    }

    fun buildRule(): StackingRule? {
        if (!stackable) return null
        return StackingRule(topLoad.toDoubleLoose() ?: error("invalid number"), maxTiers.trim().toInt())
    }

    fun buildCanBeOnTop(): Boolean = !stackable && canBeOnTop
}

@Composable
fun StackingFields(state: StackingFormState, weightKg: Double?, rules: PalletRules) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.fc_stack_switch), Modifier.weight(1f))
            Switch(checked = state.stackable, onCheckedChange = { state.stackable = it })
        }

        if (state.stackable) {
            Text(stringResource(R.string.fc_stack_hint), style = MaterialTheme.typography.bodySmall)
            val topLoadError = state.topLoadIssue(rules).visible(state.submitted)?.asString()
            val tiersError = state.tiersIssue(rules).visible(state.submitted)?.asString()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    stringResource(R.string.fc_stack_top_load), state.topLoad, { state.topLoad = it },
                    Modifier.weight(1f), KeyboardType.Decimal, topLoadError,
                )
                NumberField(
                    stringResource(R.string.fc_stack_tiers), state.maxTiers, { state.maxTiers = it },
                    Modifier.weight(1f), KeyboardType.Number, tiersError, integerOnly = true,
                )
            }
            val top = state.topLoad.toDoubleLoose()
            val tiers = state.maxTiers.trim().toIntOrNull()
            if (topLoadError == null && tiersError == null && weightKg != null && top != null && top > 0 && tiers != null && tiers >= 2) {
                val byWeight = if (weightKg > 0) 1 + floor(top / weightKg).toInt() else tiers
                val effective = minOf(tiers, byWeight)
                Text(
                    if (effective >= 2) stringResource(R.string.fc_stack_effective, effective)
                    else stringResource(R.string.fc_stack_effective_none),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.fc_stack_on_top_switch), Modifier.weight(1f))
                Switch(checked = state.canBeOnTop, onCheckedChange = { state.canBeOnTop = it })
            }
            if (state.canBeOnTop) {
                Text(stringResource(R.string.fc_stack_on_top_hint), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
