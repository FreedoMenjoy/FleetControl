package com.fleetcontrol.app.ui.screens.home.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.CargoItem
import com.fleetcontrol.app.domain.model.Pallet
import com.fleetcontrol.app.domain.model.PalletTemplate
import com.fleetcontrol.app.domain.model.PalletType
import com.fleetcontrol.app.domain.model.PalletLimits
import com.fleetcontrol.app.domain.model.StackingRule
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.optionalNonNegativeDouble
import com.fleetcontrol.app.ui.common.optionalPositiveInt
import com.fleetcontrol.app.ui.common.requireNonNegativeDouble
import com.fleetcontrol.app.ui.common.requirePositiveInt
import com.fleetcontrol.app.ui.common.toDoubleLoose
import com.fleetcontrol.app.ui.common.FormError
import com.fleetcontrol.app.ui.common.PalletRules
import java.util.Locale
import com.fleetcontrol.app.ui.common.uiText
import com.fleetcontrol.app.ui.components.forms.StackingFormState

class PalletTemplateDraft(
    val lengthMm: Int,
    val widthMm: Int,
    val heightMm: Int?,
    val weightKg: Double?,
    val stacking: StackingRule?,
    val canBePlacedOnTop: Boolean,
)

@Stable
class CargoFormState {
    var type by mutableStateOf(PalletType.EURO)
    var length by mutableStateOf("1000")
    var width by mutableStateOf("600")
    var height by mutableStateOf("1500")
    var weight by mutableStateOf("500")
    var quantity by mutableStateOf("10")
    var submitted by mutableStateOf(false)
    val stacking = StackingFormState()

    fun selectType(next: PalletType) {
        if (type != next) {
            type = next
            submitted = false
            stacking.reset()
        }
    }

    fun loadTemplate(t: PalletTemplate) {
        length = t.lengthMm.toString()
        width = t.widthMm.toString()
        t.heightMm?.let { height = it.toString() }
        t.weightKg?.let { weight = formatKg(it) }
        stacking.load(t.stacking, t.canBePlacedOnTop)
    }

    fun isValid(): Boolean {
        submitted = true
        stacking.submitted = true
        val lengthValue = length.trim().toIntOrNull()
        val widthValue = width.trim().toIntOrNull()
        val heightValue = height.trim().toIntOrNull()
        val weightValue = weight.toDoubleLoose()
        val quantityValue = quantity.trim().toIntOrNull()
        val dimensionsValid = type != PalletType.CUSTOM || (
            lengthValue != null && lengthValue in PalletLimits.MIN_SIDE_MM..PalletLimits.MAX_LENGTH_MM &&
                widthValue != null && widthValue in PalletLimits.MIN_SIDE_MM..PalletLimits.MAX_WIDTH_MM
            )
        val stackingValid = stacking.isValid(PalletRules(Locale.getDefault()))
        return dimensionsValid && heightValue != null && heightValue in PalletLimits.MIN_HEIGHT_MM..PalletLimits.MAX_HEIGHT_MM &&
            weightValue != null && weightValue in PalletLimits.MIN_WEIGHT_KG..PalletLimits.MAX_WEIGHT_KG &&
            quantityValue != null && quantityValue in PalletLimits.MIN_QUANTITY..PalletLimits.MAX_QUANTITY && stackingValid
    }

    fun buildItem(): CargoItem {
        if (!isValid()) throw FormError(uiText(R.string.fc_err_check_values))
        val pallet = if (type == PalletType.CUSTOM) {
            Pallet(
                PalletType.CUSTOM,
                length.requirePositiveInt(R.string.fc_err_pallet_length),
                width.requirePositiveInt(R.string.fc_err_pallet_width),
            )
        } else Pallet.standard(type)
        val item = CargoItem(
            pallet = pallet,
            quantity = quantity.requirePositiveInt(R.string.fc_err_quantity),
            heightMm = height.requirePositiveInt(R.string.fc_err_pallet_height),
            weightKg = weight.requireNonNegativeDouble(R.string.fc_err_weight),
            stacking = stacking.buildRule(),
            canBePlacedOnTop = stacking.buildCanBeOnTop(),
        )

        if (!PalletLimits.isValid(item)) throw FormError(uiText(R.string.fc_err_check_values))
        return item
    }

    fun buildTemplateDraft(): PalletTemplateDraft {
        submitted = true
        stacking.submitted = true
        val draft = PalletTemplateDraft(
            lengthMm = length.requirePositiveInt(R.string.fc_err_pallet_length),
            widthMm = width.requirePositiveInt(R.string.fc_err_pallet_width),
            heightMm = height.optionalPositiveInt(R.string.fc_err_pallet_height),
            weightKg = weight.optionalNonNegativeDouble(R.string.fc_err_weight),
            stacking = stacking.buildRule(),
            canBePlacedOnTop = stacking.buildCanBeOnTop(),
        )
        if (!PalletLimits.isValidSize(draft.lengthMm, draft.widthMm) ||
            (draft.heightMm != null && draft.heightMm !in PalletLimits.MIN_HEIGHT_MM..PalletLimits.MAX_HEIGHT_MM) ||
            (draft.weightKg != null && draft.weightKg !in PalletLimits.MIN_WEIGHT_KG..PalletLimits.MAX_WEIGHT_KG) ||
            !stacking.isValid(PalletRules(Locale.getDefault()))
        ) throw FormError(uiText(R.string.fc_err_check_values))
        return draft
    }
}
