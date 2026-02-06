package com.example.waterdrinkingreminder

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

object WaterTracker {

    private const val PREF_NAME = "water_prefs"
    private const val KEY_DATE = "date"
    private const val KEY_INTAKE = "intake"

    private const val DAILY_GOAL = 2000 // ml
    private const val GLASS_SIZE = 250 // ml

    fun addDrink(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        resetIfNewDay(prefs)

        val current = prefs.getInt(KEY_INTAKE, 0)
        prefs.edit()
            .putInt(KEY_INTAKE, current + GLASS_SIZE)
            .apply()
    }

    fun getProgress(context: Context): Pair<Int, Int> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        resetIfNewDay(prefs)

        val intake = prefs.getInt(KEY_INTAKE, 0)
        return intake to DAILY_GOAL
    }

    private fun resetIfNewDay(prefs: SharedPreferences) {
        val today = LocalDate.now().toString()
        val savedDate = prefs.getString(KEY_DATE, null)

        if (savedDate != today) {
            prefs.edit()
                .putString(KEY_DATE, today)
                .putInt(KEY_INTAKE, 0)
                .apply()
        }
    }
}
