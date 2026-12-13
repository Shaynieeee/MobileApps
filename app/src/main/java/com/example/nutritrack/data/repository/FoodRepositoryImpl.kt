package com.example.nutritrack.data.repository

import com.example.nutritrack.data.local.DailyNoteDao
import com.example.nutritrack.data.local.DailyNoteEntity
import com.example.nutritrack.data.local.DailyTotalRow
import com.example.nutritrack.data.local.FoodEntryDao
import com.example.nutritrack.data.local.FoodEntryEntity
import com.example.nutritrack.data.remote.OpenFoodFactsApi
import com.example.nutritrack.data.remote.toFoodItemOrNull
import com.example.nutritrack.domain.fillMissingDays
import com.example.nutritrack.domain.model.DailyTotal
import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.model.FoodItem
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FoodRepositoryImpl @Inject constructor(
    private val foodEntryDao: FoodEntryDao,
    private val dailyNoteDao: DailyNoteDao,
    private val openFoodFactsApi: OpenFoodFactsApi,
) : FoodRepository {

    override fun observeEntries(date: LocalDate): Flow<List<FoodEntry>> {
        val zone = ZoneId.systemDefault()
        val startInclusive = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endExclusive = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return foodEntryDao.observeEntriesBetween(startInclusive, endExclusive)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun observeDailyTotals(
        startDate: LocalDate,
        endDateExclusive: LocalDate,
    ): Flow<List<DailyTotal>> {
        val zone = ZoneId.systemDefault()
        val startInclusive = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val endExclusive = endDateExclusive.atStartOfDay(zone).toInstant().toEpochMilli()
        val dayCount = ChronoUnit.DAYS.between(startDate, endDateExclusive).toInt()
        return foodEntryDao.observeDailyTotals(startInclusive, endExclusive)
            .map { rows -> rows.map { it.toDomain() }.fillMissingDays(startDate, dayCount) }
    }

    override fun observeDailyNote(date: LocalDate): Flow<String?> =
        dailyNoteDao.observeNote(date.toString())

    override suspend fun addEntry(food: FoodItem, grams: Double) {
        require(grams > 0.0) { "grams must be positive, was $grams" }
        val factor = grams / PER_100_GRAMS
        foodEntryDao.insert(
            FoodEntryEntity(
                name = food.name,
                brand = food.brand,
                grams = grams,
                calories = food.caloriesPer100g * factor,
                protein = food.proteinPer100g * factor,
                carbs = food.carbsPer100g * factor,
                fat = food.fatPer100g * factor,
                loggedAtEpochMillis = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun deleteEntry(entry: FoodEntry) {
        foodEntryDao.deleteById(entry.id)
    }

    override suspend fun saveDailyNote(date: LocalDate, text: String) {
        val day = date.toString()
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            dailyNoteDao.delete(day)
        } else {
            dailyNoteDao.upsert(
                DailyNoteEntity(
                    day = day,
                    note = trimmed,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
        }
    }

    override suspend fun searchFoods(query: String): Result<List<FoodItem>> {
        val trimmed = query.trim()
        if (trimmed.length < MIN_QUERY_LENGTH) return Result.success(emptyList())

        return try {
            val foods = openFoodFactsApi.searchFoods(trimmed)
                .hits
                .mapNotNull { it.toFoodItemOrNull() }
                .distinctBy { it.id }
            Result.success(foods)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    private companion object {
        const val PER_100_GRAMS = 100.0
        const val MIN_QUERY_LENGTH = 2
    }
}

private fun FoodEntryEntity.toDomain(): FoodEntry = FoodEntry(
    id = id,
    name = name,
    brand = brand,
    grams = grams,
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat,
    loggedAtEpochMillis = loggedAtEpochMillis,
)

private fun DailyTotalRow.toDomain(): DailyTotal = DailyTotal(
    date = LocalDate.parse(day),
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat,
    entryCount = entryCount,
)
