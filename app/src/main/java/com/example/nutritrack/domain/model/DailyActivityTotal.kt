package com.example.nutritrack.domain.model

import java.time.LocalDate

/**
 * One local calendar day in the seven-day weekly activity summary.
 *
 * [activityCount] distinguishes a day with no activities from one whose
 * logged activities happen to sum to zero.
 */
data class DailyActivityTotal(
    val date: LocalDate,
    val minutes: Int = 0,
    val caloriesBurned: Int = 0,
    val activityCount: Int = 0,
) {
    val isActive: Boolean
        get() = activityCount > 0
}
