package com.example.nutritrack.domain

import com.example.nutritrack.domain.model.DailyActivityTotal
import java.time.LocalDate

/**
 * Expands a sparse list of activity days into [dayCount] consecutive days
 * starting at [startDate]. Days without activities become zero totals so the
 * weekly summary always has a slot for every day in the window.
 */
fun List<DailyActivityTotal>.fillMissingActivityDays(
    startDate: LocalDate,
    dayCount: Int,
): List<DailyActivityTotal> {
    require(dayCount >= 0) { "dayCount must not be negative, was $dayCount" }
    val byDate = associateBy { it.date }
    return (0 until dayCount).map { offset ->
        val date = startDate.plusDays(offset.toLong())
        byDate[date] ?: DailyActivityTotal(date = date)
    }
}
