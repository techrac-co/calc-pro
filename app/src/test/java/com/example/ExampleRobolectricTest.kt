package com.example

import android.content.Context
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun appName_isCalcPro() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CalcPro", appName)
  }

  @Test
  fun scientificCalculation_andTabSwitching_workEndToEnd() {
    composeTestRule.waitForIdle()

    // Calculate 7 × 8 = 56
    composeTestRule.onNodeWithTag("sci_key_7").performClick()
    composeTestRule.onNodeWithTag("sci_op_×").performClick()
    composeTestRule.onNodeWithTag("sci_key_8").performClick()
    composeTestRule.onNodeWithTag("sci_equals_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("scientific_expression_text").assertTextContains("56")

    // Navigate to Currency tab
    composeTestRule.onNodeWithTag("nav_currency").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("currency_input_amount").assertExists()

    // Navigate to Data tab
    composeTestRule.onNodeWithTag("nav_data").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("data_input_value").assertExists()

    // Navigate to Measuring tab
    composeTestRule.onNodeWithTag("nav_measuring").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("measure_input_value").assertExists()
  }
}
