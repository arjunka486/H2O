package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.CampusFitStore
import com.example.model.ActivityEntry
import com.example.model.ActivityType
import com.example.model.CalendarDay
import com.example.model.CampusFitData
import com.example.model.DEFAULT_DAILY_GOAL_MINUTES
import com.example.model.DaySummary
import com.example.model.InputValidation
import com.example.model.WATER_DRINK_ML
import com.example.model.WaterDrink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

enum class CampusFitTab {
    TODAY,
    WEEK
}

data class CampusFitUiState(
    val selectedTab: CampusFitTab = CampusFitTab.TODAY,
    val today: CalendarDay = CalendarDay.today(),
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val todayActiveMinutes: Int = 0,
    val todayProgressFraction: Float = 0f,
    val todayWaterMl: Int = 0,
    val todayDrinkCount: Int = 0,
    val canUndoWaterToday: Boolean = false,
    val todayEntries: List<ActivityEntry> = emptyList(),
    val weekDays: List<DaySummary> = emptyList(),
    val weeklyActiveMinutes: Int = 0,
    val isWeekEmpty: Boolean = true,
    val selectedWeekDayKey: String = CalendarDay.today().key,
    val selectedWeekDaySummary: DaySummary? = null,
    val totalStoredRecords: Int = 0
)

/**
 * Single source of truth for CampusFit state.
 * All daily and weekly totals are derived directly from persisted entries and drinks.
 */
class CampusFitViewModel(
    private val store: CampusFitStore,
    private val todayProvider: () -> CalendarDay = { CalendarDay.today() },
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private var data: CampusFitData = store.load()
    private var currentTab: CampusFitTab = CampusFitTab.TODAY
    private var currentToday: CalendarDay = todayProvider()
    private var selectedWeekDayKey: String = currentToday.key
    private var lastDeletedEntry: ActivityEntry? = null

    private val _uiState = MutableStateFlow(buildUiState())
    val uiState: StateFlow<CampusFitUiState> = _uiState.asStateFlow()

    fun selectTab(tab: CampusFitTab) {
        if (currentTab == tab) return
        currentTab = tab
        emitState()
    }

    /** Re-evaluates the local calendar day (called on resume and right after midnight). */
    fun refreshDate() {
        val latestToday = todayProvider()
        if (latestToday != currentToday) {
            val wasViewingPreviousToday = selectedWeekDayKey == currentToday.key
            currentToday = latestToday
            val validKeys = CalendarDay.lastSevenDays(currentToday).map { it.key }.toSet()
            if (wasViewingPreviousToday || selectedWeekDayKey !in validKeys) {
                selectedWeekDayKey = currentToday.key
            }
            emitState()
        }
    }

    /**
     * Validates and saves a new activity entry dated today.
     * Returns true if saved, false if minutes input is invalid.
     */
    fun logActivity(type: ActivityType, rawMinutes: String): Boolean {
        val minutes = InputValidation.parseWholeMinutes(rawMinutes) ?: return false
        refreshDate()
        val entry = ActivityEntry(
            id = UUID.randomUUID().toString(),
            dateKey = currentToday.key,
            type = type,
            minutes = minutes,
            createdAtMillis = clockMillis()
        )
        data = data.copy(activities = data.activities + entry)
        persistAndEmit()
        return true
    }

    /** Removes an activity entry and stores it so the user can immediately undo. */
    fun deleteActivity(entryId: String): ActivityEntry? {
        val target = data.activities.firstOrNull { it.id == entryId } ?: return null
        lastDeletedEntry = target
        data = data.copy(activities = data.activities.filterNot { it.id == entryId })
        persistAndEmit()
        return target
    }

    /** Restores the most recently deleted activity entry, if any. */
    fun undoLastDelete(): Boolean {
        val entry = lastDeletedEntry ?: return false
        lastDeletedEntry = null
        if (data.activities.any { it.id == entry.id }) return false
        data = data.copy(activities = data.activities + entry)
        persistAndEmit()
        return true
    }

    fun clearUndoBuffer() {
        lastDeletedEntry = null
    }

    /** Logs one 250 mL glass of water dated today. */
    fun addWaterDrink() {
        refreshDate()
        val drink = WaterDrink(
            id = UUID.randomUUID().toString(),
            dateKey = currentToday.key,
            amountMl = WATER_DRINK_ML,
            createdAtMillis = clockMillis()
        )
        data = data.copy(waterDrinks = data.waterDrinks + drink)
        persistAndEmit()
    }

    /** Removes only the most recent water drink logged today. */
    fun undoLastWaterDrinkToday(): Boolean {
        refreshDate()
        val lastTodayIndex = data.waterDrinks.indexOfLast { it.dateKey == currentToday.key }
        if (lastTodayIndex < 0) return false
        val updated = data.waterDrinks.toMutableList().apply { removeAt(lastTodayIndex) }
        data = data.copy(waterDrinks = updated)
        persistAndEmit()
        return true
    }

    /** Updates the daily goal if [rawGoal] is a positive whole number (1..1440). */
    fun updateDailyGoal(rawGoal: String): Boolean {
        val goal = InputValidation.parseWholeMinutes(rawGoal) ?: return false
        data = data.copy(dailyGoalMinutes = goal)
        persistAndEmit()
        return true
    }

    fun selectWeekDay(dateKey: String) {
        if (selectedWeekDayKey == dateKey) return
        val validKeys = CalendarDay.lastSevenDays(currentToday).map { it.key }.toSet()
        if (dateKey !in validKeys) return
        selectedWeekDayKey = dateKey
        emitState()
    }

    /** Clears all activity entries and water drinks while keeping the user's daily goal. */
    fun clearAllData() {
        lastDeletedEntry = null
        data = data.copy(
            activities = emptyList(),
            waterDrinks = emptyList()
        )
        persistAndEmit()
    }

    private fun persistAndEmit() {
        store.save(data)
        emitState()
    }

    private fun emitState() {
        _uiState.value = buildUiState()
    }

    private fun buildUiState(): CampusFitUiState {
        val todayKey = currentToday.key
        val todayEntries = data.activities
            .filter { it.dateKey == todayKey }
            .sortedByDescending { it.createdAtMillis }

        val todayActiveMinutes = todayEntries.sumOf { it.minutes }
        val goal = data.dailyGoalMinutes.coerceAtLeast(1)
        val cappedProgress = (todayActiveMinutes.toFloat() / goal.toFloat()).coerceIn(0f, 1f)

        val todayDrinks = data.waterDrinks.filter { it.dateKey == todayKey }
        val todayWaterMl = todayDrinks.sumOf { it.amountMl }

        val activitiesByDate = data.activities.groupBy { it.dateKey }
        val waterByDate = data.waterDrinks.groupBy { it.dateKey }

        val sevenDays = CalendarDay.lastSevenDays(currentToday).map { day ->
            val entriesForDay = (activitiesByDate[day.key] ?: emptyList())
                .sortedByDescending { it.createdAtMillis }
            val minutesForDay = entriesForDay.sumOf { it.minutes }
            val waterForDay = (waterByDate[day.key] ?: emptyList()).sumOf { it.amountMl }
            DaySummary(
                day = day,
                activeMinutes = minutesForDay,
                waterMl = waterForDay,
                entries = entriesForDay,
                isToday = day == currentToday
            )
        }

        val weeklyActiveTotal = sevenDays.sumOf { it.activeMinutes }
        val weekHasWater = sevenDays.any { it.waterMl > 0 }
        val resolvedSelectedDay = sevenDays.firstOrNull { it.day.key == selectedWeekDayKey }
            ?: sevenDays.last()

        return CampusFitUiState(
            selectedTab = currentTab,
            today = currentToday,
            dailyGoalMinutes = goal,
            todayActiveMinutes = todayActiveMinutes,
            todayProgressFraction = cappedProgress,
            todayWaterMl = todayWaterMl,
            todayDrinkCount = todayDrinks.size,
            canUndoWaterToday = todayDrinks.isNotEmpty(),
            todayEntries = todayEntries,
            weekDays = sevenDays,
            weeklyActiveMinutes = weeklyActiveTotal,
            isWeekEmpty = weeklyActiveTotal == 0 && !weekHasWater,
            selectedWeekDayKey = resolvedSelectedDay.day.key,
            selectedWeekDaySummary = resolvedSelectedDay,
            totalStoredRecords = data.activities.size + data.waterDrinks.size
        )
    }

    class Factory(
        private val store: CampusFitStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CampusFitViewModel::class.java)) {
                return CampusFitViewModel(store) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
