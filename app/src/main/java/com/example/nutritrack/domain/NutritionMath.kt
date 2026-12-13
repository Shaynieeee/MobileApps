package com.example.nutritrack.domain

import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.model.NutritionTotals

fun List<FoodEntry>.toNutritionTotals(): NutritionTotals =
    fold(NutritionTotals()) { totals, entry ->
        NutritionTotals(
            calories = totals.calories + entry.calories,
            protein = totals.protein + entry.protein,
            carbs = totals.carbs + entry.carbs,
            fat = totals.fat + entry.fat,
        )
    }
