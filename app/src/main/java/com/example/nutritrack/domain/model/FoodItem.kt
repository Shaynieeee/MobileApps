package com.example.nutritrack.domain.model

/**
 * A food known to the app. All nutrition values are per 100 g so that the
 * logged portion can be scaled consistently.
 */
data class FoodItem(
    val id: String,
    val name: String,
    val brand: String?,
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
)
