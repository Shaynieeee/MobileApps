package com.example.nutritrack.ui.home

import androidx.compose.runtime.Immutable
import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.model.NutritionGoals
import com.example.nutritrack.domain.model.NutritionTotals
import kotlin.math.roundToInt

@Immutable
data class HomeUiState(
    val dateLabel: String = "",
    val entries: List<FoodEntry> = emptyList(),
    val totals: NutritionTotals = NutritionTotals(),
    val goals: NutritionGoals = NutritionGoals(),
    val hasError: Boolean = false,
) {
    val remainingCalories: Int
        get() = (goals.calories - totals.calories).roundToInt().coerceAtLeast(0)

    val calorieProgress: Float
        get() = totals.calories.progressAgainst(goals.calories)

    val proteinProgress: Float
        get() = totals.protein.progressAgainst(goals.proteinGrams)

    val carbsProgress: Float
        get() = totals.carbs.progressAgainst(goals.carbsGrams)

    val fatProgress: Float
        get() = totals.fat.progressAgainst(goals.fatGrams)
}

private fun Double.progressAgainst(goal: Int): Float =
    if (goal <= 0) 0f else (this / goal).toFloat().coerceIn(0f, 1f)
