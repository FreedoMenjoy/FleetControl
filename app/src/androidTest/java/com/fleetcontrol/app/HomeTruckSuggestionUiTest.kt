package com.fleetcontrol.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kaspersky.components.composesupport.config.withComposeSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-сценарий: выбранная Газель не вмещает весь груз,
 * приложение показывает предупреждение и предлагает подходящую машину.
 */
@RunWith(AndroidJUnit4::class)
class HomeTruckSuggestionUiTest : TestCase(
    kaspressoBuilder = Kaspresso.Builder.withComposeSupport()
) {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun tooSmallTruckShowsSuggestionAndApplyingItReturnsToResult() = run {
        val activity = composeRule.activity

        val home = activity.getString(R.string.fc_nav_home)
        val truckStep = activity.getString(R.string.fc_home_step_truck)
        val gazelle = activity.getString(R.string.fc_preset_gazelle)
        val nextCargo = activity.getString(R.string.fc_home_next_cargo)
        val addTenPallets = activity.getString(R.string.fc_cargo_add_n, 10)
        val toResult = activity.getString(R.string.fc_cargo_to_result)
        val suggestTruck = activity.getString(R.string.fc_suggest_button)
        val suggestionTitle = activity.getString(R.string.fc_suggest_title)
        val suggestionIntro = activity.getString(R.string.fc_suggest_single_intro)
        val applySuggestion = activity.getString(R.string.fc_suggest_apply)
        val cargoTitle = activity.getString(R.string.fc_result_cargo_title)

        // Как и в MainNavigationTest, дожидаемся окончания splash screen.
        step("Дожидаемся главного экрана") {
            composeRule.waitUntil(timeoutMillis = 15_000) {
                composeRule.onAllNodesWithText(home).fetchSemanticsNodes().isNotEmpty() &&
                    composeRule.onAllNodesWithText(truckStep).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(truckStep).assertIsDisplayed()
        }

        step("Выбираем маленькую машину") {
            composeRule.waitUntil(timeoutMillis = 15_000) {
                composeRule.onAllNodesWithText(gazelle).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(gazelle).assertIsDisplayed()
            composeRule.onNodeWithText(gazelle).performClick()
            composeRule.onNodeWithText(nextCargo).performClick()
        }

        step("Добавляем 10 европаллет") {
            // В форме по умолчанию выбрана европаллета и указано количество 10.
            composeRule.onNodeWithText(addTenPallets).performClick()
            composeRule.onNodeWithText(toResult).assertIsDisplayed()
        }

        step("Проверяем предупреждение о недостаточной вместимости") {
            composeRule.onNodeWithText(toResult).performClick()
            composeRule.waitUntil(timeoutMillis = 15_000) {
                runCatching {
                    composeRule.onNodeWithText(
                        activity.getString(R.string.fc_banner_hint),
                        substring = true,
                    ).assertIsDisplayed()
                }.isSuccess
            }
            // На экране могут быть два одинаково подписанных элемента; проверяем первый видимый.
            composeRule.onAllNodesWithText(suggestTruck).get(0).assertIsDisplayed()
        }

        step("Открываем предложение подходящей машины") {
            composeRule.onAllNodesWithText(suggestTruck).get(0).performClick()
            composeRule.waitUntil(timeoutMillis = 15_000) {
                runCatching {
                    composeRule.onNodeWithText(suggestionTitle).assertIsDisplayed()
                }.isSuccess
            }
            composeRule.onNodeWithText(suggestionTitle).assertIsDisplayed()
            composeRule.onNodeWithText(suggestionIntro).assertIsDisplayed()
            composeRule.onNodeWithText(activity.getString(R.string.fc_sheet_suggest_fit))
                .assertIsDisplayed()
            composeRule.onNodeWithText(activity.getString(R.string.fc_kv_length)).assertIsDisplayed()
            composeRule.onNodeWithText(activity.getString(R.string.fc_kv_width)).assertIsDisplayed()
            composeRule.onNodeWithText(activity.getString(R.string.fc_kv_height)).assertIsDisplayed()
            composeRule.onNodeWithText(activity.getString(R.string.fc_sheet_suggest_note)).assertIsDisplayed()
            composeRule.onNodeWithText(applySuggestion).assertIsDisplayed()
        }

        step("Применяем предложенную машину и проверяем возврат к результату") {
            composeRule.onNodeWithText(applySuggestion).performClick()
            composeRule.onNodeWithText(cargoTitle).assertIsDisplayed()
        }
    }
}
