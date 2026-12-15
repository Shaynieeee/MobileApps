package com.example.nutritrack.ui.home

import com.example.nutritrack.domain.model.Activity
import com.example.nutritrack.domain.model.DailyActivityTotal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeUiStateTest {

    private val today = LocalDate.of(2026, 12, 15)

    @Test
    fun `burned total and progress come from today's activities`() {
        val state = HomeUiState(
            activities = listOf(
                activity(id = 1, minutes = 30, calories = 200),
                activity(id = 2, minutes = 15, calories = 50),
            ),
        )

        assertEquals(250, state.burnedToday)
        assertEquals(45, state.activeMinutesToday)
        assertEquals(500, state.burnGoal)
        assertEquals(0.5f, state.burnProgress, 0.0001f)
        assertEquals(250, state.burnedRemaining)
        assertFalse(state.burnGoalMet)
    }

    @Test
    fun `burn progress caps at one and hides the remaining amount above goal`() {
        val state = HomeUiState(
            activities = listOf(activity(id = 1, minutes = 60, calories = 700)),
        )

        assertEquals(700, state.burnedToday)
        assertEquals(1f, state.burnProgress, 0.0001f)
        assertEquals(0, state.burnedRemaining)
        assertTrue(state.burnGoalMet)
    }

    @Test
    fun `weekly summary sums active days minutes and calories`() {
        val days = listOf(
            DailyActivityTotal(today.minusDays(6), minutes = 30, caloriesBurned = 250, activityCount = 1),
            DailyActivityTotal(today.minusDays(5)),
            DailyActivityTotal(today.minusDays(4), minutes = 20, caloriesBurned = 150, activityCount = 1),
            DailyActivityTotal(today.minusDays(3), minutes = 0, caloriesBurned = 0, activityCount = 0),
            DailyActivityTotal(today.minusDays(2), minutes = 40, caloriesBurned = 250, activityCount = 1),
            DailyActivityTotal(today.minusDays(1)),
            DailyActivityTotal(today, minutes = 10, caloriesBurned = 90, activityCount = 1),
        )
        val state = HomeUiState(weekDays = days)

        assertEquals(4, state.weeklyActiveDays)
        assertEquals(100, state.weeklyMinutes)
        assertEquals(740, state.weeklyBurned)
        assertEquals(250, state.weeklyMaxBurned)
    }

    @Test
    fun `empty week reports zeros`() {
        val state = HomeUiState()

        assertEquals(0, state.weeklyActiveDays)
        assertEquals(0, state.weeklyMinutes)
        assertEquals(0, state.weeklyBurned)
        assertEquals(0, state.weeklyMaxBurned)
        assertEquals(0f, state.burnProgress, 0.0001f)
    }

    private fun activity(id: Long, minutes: Int, calories: Int) = Activity(
        id = id,
        name = "Workout",
        durationMinutes = minutes,
        caloriesBurned = calories,
        loggedAtEpochMillis = 0L,
    )
}
