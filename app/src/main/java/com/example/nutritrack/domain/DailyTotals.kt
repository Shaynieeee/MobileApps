package com.example.nutritrack.domain

import com.example.nutritrack.domain.model.DailyTotal
import java.time.LocalDate

/**
 * Expands a sparse list of days into [dayCount] consecutive days starting at
 * [startDate]. Days without entries become zero totals, so the chart always
 * has a slot for every day in the window.
 */
fun List<DailyTotal>.fillMissingDays(
    startDate: LocalDate,
    dayCount: Int,
): List<DailyTotal> {
    require(dayCount >= 0) { "dayCount must not be negative, was $dayCount" }
    val byDate = associateBy { it.date }
    return (0 until dayCount).map { offset ->
        val date = startDate.plusDays(offset.toLong())
        byDate[date] ?: DailyTotal(date = date)
    }
}
