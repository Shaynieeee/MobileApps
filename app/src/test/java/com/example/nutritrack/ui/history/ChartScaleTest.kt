package com.example.nutritrack.ui.history

import com.example.nutritrack.domain.model.DailyTotal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ChartScaleTest {

    private val start = LocalDate.of(2026, 12, 7)

    @Test
    fun `the target sets the scale when every bar is below it`() {
        val days = listOf(
            day(offset = 0, calories = 500.0),
            day(offset = 1, calories = 1_200.0),
        )

        assertEquals(2_300f, chartMaxCalories(days, targetCalories = 2_000), DELTA)
    }

    @Test
    fun `a bar above the target grows the scale`() {
        val days = listOf(
            day(offset = 0, calories = 500.0),
            day(offset = 1, calories = 3_000.0),
        )

        assertEquals(3_450f, chartMaxCalories(days, targetCalories = 2_000), DELTA)
    }

    @Test
    fun `an all-zero week stays finite`() {
        val days = listOf(day(offset = 0, calories = 0.0))

        assertEquals(1f, chartMaxCalories(days, targetCalories = 0), DELTA)
    }

    private fun day(offset: Long, calories: Double) = DailyTotal(
        date = start.plusDays(offset),
        calories = calories,
        entryCount = if (calories > 0.0) 1 else 0,
    )

    private companion object {
        const val DELTA = 0.001f
    }
}
