package com.example.nutritrack.domain.model

/** A portion of food logged into the diary, already scaled to [grams]. */
data class FoodEntry(
    val id: Long,
    val name: String,
    val brand: String?,
    val grams: Double,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val loggedAtEpochMillis: Long,
)
