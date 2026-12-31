package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.ActivityEntry
import com.example.model.ActivityType
import com.example.model.CalendarDay
import com.example.model.CampusFitData
import com.example.model.DEFAULT_DAILY_GOAL_MINUTES
import com.example.model.MAX_MINUTES
import com.example.model.MIN_MINUTES
import com.example.model.WATER_DRINK_ML
import com.example.model.WaterDrink
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Simple local storage contract for CampusFit data. */
interface CampusFitStore {
    fun load(): CampusFitData
    fun save(data: CampusFitData)
}

/**
 * Offline persistence using Android SharedPreferences and org.json.
 * No database, account, or network access required.
 */
class SharedPreferencesCampusFitStore(
    private val prefs: SharedPreferences
) : CampusFitStore {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    override fun load(): CampusFitData {
        val raw = prefs.getString(KEY_DATA_JSON, null) ?: return CampusFitData()
        return CampusFitJsonCodec.decode(raw)
    }

    override fun save(data: CampusFitData) {
        val encoded = CampusFitJsonCodec.encode(data)
        prefs.edit().putString(KEY_DATA_JSON, encoded).apply()
    }

    companion object {
        const val PREFS_NAME = "campusfit_prefs"
        const val KEY_DATA_JSON = "campusfit_data_v1"
    }
}

/** Pure JSON encoder/decoder for [CampusFitData]. */
object CampusFitJsonCodec {
    private const val FIELD_GOAL = "dailyGoalMinutes"
    private const val FIELD_ACTIVITIES = "activities"
    private const val FIELD_WATER = "waterDrinks"

    private const val FIELD_ID = "id"
    private const val FIELD_DATE = "dateKey"
    private const val FIELD_TYPE = "type"
    private const val FIELD_MINUTES = "minutes"
    private const val FIELD_AMOUNT_ML = "amountMl"
    private const val FIELD_CREATED_AT = "createdAtMillis"

    fun encode(data: CampusFitData): String {
        val root = JSONObject()
        val safeGoal = data.dailyGoalMinutes.coerceIn(MIN_MINUTES, MAX_MINUTES)
        root.put(FIELD_GOAL, safeGoal)

        val activitiesArray = JSONArray()
        for (entry in data.activities) {
            activitiesArray.put(
                JSONObject().apply {
                    put(FIELD_ID, entry.id)
                    put(FIELD_DATE, entry.dateKey)
                    put(FIELD_TYPE, entry.type.storageKey)
                    put(FIELD_MINUTES, entry.minutes)
                    put(FIELD_CREATED_AT, entry.createdAtMillis)
                }
            )
        }
        root.put(FIELD_ACTIVITIES, activitiesArray)

        val waterArray = JSONArray()
        for (drink in data.waterDrinks) {
            waterArray.put(
                JSONObject().apply {
                    put(FIELD_ID, drink.id)
                    put(FIELD_DATE, drink.dateKey)
                    put(FIELD_AMOUNT_ML, drink.amountMl)
                    put(FIELD_CREATED_AT, drink.createdAtMillis)
                }
            )
        }
        root.put(FIELD_WATER, waterArray)

        return root.toString()
    }

    fun decode(json: String): CampusFitData {
        if (json.isBlank()) return CampusFitData()
        return try {
            val root = JSONObject(json)
            val rawGoal = root.optInt(FIELD_GOAL, DEFAULT_DAILY_GOAL_MINUTES)
            val goal = if (rawGoal in MIN_MINUTES..MAX_MINUTES) rawGoal else DEFAULT_DAILY_GOAL_MINUTES

            val activities = mutableListOf<ActivityEntry>()
            val activitiesArray = root.optJSONArray(FIELD_ACTIVITIES) ?: JSONArray()
            for (i in 0 until activitiesArray.length()) {
                val obj = activitiesArray.optJSONObject(i) ?: continue
                val id = obj.optString(FIELD_ID).takeIf { it.isNotBlank() } ?: continue
                val dateKey = obj.optString(FIELD_DATE).takeIf { CalendarDay.parseKey(it) != null } ?: continue
                val type = ActivityType.fromStorageKey(obj.optString(FIELD_TYPE)) ?: continue
                val minutes = obj.optInt(FIELD_MINUTES, -1)
                if (minutes !in MIN_MINUTES..MAX_MINUTES) continue
                val createdAt = obj.optLong(FIELD_CREATED_AT, 0L)
                activities.add(ActivityEntry(id, dateKey, type, minutes, createdAt))
            }

            val drinks = mutableListOf<WaterDrink>()
            val waterArray = root.optJSONArray(FIELD_WATER) ?: JSONArray()
            for (i in 0 until waterArray.length()) {
                val obj = waterArray.optJSONObject(i) ?: continue
                val id = obj.optString(FIELD_ID).takeIf { it.isNotBlank() } ?: continue
                val dateKey = obj.optString(FIELD_DATE).takeIf { CalendarDay.parseKey(it) != null } ?: continue
                val amountMl = obj.optInt(FIELD_AMOUNT_ML, WATER_DRINK_ML)
                if (amountMl <= 0) continue
                val createdAt = obj.optLong(FIELD_CREATED_AT, 0L)
                drinks.add(WaterDrink(id, dateKey, amountMl, createdAt))
            }

            CampusFitData(
                dailyGoalMinutes = goal,
                activities = activities,
                waterDrinks = drinks
            )
        } catch (_: JSONException) {
            CampusFitData()
        }
    }
}
