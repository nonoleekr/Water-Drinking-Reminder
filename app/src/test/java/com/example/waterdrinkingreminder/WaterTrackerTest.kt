package com.example.waterdrinkingreminder

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WaterTrackerTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Each test gets a clean slate; SharedPreferences persist across tests otherwise.
        context.getSharedPreferences("water_prefs", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun `new user starts with zero intake and the default goal`() {
        val (intake, goal) = WaterTracker.getProgress(context)
        assertEquals(0, intake)
        assertEquals(WaterTracker.DEFAULT_GOAL, goal)
    }

    @Test
    fun `addDrink increases intake by a glass by default`() {
        WaterTracker.addDrink(context)
        val (intake, _) = WaterTracker.getProgress(context)
        assertEquals(WaterTracker.GLASS_SIZE, intake)
    }

    @Test
    fun `addDrink accumulates across multiple calls`() {
        WaterTracker.addDrink(context)
        WaterTracker.addDrink(context)
        WaterTracker.addDrink(context)
        val (intake, _) = WaterTracker.getProgress(context)
        assertEquals(WaterTracker.GLASS_SIZE * 3, intake)
    }

    @Test
    fun `setGoal clamps values below the minimum`() {
        WaterTracker.setGoal(context, 10)
        assertEquals(WaterTracker.MIN_GOAL, WaterTracker.getGoal(context))
    }

    @Test
    fun `setGoal clamps values above the maximum`() {
        WaterTracker.setGoal(context, 999_999)
        assertEquals(WaterTracker.MAX_GOAL, WaterTracker.getGoal(context))
    }

    @Test
    fun `setGoal accepts values within range`() {
        WaterTracker.setGoal(context, 3000)
        assertEquals(3000, WaterTracker.getGoal(context))
    }

    @Test
    fun `reminder interval is null until set`() {
        assertNull(WaterTracker.getIntervalMinutes(context))
    }

    @Test
    fun `reminder interval is persisted after being set`() {
        WaterTracker.setIntervalMinutes(context, 60L)
        assertEquals(60L, WaterTracker.getIntervalMinutes(context))
    }

    @Test
    fun `clearInterval turns reminders off again`() {
        WaterTracker.setIntervalMinutes(context, 30L)
        WaterTracker.clearInterval(context)
        assertNull(WaterTracker.getIntervalMinutes(context))
    }

    @Test
    fun `addDrink accepts a custom amount`() {
        WaterTracker.addDrink(context, 500)
        val (intake, _) = WaterTracker.getProgress(context)
        assertEquals(500, intake)
    }

    @Test
    fun `undoLastDrink reverses the most recent addDrink`() {
        WaterTracker.addDrink(context, 250)
        WaterTracker.addDrink(context, 400)

        val undone = WaterTracker.undoLastDrink(context)

        assertTrue(undone)
        val (intake, _) = WaterTracker.getProgress(context)
        assertEquals(250, intake)
    }

    @Test
    fun `undoLastDrink is a no-op when nothing was logged`() {
        val undone = WaterTracker.undoLastDrink(context)

        assertFalse(undone)
        val (intake, _) = WaterTracker.getProgress(context)
        assertEquals(0, intake)
    }

    @Test
    fun `undoLastDrink can only undo once`() {
        WaterTracker.addDrink(context, 300)

        WaterTracker.undoLastDrink(context)
        val secondUndo = WaterTracker.undoLastDrink(context)

        assertFalse(secondUndo)
    }

    @Test
    fun `undoLastDrink never takes intake below zero`() {
        WaterTracker.addDrink(context, 100)
        WaterTracker.addDrink(context, -500)

        WaterTracker.undoLastDrink(context)

        val (intake, _) = WaterTracker.getProgress(context)
        assertEquals(0, intake)
    }
}
