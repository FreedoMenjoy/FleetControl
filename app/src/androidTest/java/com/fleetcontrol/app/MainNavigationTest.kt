package com.fleetcontrol.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fleetcontrol.app.MainActivity
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import com.kaspersky.components.composesupport.config.withComposeSupport
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Проверяет переходы между основными разделами приложения. */
@RunWith(AndroidJUnit4::class)
class MainNavigationTest : TestCase(
    kaspressoBuilder = Kaspresso.Builder.withComposeSupport()
) {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationOpensAllMainScreens() = run {
        val activity = composeRule.activity
        val home = activity.getString(R.string.fc_nav_home)
        val templates = activity.getString(R.string.fc_nav_templates)
        val orders = activity.getString(R.string.fc_nav_orders)
        val settings = activity.getString(R.string.fc_nav_settings)

        // Приложение показывает splash screen перед основным интерфейсом.
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText(home).fetchSemanticsNodes().isNotEmpty()
        }

        step("Проверяем главный экран") {
            composeRule.onNodeWithText(home).assertIsDisplayed()
            composeRule.onNodeWithText(
                activity.getString(R.string.fc_home_step_truck)
            ).assertIsDisplayed()
        }

        step("Открываем раздел шаблонов") {
            composeRule.onNodeWithText(templates).performClick()
            composeRule.onNodeWithText(
                activity.getString(R.string.fc_tpl_seg_pallets)
            ).assertIsDisplayed()
        }

        step("Открываем раздел заказов") {
            composeRule.onNodeWithText(orders).performClick()
            // Заголовок раздела находится в верхней панели, а пункт — в нижней навигации.
            composeRule.onAllNodesWithText(orders).assertCountEquals(2)
        }

        step("Открываем настройки") {
            composeRule.onNodeWithText(settings).performClick()
            composeRule.onNodeWithText(
                activity.getString(R.string.fc_set_theme)
            ).assertIsDisplayed()
        }

        step("Возвращаемся на главный экран") {
            composeRule.onNodeWithText(home).performClick()
            composeRule.onNodeWithText(
                activity.getString(R.string.fc_home_step_truck)
            ).assertIsDisplayed()
        }
    }
}
