package com.example.waterdrinkingreminder

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

object WaterTracker {

    private const val PREF_NAME = "water_prefs"
    private const val KEY_DATE = "date"
    private const val KEY_INTAKE = "intake"
    private const val KEY_GOAL = "goal"
    private const val KEY_INTERVAL_MINUTES = "interval_minutes"
    private const val KEY_LAST_DRINK_AMOUNT = "last_drink_amount"

    const val DEFAULT_GOAL = 2000 // ml
    const val GLASS_SIZE = 250 // ml
    const val MIN_GOAL = 500 // ml
    const val MAX_GOAL = 10000 // ml
    const val MIN_CUSTOM_AMOUNT = 1 // ml
    const val MAX_CUSTOM_AMOUNT = 5000 // ml, a single entry can't exceed this

    fun addDrink(context: Context, amountMl: Int = GLASS_SIZE) {
        val prefs = prefs(context)
        resetIfNewDay(prefs)

        val current = prefs.getInt(KEY_INTAKE, 0)
        val updated = (current + amountMl).coerceAtLeast(0)
        prefs.edit()
            .putInt(KEY_INTAKE, updated)
            .putInt(KEY_LAST_DRINK_AMOUNT, amountMl)
            .apply()
    }

    /** Reverses the most recent [addDrink] call. Returns false if there's nothing to undo. */
    fun undoLastDrink(context: Context): Boolean {
        val prefs = prefs(context)
        resetIfNewDay(prefs)

        val lastAmount = prefs.getInt(KEY_LAST_DRINK_AMOUNT, 0)
        if (lastAmount <= 0) return false

        val current = prefs.getInt(KEY_INTAKE, 0)
        prefs.edit()
            .putInt(KEY_INTAKE, (current - lastAmount).coerceAtLeast(0))
            .remove(KEY_LAST_DRINK_AMOUNT)
            .apply()
        return true
    }

    /** Returns (currentIntakeMl, dailyGoalMl) for today, resetting if the day has changed. */
    fun getProgress(context: Context): Pair<Int, Int> {
        val prefs = prefs(context)
        resetIfNewDay(prefs)

        val intake = prefs.getInt(KEY_INTAKE, 0)
        return intake to getGoal(context)
    }

    fun getGoal(context: Context): Int {
        return prefs(context).getInt(KEY_GOAL, DEFAULT_GOAL)
    }

    /** Sets the daily goal in ml, clamped to a sane range so a bad input can't break the UI. */
    fun setGoal(context: Context, goalMl: Int) {
        val clamped = goalMl.coerceIn(MIN_GOAL, MAX_GOAL)
        prefs(context).edit().putInt(KEY_GOAL, clamped).apply()
    }

    /** The currently active reminder interval in minutes, or null if reminders are off. */
    fun getIntervalMinutes(context: Context): Long? {
        val minutes = prefs(context).getLong(KEY_INTERVAL_MINUTES, -1L)
        return if (minutes > 0) minutes else null
    }

    fun setIntervalMinutes(context: Context, minutes: Long) {
        prefs(context).edit().putLong(KEY_INTERVAL_MINUTES, minutes).apply()
    }

    fun clearInterval(context: Context) {
        prefs(context).edit().remove(KEY_INTERVAL_MINUTES).apply()
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private fun resetIfNewDay(prefs: SharedPreferences) {
        val today = LocalDate.now().toString()
        val savedDate = prefs.getString(KEY_DATE, null)

        if (savedDate != today) {
            prefs.edit()
                .putString(KEY_DATE, today)
                .putInt(KEY_INTAKE, 0)
                .remove(KEY_LAST_DRINK_AMOUNT)
                .apply()
        }
    }
}
