package com.example.nutritrack.domain.model

import java.time.LocalDate

/**
 * One local calendar day in the seven-day history.
 *
 * [entryCount] distinguishes a day with no Food entries from a day whose
 * entries happen to total zero calories.
 */
data class DailyTotal(
    val date: LocalDate,
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val entryCount: Int = 0,
) {
    val hasEntries: Boolean
        get() = entryCount > 0
}
