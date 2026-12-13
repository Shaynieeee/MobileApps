package com.example.nutritrack.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response from the Open Food Facts Search-a-licious API:
 * https://search.openfoodfacts.org/search
 */
@Serializable
data class OpenFoodFactsSearchResponse(
    val hits: List<OpenFoodFactsSearchHit> = emptyList(),
)

@Serializable
data class OpenFoodFactsSearchHit(
    val code: String? = null,
    @SerialName("product_name")
    val productName: String? = null,
    @SerialName("product_name_en")
    val productNameEn: String? = null,
    /** Nullable: Search-a-licious returns null for products with no brand. */
    val brands: List<String>? = null,
    val nutriments: OpenFoodFactsNutriments? = null,
)

@Serializable
data class OpenFoodFactsNutriments(
    @SerialName("energy-kcal_100g")
    val energyKcal100g: Double? = null,
    @SerialName("energy-kj_100g")
    val energyKj100g: Double? = null,
    @SerialName("proteins_100g")
    val proteins100g: Double? = null,
    @SerialName("carbohydrates_100g")
    val carbohydrates100g: Double? = null,
    @SerialName("fat_100g")
    val fat100g: Double? = null,
)
