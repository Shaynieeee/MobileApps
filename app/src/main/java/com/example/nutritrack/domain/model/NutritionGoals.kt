package com.example.nutritrack.domain.model

/**
 * Placeholder daily targets. In a production app these would be configurable
 * and persisted (for example with DataStore); they are constants here so the
 * scaffold stays focused on the tracking flow.
 */
data class NutritionGoals(
    val calories: Int = 2_000,
    val proteinGrams: Int = 150,
    val carbsGrams: Int = 250,
    val fatGrams: Int = 70,
)
