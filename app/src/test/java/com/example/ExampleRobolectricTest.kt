package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.SharedPreferencesCampusFitStore
import com.example.model.ActivityType
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("CampusFit", appName)
    }

    @Test
    fun `shared preferences store persists data across relaunch`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_relaunch_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val firstStore = SharedPreferencesCampusFitStore(prefs)
        val firstVm = CampusFitViewModel(firstStore)
        assertTrue(firstVm.updateDailyGoal("40"))
        assertTrue(firstVm.logActivity(ActivityType.WALKING, "12"))
        firstVm.addWaterDrink()

        // Simulate fresh app launch reading the same SharedPreferences
        val relaunchedStore = SharedPreferencesCampusFitStore(prefs)
        val relaunchedVm = CampusFitViewModel(relaunchedStore)
        assertEquals(40, relaunchedVm.uiState.value.dailyGoalMinutes)
        assertEquals(12, relaunchedVm.uiState.value.todayActiveMinutes)
        assertEquals(250, relaunchedVm.uiState.value.todayWaterMl)
    }

    @Test
    fun `corrupted json recovers cleanly to empty state`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_corrupt_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString(SharedPreferencesCampusFitStore.KEY_DATA_JSON, "{not valid json")
            .commit()

        val store = SharedPreferencesCampusFitStore(prefs)
        val loaded = store.load()
        assertEquals(30, loaded.dailyGoalMinutes)
        assertTrue(loaded.activities.isEmpty())
        assertTrue(loaded.waterDrinks.isEmpty())
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
    fun `today and week UI flow matches requested acceptance checks`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_ui_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val store = SharedPreferencesCampusFitStore(prefs)
        val viewModel = CampusFitViewModel(store)

        composeTestRule.setContent {
            CampusFitTheme {
                CampusFitApp(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        // Starts empty
        composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true).assertTextEquals("0")
        composeTestRule.onNodeWithTag("today_water_total_text").assertTextEquals("0 mL")

        // Log invalid 0 -> inline error shown, sheet stays open
        composeTestRule.onNodeWithTag("log_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("activity_minutes_input").performTextInput("0")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("minutes_validation_error", useUnmergedTree = true)
            .assertExists()
            .assertTextEquals("Enter a whole number from 1 to 1440.")
        composeTestRule.onNodeWithTag("cancel_activity_button").performClick()
        composeTestRule.waitForIdle()

        // Log 12 minutes walking
        composeTestRule.onNodeWithTag("log_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("activity_chip_walking").performClick()
        composeTestRule.onNodeWithTag("activity_minutes_input").performTextInput("12")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true).assertTextEquals("12")

        // Log 18 minutes badminton -> reaches 30
        composeTestRule.onNodeWithTag("log_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("activity_chip_badminton").performClick()
        composeTestRule.onNodeWithTag("activity_minutes_input").performTextInput("18")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true).assertTextEquals("30")
        composeTestRule.onNodeWithTag("goal_status_pill").assertTextEquals("Goal reached")

        // Delete the 12-minute walk -> leaves 18
        composeTestRule.onNodeWithTag("delete_entry_walking_12").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true).assertTextEquals("18")

        // Two water taps -> 500 mL, then Undo -> 250 mL
        composeTestRule.onNodeWithTag("add_water_button").performClick()
        composeTestRule.onNodeWithTag("add_water_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_water_total_text").assertTextEquals("500 mL")

        composeTestRule.onNodeWithTag("undo_water_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_water_total_text").assertTextEquals("250 mL")

        // Switch to Week tab -> weekly total shows 18
        composeTestRule.onNodeWithTag("nav_tab_week").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("weekly_total_minutes_text").assertTextEquals("18")
    }
}
