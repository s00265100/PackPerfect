package com.example.packperfect

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.*
import org.junit.Rule
/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.packperfect", appContext.packageName)
    }
    @Test
    fun homeScreen_isDisplayed() {
        composeTestRule.onNodeWithText("PackPerfect")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("My Trips")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Add Trip")
            .assertIsDisplayed()
    }
    @Test
    fun addTripNavigation_isCorrect() {
        composeTestRule.onNodeWithText("Add Trip")
            .performClick()

        composeTestRule.onNodeWithText("Save Trip")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Cancel")
            .performClick()

        composeTestRule.onNodeWithText("My Trips")
            .assertIsDisplayed()
    }
    @Test
    fun emptyTripForm_saveButtonIsDisabled() {
        composeTestRule.onNodeWithText("Add Trip")
            .performClick()

        composeTestRule.onNodeWithText("Save Trip")
            .assertIsNotEnabled()
    }
}