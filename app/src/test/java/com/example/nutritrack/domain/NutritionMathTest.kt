package com.example.nutritrack.domain

import com.example.nutritrack.domain.model.FoodEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class NutritionMathTest {

    @Test
    fun `sums calories and macros across entries`() {
        val entries = listOf(
            entry(calories = 250.0, protein = 10.0, carbs = 30.0, fat = 8.0),
            entry(calories = 100.0, protein = 5.0, carbs = 12.0, fat = 2.0),
        )

        val totals = entries.toNutritionTotals()

        assertEquals(350.0, totals.calories, DELTA)
        assertEquals(15.0, totals.protein, DELTA)
        assertEquals(42.0, totals.carbs, DELTA)
        assertEquals(10.0, totals.fat, DELTA)
    }

    @Test
    fun `empty log produces zero totals`() {
        val totals = emptyList<FoodEntry>().toNutritionTotals()

        assertEquals(0.0, totals.calories, DELTA)
        assertEquals(0.0, totals.protein, DELTA)
        assertEquals(0.0, totals.carbs, DELTA)
        assertEquals(0.0, totals.fat, DELTA)
    }

    private fun entry(
        calories: Double,
        protein: Double,
        carbs: Double,
        fat: Double,
    ) = FoodEntry(
        id = 1,
        name = "Test food",
        brand = null,
        grams = 100.0,
        calories = calories,
        protein = protein,
        carbs = carbs,
        fat = fat,
        loggedAtEpochMillis = 0L,
    )

    private companion object {
        const val DELTA = 0.001
    }
}
