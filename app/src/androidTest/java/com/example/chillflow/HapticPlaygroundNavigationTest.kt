package com.example.chillflow

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HapticPlaygroundNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testNavigateToHapticPlaygroundViaSwipe() {
        // Start at Playground
        composeTestRule.onNodeWithText("Preset:", substring = true).assertIsDisplayed()

        // Swipe left to go to Haptic Playground
        composeTestRule.onNodeWithText("Preset:", substring = true).performTouchInput {
            swipeLeft()
        }
        
        // Verify Haptic Playground is visible
        composeTestRule.onNodeWithText("Haptic Playground").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pop Bubble").assertIsDisplayed()
        composeTestRule.onNodeWithText("Fluid Drag").assertIsDisplayed()
        composeTestRule.onNodeWithText("Slice Object").assertIsDisplayed()
    }

    @Test
    fun testNavigateToHapticPlaygroundViaButton() {
        // Start at Playground, swipe right to get to Home
        composeTestRule.onNodeWithText("Preset:", substring = true).performTouchInput {
            swipeRight()
        }

        // Verify Home is visible
        composeTestRule.onNodeWithText("Welcome to ChillFlow").assertIsDisplayed()

        // Click Haptic Playground button
        composeTestRule.onNodeWithText("Haptic Playground").performClick()

        // Verify Haptic Playground is visible
        composeTestRule.onNodeWithText("Haptic Playground").assertIsDisplayed()
    }
}
