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
import com.fleetcontrol.app.ui.common.FormError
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
    val stacking = StackingFormState()

    fun loadTemplate(t: PalletTemplate) {
        length = t.lengthMm.toString()
        width = t.widthMm.toString()
        t.heightMm?.let { height = it.toString() }
        t.weightKg?.let { weight = formatKg(it) }
        stacking.load(t.stacking, t.canBePlacedOnTop)
    }

    fun buildItem(): CargoItem {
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

    fun buildTemplateDraft(): PalletTemplateDraft = PalletTemplateDraft(
        lengthMm = length.requirePositiveInt(R.string.fc_err_pallet_length),
        widthMm = width.requirePositiveInt(R.string.fc_err_pallet_width),
        heightMm = height.optionalPositiveInt(R.string.fc_err_pallet_height),
        weightKg = weight.optionalNonNegativeDouble(R.string.fc_err_weight),
        stacking = stacking.buildRule(),
        canBePlacedOnTop = stacking.buildCanBeOnTop(),
    )
}
