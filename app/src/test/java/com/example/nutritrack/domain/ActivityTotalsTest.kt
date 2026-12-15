package com.example.nutritrack.domain

import com.example.nutritrack.domain.model.DailyActivityTotal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityTotalsTest {

    private val start = LocalDate.of(2026, 12, 9)

    @Test
    fun `empty week expands into seven zero days in order`() {
        val result = emptyList<DailyActivityTotal>().fillMissingActivityDays(start, 7)

        assertEquals(7, result.size)
        assertEquals((0L..6L).map { start.plusDays(it) }, result.map { it.date })
        assertTrue(result.all { it.minutes == 0 && it.caloriesBurned == 0 && !it.isActive })
    }

    @Test
    fun `existing activity days are kept and gaps are filled`() {
        val recorded = listOf(
            DailyActivityTotal(
                date = start.plusDays(2),
                minutes = 45,
                caloriesBurned = 400,
                activityCount = 2,
            ),
            DailyActivityTotal(
                date = start.plusDays(6),
                minutes = 20,
                caloriesBurned = 150,
                activityCount = 1,
            ),
        )

        val result = recorded.fillMissingActivityDays(start, 7)

        assertEquals(7, result.size)
        assertEquals(45, result[2].minutes)
        assertEquals(400, result[2].caloriesBurned)
        assertEquals(2, result[2].activityCount)
        assertTrue(result[2].isActive)
        assertEquals(20, result[6].minutes)
        assertEquals(0, result[0].caloriesBurned)
        assertTrue(!result[0].isActive)
    }

    @Test
    fun `input order does not affect the resulting week order`() {
        val recorded = listOf(
            DailyActivityTotal(date = start.plusDays(4), minutes = 10, caloriesBurned = 80, activityCount = 1),
            DailyActivityTotal(date = start.plusDays(1), minutes = 30, caloriesBurned = 220, activityCount = 1),
        )

        val result = recorded.fillMissingActivityDays(start, 7)

        assertEquals(start.plusDays(1), result[1].date)
        assertEquals(30, result[1].minutes)
        assertEquals(start.plusDays(4), result[4].date)
        assertEquals(10, result[4].minutes)
    }
}
