package com.fleetcontrol.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.components.composesupport.config.withComposeSupport
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Проверяет основной сценарий: перейти к грузу, добавить паллеты и открыть результат. */
@RunWith(AndroidJUnit4::class)
class HomeCargoFlowTest : TestCase(
    kaspressoBuilder = Kaspresso.Builder.withComposeSupport()
) {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun addDefaultPalletsAndOpenPlacementResult() = run {
        val activity = composeRule.activity
        val machineTitle = activity.getString(R.string.fc_home_machine_title)
        val nextCargo = activity.getString(R.string.fc_home_next_cargo)
        val cargoStep = activity.getString(R.string.fc_home_step_cargo)
        val palletTypeTitle = activity.getString(R.string.fc_cargo_type_title)
        val addPallets = activity.getString(R.string.fc_cargo_add_n, 10)
        val toResult = activity.getString(R.string.fc_cargo_to_result)
        val resultCargoTitle = activity.getString(R.string.fc_result_cargo_title)
        val addedCargoTitle = activity.getString(
            R.string.fc_cargo_title,
            activity.getString(R.string.fc_pallet_euro),
            10,
        )

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText(machineTitle).fetchSemanticsNodes().isNotEmpty()
        }

        step("Переходим от выбора машины к грузу") {
            composeRule.onNodeWithText(machineTitle).assertIsDisplayed()
            composeRule.onNodeWithText(nextCargo).performClick()
            composeRule.onNodeWithText(palletTypeTitle).assertIsDisplayed()
        }

        step("Добавляем 10 европаллет с параметрами по умолчанию") {
            composeRule.onNodeWithText(cargoStep).assertIsDisplayed()
            composeRule.onNodeWithText(addPallets).performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithText(
                    activity.getString(R.string.fc_cargo_added_confirmation, 10)
                ).fetchSemanticsNodes().isNotEmpty()
            }
        }

        step("Открываем результат размещения") {
            composeRule.onNodeWithText(toResult).performClick()
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithText(resultCargoTitle).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(resultCargoTitle).assertIsDisplayed()
            composeRule.onNodeWithText(addedCargoTitle).assertIsDisplayed()
        }
    }
}
