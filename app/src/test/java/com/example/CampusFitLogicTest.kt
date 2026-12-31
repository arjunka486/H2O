package com.example

import com.example.data.CampusFitStore
import com.example.model.ActivityType
import com.example.model.CalendarDay
import com.example.model.CampusFitData
import com.example.model.InputValidation
import com.example.ui.CampusFitViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class InMemoryCampusFitStore(
    initial: CampusFitData = CampusFitData()
) : CampusFitStore {
    var saved: CampusFitData = initial
    override fun load(): CampusFitData = saved
    override fun save(data: CampusFitData) {
        saved = data
    }
}

class CampusFitLogicTest {

    private val day1 = CalendarDay(2026, 12, 31)

    @Test
    fun starts_empty_with_30_minute_default_goal() {
        val vm = CampusFitViewModel(InMemoryCampusFitStore(), todayProvider = { day1 })
        val state = vm.uiState.value
        assertEquals(30, state.dailyGoalMinutes)
        assertEquals(0, state.todayActiveMinutes)
        assertEquals(0f, state.todayProgressFraction, 0.0001f)
        assertEquals(0, state.todayWaterMl)
        assertTrue(state.todayEntries.isEmpty())
        assertEquals(7, state.weekDays.size)
        assertTrue(state.isWeekEmpty)
    }

    @Test
    fun walking_12_plus_badminton_18_reaches_30_and_deleting_walk_leaves_18() {
        var now = 1_000L
        val vm = CampusFitViewModel(
            store = InMemoryCampusFitStore(),
            todayProvider = { day1 },
            clockMillis = { now++ }
        )

        assertTrue(vm.logActivity(ActivityType.WALKING, "12"))
        assertTrue(vm.logActivity(ActivityType.BADMINTON, "18"))
        assertEquals(30, vm.uiState.value.todayActiveMinutes)
        assertEquals(1.0f, vm.uiState.value.todayProgressFraction, 0.0001f)
        assertEquals(30, vm.uiState.value.weeklyActiveMinutes)

        val walkId = vm.uiState.value.todayEntries.first { it.type == ActivityType.WALKING }.id
        assertNotNull(vm.deleteActivity(walkId))
        assertEquals(18, vm.uiState.value.todayActiveMinutes)
        assertEquals(18f / 30f, vm.uiState.value.todayProgressFraction, 0.0001f)
        assertEquals(18, vm.uiState.value.weeklyActiveMinutes)

        // Undo restores the deleted walk back to 30
        assertTrue(vm.undoLastDelete())
        assertEquals(30, vm.uiState.value.todayActiveMinutes)
    }

    @Test
    fun exceeds_goal_keeps_actual_total_and_caps_ring_at_100_percent() {
        val vm = CampusFitViewModel(InMemoryCampusFitStore(), todayProvider = { day1 })
        assertTrue(vm.logActivity(ActivityType.GYM, "45"))
        assertEquals(45, vm.uiState.value.todayActiveMinutes)
        assertEquals(1.0f, vm.uiState.value.todayProgressFraction, 0.0001f)
    }

    @Test
    fun two_water_taps_then_undo_leaves_250_ml() {
        val vm = CampusFitViewModel(InMemoryCampusFitStore(), todayProvider = { day1 })
        vm.addWaterDrink()
        vm.addWaterDrink()
        assertEquals(500, vm.uiState.value.todayWaterMl)
        assertEquals(2, vm.uiState.value.todayDrinkCount)

        assertTrue(vm.undoLastWaterDrinkToday())
        assertEquals(250, vm.uiState.value.todayWaterMl)
        assertEquals(1, vm.uiState.value.todayDrinkCount)
    }

    @Test
    fun input_validation_rejects_invalid_and_accepts_whole_minutes_1_to_1440() {
        assertNull(InputValidation.parseWholeMinutes(""))
        assertNull(InputValidation.parseWholeMinutes("   "))
        assertNull(InputValidation.parseWholeMinutes("0"))
        assertNull(InputValidation.parseWholeMinutes("-5"))
        assertNull(InputValidation.parseWholeMinutes("12.5"))
        assertNull(InputValidation.parseWholeMinutes("1441"))
        assertNull(InputValidation.parseWholeMinutes("30m"))

        assertEquals(1, InputValidation.parseWholeMinutes("1"))
        assertEquals(18, InputValidation.parseWholeMinutes(" 18 "))
        assertEquals(1440, InputValidation.parseWholeMinutes("1440"))
    }

    @Test
    fun midnight_refresh_rolls_today_forward_and_preserves_history_in_week() {
        var currentDay = CalendarDay(2026, 12, 31)
        val vm = CampusFitViewModel(
            store = InMemoryCampusFitStore(),
            todayProvider = { currentDay }
        )

        vm.logActivity(ActivityType.CYCLING, "20")
        vm.addWaterDrink()
        assertEquals(20, vm.uiState.value.todayActiveMinutes)
        assertEquals(250, vm.uiState.value.todayWaterMl)

        // Advance past midnight
        currentDay = CalendarDay(2027, 1, 1)
        vm.refreshDate()

        assertEquals(currentDay, vm.uiState.value.today)
        assertEquals(0, vm.uiState.value.todayActiveMinutes)
        assertEquals(0, vm.uiState.value.todayWaterMl)
        assertFalse(vm.uiState.value.canUndoWaterToday)
        assertFalse(vm.undoLastWaterDrinkToday())
        assertEquals(20, vm.uiState.value.weeklyActiveMinutes)

        // Selecting yesterday in Week tab shows yesterday's entry and water
        vm.selectWeekDay("2026-12-31")
        val yesterday = vm.uiState.value.selectedWeekDaySummary
        assertNotNull(yesterday)
        assertEquals(20, yesterday!!.activeMinutes)
        assertEquals(250, yesterday.waterMl)
        assertEquals(1, yesterday.entries.size)
    }

    @Test
    fun clear_all_removes_entries_and_water_while_preserving_goal() {
        val vm = CampusFitViewModel(InMemoryCampusFitStore(), todayProvider = { day1 })
        assertTrue(vm.updateDailyGoal("45"))
        vm.logActivity(ActivityType.OTHER, "15")
        vm.addWaterDrink()

        vm.clearAllData()
        assertEquals(45, vm.uiState.value.dailyGoalMinutes)
        assertEquals(0, vm.uiState.value.todayActiveMinutes)
        assertEquals(0, vm.uiState.value.todayWaterMl)
        assertTrue(vm.uiState.value.isWeekEmpty)
    }
}
