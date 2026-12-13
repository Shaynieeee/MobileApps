package com.example.nutritrack.data.local

/** One aggregated day returned by [FoodEntryDao.observeDailyTotals]. */
data class DailyTotalRow(
    val day: String,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val entryCount: Int,
)
