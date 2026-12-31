package com.example.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Lightweight local calendar date (API 24+ compatible without core library desugaring).
 * Stores local year, 1-based month, and day of month.
 */
data class CalendarDay(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<CalendarDay> {

    /** Stable ISO-like storage key, e.g. "2026-12-31". */
    val key: String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    override fun compareTo(other: CalendarDay): Int {
        return when {
            year != other.year -> year - other.year
            month != other.month -> month - other.month
            else -> day - other.day
        }
    }

    fun plusDays(delta: Int): CalendarDay {
        val calendar = toCalendar()
        calendar.add(Calendar.DAY_OF_MONTH, delta)
        return fromCalendar(calendar)
    }

    fun toCalendar(): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
        }
    }

    fun formatLongDate(locale: Locale = Locale.getDefault()): String {
        val format = SimpleDateFormat("EEEE, d MMM", locale)
        return format.format(toCalendar().time)
    }

    fun formatShortWeekday(locale: Locale = Locale.getDefault()): String {
        val format = SimpleDateFormat("EEE", locale)
        return format.format(toCalendar().time)
    }

    fun formatShortDayMonth(locale: Locale = Locale.getDefault()): String {
        val format = SimpleDateFormat("d MMM", locale)
        return format.format(toCalendar().time)
    }

    fun formatDayNumber(): String = day.toString()

    companion object {
        private val KEY_REGEX = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$")

        fun today(): CalendarDay = fromCalendar(Calendar.getInstance())

        fun fromCalendar(calendar: Calendar): CalendarDay = CalendarDay(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH)
        )

        fun parseKey(key: String): CalendarDay? {
            val match = KEY_REGEX.matchEntire(key.trim()) ?: return null
            val year = match.groupValues[1].toIntOrNull() ?: return null
            val month = match.groupValues[2].toIntOrNull() ?: return null
            val day = match.groupValues[3].toIntOrNull() ?: return null
            if (month !in 1..12 || day !in 1..31) return null

            val calendar = Calendar.getInstance().apply {
                isLenient = false
                clear()
                set(year, month - 1, day, 12, 0, 0)
            }
            return try {
                fromCalendar(calendar)
            } catch (_: IllegalArgumentException) {
                null
            }
        }

        /** Returns the last 7 local calendar days ending with [endDay], oldest first. */
        fun lastSevenDays(endDay: CalendarDay): List<CalendarDay> =
            (6 downTo 0).map { offset -> endDay.plusDays(-offset) }

        /** Milliseconds remaining until just past the next local midnight. */
        fun millisUntilNextMidnight(nowMillis: Long = System.currentTimeMillis()): Long {
            val nextMidnight = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 100)
            }
            return (nextMidnight.timeInMillis - nowMillis).coerceAtLeast(1_000L)
        }
    }
}
