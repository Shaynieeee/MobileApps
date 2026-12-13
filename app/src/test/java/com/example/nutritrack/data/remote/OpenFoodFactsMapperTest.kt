package com.example.nutritrack.data.remote

import com.example.nutritrack.data.remote.dto.OpenFoodFactsNutriments
import com.example.nutritrack.data.remote.dto.OpenFoodFactsSearchHit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenFoodFactsMapperTest {

    @Test
    fun `uses kcal when present`() {
        val item = requireNotNull(
            hit(
                nutriments = OpenFoodFactsNutriments(
                    energyKcal100g = 52.0,
                    proteins100g = 0.3,
                    carbohydrates100g = 14.0,
                    fat100g = 0.2,
                ),
            ).toFoodItemOrNull(),
        )

        assertEquals(52.0, item.caloriesPer100g, DELTA)
        assertEquals(0.3, item.proteinPer100g, DELTA)
        assertEquals(14.0, item.carbsPer100g, DELTA)
        assertEquals(0.2, item.fatPer100g, DELTA)
    }

    @Test
    fun `falls back to kilojoules when kcal is missing`() {
        val item = requireNotNull(
            hit(
                nutriments = OpenFoodFactsNutriments(energyKj100g = 418.4),
            ).toFoodItemOrNull(),
        )

        assertEquals(100.0, item.caloriesPer100g, DELTA)
    }

    @Test
    fun `drops hits without a name`() {
        val item = hit(productName = null).toFoodItemOrNull()

        assertNull(item)
    }

    @Test
    fun `drops hits without usable energy`() {
        val item = hit(
            nutriments = OpenFoodFactsNutriments(energyKcal100g = 0.0),
        ).toFoodItemOrNull()

        assertNull(item)
    }

    @Test
    fun `strips language prefix from the first brand`() {
        val item = requireNotNull(
            hit(brands = listOf("xx:Chobani", "xx:Other Brand")).toFoodItemOrNull(),
        )

        assertEquals("Chobani", item.brand)
    }

    @Test
    fun `keeps a brand without a language prefix`() {
        val item = requireNotNull(
            hit(brands = listOf("Acme Foods")).toFoodItemOrNull(),
        )

        assertEquals("Acme Foods", item.brand)
    }

    @Test
    fun `returns null brand when brands are absent`() {
        val item = requireNotNull(
            hit(brands = emptyList()).toFoodItemOrNull(),
        )

        assertNull(item.brand)
    }

    @Test
    fun `handles null brands from the API`() {
        val item = requireNotNull(
            hit(brands = null).toFoodItemOrNull(),
        )

        assertNull(item.brand)
    }

    @Test
    fun `falls back to the English product name`() {
        val item = requireNotNull(
            hit(productName = null).copy(productNameEn = "English name").toFoodItemOrNull(),
        )

        assertEquals("English name", item.name)
    }

    private fun hit(
        productName: String? = "Greek yogurt",
        brands: List<String>? = listOf("xx:Acme"),
        nutriments: OpenFoodFactsNutriments? = OpenFoodFactsNutriments(energyKcal100g = 59.0),
    ) = OpenFoodFactsSearchHit(
        code = "1234567890",
        productName = productName,
        brands = brands,
        nutriments = nutriments,
    )

    private companion object {
        const val DELTA = 0.001
    }
}
