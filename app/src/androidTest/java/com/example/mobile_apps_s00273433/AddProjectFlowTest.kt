package com.example.mobile_apps_s00273433

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddProjectFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun emptyTitleIsRejected_thenValidProjectIsSavedAndShown() {
        val title = "UI test shelf ${System.currentTimeMillis()}"
        composeRule.onNodeWithText("New project").performClick()

        // Saving with no title shows the error.
        composeRule.onNodeWithText("Save").performClick()
        composeRule.onNodeWithText("Name your project").assertIsDisplayed()

        // A valid title saves and opens the new project's detail screen.
        composeRule.onNodeWithTag("titleField").performTextInput(title)
        composeRule.onNodeWithText("Save").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(title).assertIsDisplayed()
        composeRule.onNodeWithText("Measure with tools").assertExists()
    }
}
