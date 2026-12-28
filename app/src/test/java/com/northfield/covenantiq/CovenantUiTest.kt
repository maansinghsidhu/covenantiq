package com.northfield.covenantiq

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.northfield.covenantiq.ui.CovenantViewModel
import com.northfield.covenantiq.ui.theme.CovenantIqTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CovenantUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun ruleDeckSearchAndTabSwitchWork() {
        val app = ApplicationProvider.getApplicationContext<CovenantIqApp>()
        val vm = CovenantViewModel(app)
        composeRule.setContent {
            val state by vm.uiState.collectAsStateWithLifecycle()
            CovenantIqTheme {
                CovenantRootScreen(state = state, viewModel = vm)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("card_rule_sec-oak-402").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("input_rule_search").performTextInput("solar")
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("card_rule_sec-oak-702").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("card_rule_sec-oak-702").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_compliance").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("canvas_compliance_timeline").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("list_compliance").performScrollToNode(hasTestTag("btn_day_30"))
        composeRule.onNodeWithTag("btn_day_30").performClick()
        composeRule.onNodeWithTag("list_compliance").performScrollToNode(hasTestTag("txt_timeline_fine"))
        composeRule.onNodeWithTag("txt_timeline_fine").assertIsDisplayed()
    }

    @Test
    fun darkThemeAndSettingsProPreviewWork() {
        val app = ApplicationProvider.getApplicationContext<CovenantIqApp>()
        val vm = CovenantViewModel(app)
        composeRule.setContent {
            val state by vm.uiState.collectAsStateWithLifecycle()
            CovenantIqTheme(darkTheme = true) {
                CovenantRootScreen(state = state, viewModel = vm)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("btn_settings").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_pro_preview").performClick()
    }
}
