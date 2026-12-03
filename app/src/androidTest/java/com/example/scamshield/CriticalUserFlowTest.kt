package com.example.scamshield

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CriticalUserFlowTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun userCanRegisterSignInAndSimulateBlockingAScamCall() {
        val phoneNumber = "555${System.currentTimeMillis()}"
        val password = "test-pass-123"

        composeRule.onNodeWithText("Get Started").performClick()
        composeRule.onNodeWithText("Phone Number").performTextInput(phoneNumber)
        composeRule.onNodeWithText("Password").performTextInput(password)
        composeRule.onNodeWithText("Confirm Password").performTextInput(password)
        composeRule.onNodeWithText("Create Account").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Welcome Back")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Welcome Back").assertIsDisplayed()
        composeRule.onNodeWithText("Phone Number").performTextInput(phoneNumber)
        composeRule.onNodeWithText("Password").performTextInput(password)
        composeRule.onNodeWithText("Sign In").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Your Phone is Protected")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Test Call Simulation")
            .performScrollTo()
            .performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Blocked call from", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Blocked call from", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Past Scams").performClick()
        composeRule.onNodeWithText("Total Blocked").assertIsDisplayed()
    }
}
