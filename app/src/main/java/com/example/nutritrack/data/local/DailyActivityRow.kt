package com.example.nutritrack.data.local

/** One aggregated day returned by [ActivityDao.observeDailyActivityTotals]. */
data class DailyActivityRow(
    val day: String,
    val minutes: Int,
    val caloriesBurned: Int,
    val activityCount: Int,
)
