package com.fieldnote

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

// Use a clean online test device. This writes a demo visit and runs real WorkManager jobs.
class VisitFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun waitFor(text: String) {
        ui.waitUntil(60000) {
            ui.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun saveRecreateAndRetry() {
        waitFor("Online")
        ui.onNodeWithContentDescription("Sync settings").performClick()
        if (ui.onAllNodes(isOff()).fetchSemanticsNodes().isNotEmpty()) {
            ui.onNode(isOff()).performClick()
        }
        ui.waitUntil(5000) { ui.onAllNodes(isOn()).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Retry now").performClick()
        waitFor("simulation is on")
        ui.onNodeWithText("Log a visit").performClick()
        val shop = "Demo Market " + System.currentTimeMillis().toString().takeLast(5)
        ui.onAllNodes(hasSetTextAction())[0].performTextInput(shop)
        ui.onNodeWithText("Follow-up").performClick()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText(shop).assertExists()
        ui.onNodeWithText("Save visit").performClick()
        waitFor("Simulated server failure")
        ui.activityRule.scenario.recreate()
        waitFor(shop)
        ui.onNodeWithContentDescription("Sync settings").performClick()
        ui.onNode(isToggleable()).assertIsOn().performClick()
        ui.waitUntil(5000) { ui.onAllNodes(isOff()).fetchSemanticsNodes().isNotEmpty() }
        ui.onAllNodesWithText("Retry now").onLast().performClick()
        ui.waitUntil(60000) {
            ui.onAllNodes(hasText(shop) and hasText("Synced")).fetchSemanticsNodes().isNotEmpty()
        }
        ui.onNodeWithText(shop).assertExists()
    }

    @Test fun invalidFormAndAccidentalBackKeepTheDraft() {
        ui.onNodeWithText("Log a visit").performClick()
        ui.onNodeWithText("Save visit").performClick()
        ui.onNodeWithText("Enter a shop name.").assertExists()
        ui.onNodeWithText("Choose an outcome.").assertExists()
        ui.onAllNodes(hasSetTextAction())[0].performTextInput("Hill Road")
        ui.onNodeWithText("Enter a shop name.").assertDoesNotExist()
        ui.onNodeWithContentDescription("Back").performClick()
        ui.onNodeWithText("Keep editing").performClick()
        ui.onNodeWithText("Hill Road").assertExists()
        ui.onNodeWithContentDescription("Back").performClick()
        ui.onNodeWithText("Discard").performClick()
        waitFor("Fieldnote")
    }
}
