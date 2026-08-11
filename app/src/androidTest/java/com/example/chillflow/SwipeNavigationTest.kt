package com.example.chillflow

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SwipeNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testSwipeBetweenModules() {
        // Start at Playground (default in MainActivity)
        composeTestRule.onNodeWithText("Preset:", substring = true).assertExists()

        // Swipe left to go to Module 2
        composeTestRule.onNodeWithText("Preset:", substring = true).performTouchInput {
            swipeLeft()
        }
        
        // Check if Module 2 is visible
        composeTestRule.onNodeWithText("Module 2 Placeholder").assertExists()

        // Swipe right to go back to Playground
        composeTestRule.onNodeWithText("Module 2 Placeholder").performTouchInput {
            swipeRight()
        }

        // Check if Playground is back
        composeTestRule.onNodeWithText("Preset:", substring = true).assertExists()
        
        // Swipe right again to go to Home
        composeTestRule.onNodeWithText("Preset:", substring = true).performTouchInput {
            swipeRight()
        }
        
        // Check if Home is visible
        composeTestRule.onNodeWithText("Welcome to ChillFlow").assertExists()
    }
}
