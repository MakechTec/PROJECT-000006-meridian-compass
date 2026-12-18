package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class InstrumentUiRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun compassAndTiltLevelScreens_switchViaBottomBullets() {
        composeTestRule.waitForIdle()

        // Compass screen is initial page
        composeTestRule.onNodeWithTag("compass_heading_degrees").assertIsDisplayed()
        composeTestRule.onNodeWithTag("compass_heading_cardinal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("coordinates_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_bullet_compass").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_bullet_tilt").assertIsDisplayed()

        // Tap second bullet to switch to Tilt Level
        composeTestRule.onNodeWithTag("nav_bullet_tilt").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tilt_level_title")
            .assertIsDisplayed()
            .assertTextEquals("Tilt Level")
        composeTestRule.onNodeWithTag("tilt_x_readout").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tilt_y_readout").assertIsDisplayed()

        // Tap first bullet to switch back to Compass
        composeTestRule.onNodeWithTag("nav_bullet_compass").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("compass_heading_degrees").assertIsDisplayed()
    }
}
