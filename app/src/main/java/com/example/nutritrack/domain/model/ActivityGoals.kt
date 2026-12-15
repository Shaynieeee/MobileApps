package com.example.nutritrack.domain.model

/**
 * Daily activity targets. Kept as a constant default alongside
 * [NutritionGoals] until goals become configurable.
 */
data class ActivityGoals(
    val dailyCaloriesBurned: Int = 500,
)
