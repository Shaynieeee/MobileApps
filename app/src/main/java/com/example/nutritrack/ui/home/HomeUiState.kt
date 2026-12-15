package com.example.nutritrack.ui.home

import androidx.compose.runtime.Immutable
import com.example.nutritrack.domain.model.Activity
import com.example.nutritrack.domain.model.ActivityGoals
import com.example.nutritrack.domain.model.DailyActivityTotal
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
    val activities: List<Activity> = emptyList(),
    val weekDays: List<DailyActivityTotal> = emptyList(),
    val activityGoals: ActivityGoals = ActivityGoals(),
    val isSavingActivity: Boolean = false,
    val hasActivityError: Boolean = false,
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

    val burnedToday: Int
        get() = activities.sumOf { it.caloriesBurned }

    val activeMinutesToday: Int
        get() = activities.sumOf { it.durationMinutes }

    val burnGoal: Int
        get() = activityGoals.dailyCaloriesBurned

    val burnProgress: Float
        get() = if (burnGoal <= 0) 0f else (burnedToday.toFloat() / burnGoal).coerceIn(0f, 1f)

    val burnedRemaining: Int
        get() = (burnGoal - burnedToday).coerceAtLeast(0)

    val burnGoalMet: Boolean
        get() = burnGoal > 0 && burnedToday >= burnGoal

    val weeklyActiveDays: Int
        get() = weekDays.count { it.isActive }

    val weeklyMinutes: Int
        get() = weekDays.sumOf { it.minutes }

    val weeklyBurned: Int
        get() = weekDays.sumOf { it.caloriesBurned }

    val weeklyMaxBurned: Int
        get() = weekDays.maxOfOrNull { it.caloriesBurned } ?: 0
}

private fun Double.progressAgainst(goal: Int): Float =
    if (goal <= 0) 0f else (this / goal).toFloat().coerceIn(0f, 1f)
