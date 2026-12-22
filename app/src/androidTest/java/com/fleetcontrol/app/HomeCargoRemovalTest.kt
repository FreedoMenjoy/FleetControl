package com.fleetcontrol.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kaspersky.components.composesupport.config.withComposeSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Проверяет, что добавленный груз можно удалить из списка на экране результата. */
@RunWith(AndroidJUnit4::class)
class HomeCargoRemovalTest : TestCase(
    kaspressoBuilder = Kaspresso.Builder.withComposeSupport()
) {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun removeAddedCargoAndShowEmptyState() = run {
        val activity = composeRule.activity
        val machineTitle = activity.getString(R.string.fc_home_machine_title)
        val nextCargo = activity.getString(R.string.fc_home_next_cargo)
        val addPallets = activity.getString(R.string.fc_cargo_add_n, 10)
        val addedConfirmation = activity.getString(
            R.string.fc_cargo_added_confirmation, 10
        )
        val toResult = activity.getString(R.string.fc_cargo_to_result)
        val resultCargoTitle = activity.getString(R.string.fc_result_cargo_title)
        val emptyCargo = activity.getString(R.string.fc_cargo_empty)
        val deleteLabel = activity.getString(R.string.fc_delete)
        val addedCargoTitle = activity.getString(
            R.string.fc_cargo_title,
            activity.getString(R.string.fc_pallet_euro),
            10,
        )

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText(machineTitle).fetchSemanticsNodes().isNotEmpty()
        }

        step("Переходим к добавлению груза") {
            composeRule.onNodeWithText(nextCargo).performClick()
            composeRule.onNodeWithText(
                activity.getString(R.string.fc_cargo_type_title)
            ).assertIsDisplayed()
        }

        step("Добавляем 10 европаллет") {
            composeRule.onNodeWithText(addPallets).performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithText(addedConfirmation)
                    .fetchSemanticsNodes().isNotEmpty()
            }
        }

        step("Открываем экран результата и проверяем добавленный груз") {
            composeRule.onNodeWithText(toResult).performClick()
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithText(resultCargoTitle)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(addedCargoTitle).assertIsDisplayed()
        }

        step("Удаляем груз и проверяем пустой список") {
            composeRule.onNodeWithContentDescription(deleteLabel).performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithText(emptyCargo)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(emptyCargo).assertIsDisplayed()
        }
    }
}
