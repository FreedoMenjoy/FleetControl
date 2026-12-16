package com.fleetcontrol.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kaspersky.components.composesupport.config.withComposeSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Проверяет, что количество паллет ниже допустимого минимума не добавляется. */
@RunWith(AndroidJUnit4::class)
class HomeCargoInvalidQuantityTest : TestCase(
    kaspressoBuilder = Kaspresso.Builder.withComposeSupport()
) {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun zeroPalletQuantityIsRejected() = run {
        val activity = composeRule.activity
        val nextCargo = activity.getString(R.string.fc_home_next_cargo)
        val quantityLabel = activity.getString(R.string.fc_cargo_qty)
        val addButton = activity.getString(R.string.fc_cargo_add)
        val minimumError = activity.getString(R.string.fc_err_min_count, 1)
        val addedNotice = activity.getString(R.string.fc_cargo_added_confirmation, 0)

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText(
                activity.getString(R.string.fc_nav_home)
            ).fetchSemanticsNodes().isNotEmpty()
        }

        step("Открываем шаг добавления груза") {
            composeRule.onNodeWithText(nextCargo).performClick()
            composeRule.onNodeWithText(quantityLabel).assertIsDisplayed()
        }

        step("Вводим недопустимое количество — ноль") {
            // Значение количества — BasicTextField внутри FcStepper.
            composeRule.onNodeWithText("10").performTextClearance()
            composeRule.onNodeWithText("").performTextInput("0")
            composeRule.onNodeWithText(minimumError).assertIsDisplayed()
        }

        step("Пытаемся добавить груз") {
            composeRule.onNodeWithText(addButton).performClick()
            composeRule.onNodeWithText(minimumError).assertIsDisplayed()
            assert(
                composeRule.onAllNodesWithText(addedNotice)
                    .fetchSemanticsNodes().isEmpty()
            ) { "Груз с нулевым количеством не должен добавляться" }
        }
    }
}
