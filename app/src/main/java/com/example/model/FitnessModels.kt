package com.example.model

import androidx.annotation.StringRes
import com.example.R

const val DEFAULT_DAILY_GOAL_MINUTES = 30
const val MIN_MINUTES = 1
const val MAX_MINUTES = 1440
const val WATER_DRINK_ML = 250

/** Supported manual activity categories. */
enum class ActivityType(
    val storageKey: String,
    @StringRes val labelRes: Int
) {
    WALKING("walking", R.string.activity_walking),
    CYCLING("cycling", R.string.activity_cycling),
    BADMINTON("badminton", R.string.activity_badminton),
    GYM("gym", R.string.activity_gym),
    OTHER("other", R.string.activity_other);

    companion object {
        fun fromStorageKey(key: String?): ActivityType? =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) }
    }
}

/** One logged activity entry tied to a local calendar date key ("YYYY-MM-DD"). */
data class ActivityEntry(
    val id: String,
    val dateKey: String,
    val type: ActivityType,
    val minutes: Int,
    val createdAtMillis: Long
)

/** One water drink record (+250 mL) tied to a local calendar date key. */
data class WaterDrink(
    val id: String,
    val dateKey: String,
    val amountMl: Int = WATER_DRINK_ML,
    val createdAtMillis: Long
)

/** Complete persisted snapshot stored as JSON in SharedPreferences. */
data class CampusFitData(
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val activities: List<ActivityEntry> = emptyList(),
    val waterDrinks: List<WaterDrink> = emptyList()
)

/** Derived summary for a single calendar day (never persisted separately). */
data class DaySummary(
    val day: CalendarDay,
    val activeMinutes: Int,
    val waterMl: Int,
    val entries: List<ActivityEntry>,
    val isToday: Boolean
)

/** Pure validation helpers for user-entered whole minutes and goals. */
object InputValidation {
    private val DIGITS_ONLY = Regex("^\\d+$")

    /**
     * Parses a strict positive whole number in [MIN_MINUTES]..[MAX_MINUTES].
     * Rejects empty strings, decimals, signs, letters, and out-of-range values.
     */
    fun parseWholeMinutes(raw: String): Int? {
        val trimmed = raw.trim()
        if (!DIGITS_ONLY.matches(trimmed)) return null
        val value = trimmed.toIntOrNull() ?: return null
        return if (value in MIN_MINUTES..MAX_MINUTES) value else null
    }
}
