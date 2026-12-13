package com.example.nutritrack.data.remote

import com.example.nutritrack.data.remote.dto.OpenFoodFactsSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Open Food Facts' Search-a-licious endpoint. The older `/cgi/search.pl` and
 * `/api/v2/search` endpoints now return an account wall, so this API is used
 * for free-text food search.
 */
interface OpenFoodFactsApi {

    @GET("search")
    suspend fun searchFoods(
        @Query("q") query: String,
        @Query("page_size") pageSize: Int = PAGE_SIZE,
        @Query("fields") fields: String = PRODUCT_FIELDS,
    ): OpenFoodFactsSearchResponse

    companion object {
        const val BASE_URL = "https://search.openfoodfacts.org/"

        private const val PAGE_SIZE = 20
        private const val PRODUCT_FIELDS = "code,product_name,product_name_en,brands,nutriments"
    }
}
