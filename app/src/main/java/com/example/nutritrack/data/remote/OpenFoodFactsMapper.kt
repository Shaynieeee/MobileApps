package com.example.nutritrack.data.remote

import com.example.nutritrack.data.remote.dto.OpenFoodFactsSearchHit
import com.example.nutritrack.domain.model.FoodItem

private const val KILOJOULES_PER_KILOCALORIE = 4.184

/**
 * Converts an Open Food Facts search hit into a [FoodItem], or returns null
 * when it cannot be logged meaningfully (no name or no usable energy value).
 */
fun OpenFoodFactsSearchHit.toFoodItemOrNull(): FoodItem? {
    val nutriments = nutriments ?: return null
    val name = productName?.trim().orEmpty()
        .ifEmpty { productNameEn?.trim().orEmpty() }
    if (name.isEmpty()) return null

    val caloriesPer100g = nutriments.energyKcal100g
        ?: nutriments.energyKj100g?.div(KILOJOULES_PER_KILOCALORIE)
    if (caloriesPer100g == null || caloriesPer100g <= 0.0) return null

    val firstBrand = brands?.firstOrNull()

    return FoodItem(
        id = code?.takeIf { it.isNotBlank() } ?: "$name|${firstBrand.orEmpty()}",
        name = name,
        brand = firstBrand
            ?.toDisplayBrand()
            ?.takeIf { it.isNotEmpty() },
        caloriesPer100g = caloriesPer100g,
        proteinPer100g = nutriments.proteins100g ?: 0.0,
        carbsPer100g = nutriments.carbohydrates100g ?: 0.0,
        fatPer100g = nutriments.fat100g ?: 0.0,
    )
}

/**
 * Search-a-licious returns brand tags such as `"xx:Chobani"` or `"en:Acme"`.
 * Strip a short language prefix to get the display name.
 */
private fun String.toDisplayBrand(): String {
    val trimmed = trim()
    val prefix = trimmed.substringBefore(':', missingDelimiterValue = "")
    val display = if (prefix.length in 2..3) trimmed.substringAfter(':').trim() else trimmed
    return display
}
