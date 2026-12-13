package com.example.nutritrack.domain

import com.example.nutritrack.domain.model.DailyTotal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyTotalsTest {

    @Test
    fun `fills missing days with zero totals in order`() {
        val start = LocalDate.of(2026, 12, 7)
        val sparse = listOf(
            DailyTotal(date = start.plusDays(2), calories = 500.0, entryCount = 2),
            DailyTotal(date = start.plusDays(6), calories = 1_800.0, entryCount = 3),
        )

        val filled = sparse.fillMissingDays(startDate = start, dayCount = 7)

        assertEquals(7, filled.size)
        assertEquals((0L..6L).map { start.plusDays(it) }, filled.map { it.date })
        assertEquals(0.0, filled[0].calories, DELTA)
        assertEquals(false, filled[0].hasEntries)
        assertEquals(500.0, filled[2].calories, DELTA)
        assertEquals(2, filled[2].entryCount)
        assertEquals(1_800.0, filled[6].calories, DELTA)
    }

    @Test
    fun `an empty week produces seven empty days`() {
        val start = LocalDate.of(2026, 12, 7)

        val filled = emptyList<DailyTotal>().fillMissingDays(startDate = start, dayCount = 7)

        assertEquals(7, filled.size)
        assertTrue(filled.all { !it.hasEntries && it.calories == 0.0 })
    }

    @Test
    fun `days outside the window are ignored`() {
        val start = LocalDate.of(2026, 12, 7)
        val beforeWindow = DailyTotal(date = start.minusDays(1), calories = 900.0, entryCount = 1)

        val filled = listOf(beforeWindow).fillMissingDays(startDate = start, dayCount = 2)

        assertEquals(listOf(start, start.plusDays(1)), filled.map { it.date })
        assertTrue(filled.all { it.calories == 0.0 })
    }

    private companion object {
        const val DELTA = 0.001
    }
}
