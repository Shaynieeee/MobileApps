package com.example.nutritrack.data.repository

import com.example.nutritrack.domain.model.DailyTotal
import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.model.FoodItem
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface FoodRepository {

    /** Emits the entries logged on [date], newest first. */
    fun observeEntries(date: LocalDate): Flow<List<FoodEntry>>

    /**
     * Emits one [DailyTotal] per calendar day from [startDate] up to
     * [endDateExclusive], including days with no entries.
     */
    fun observeDailyTotals(
        startDate: LocalDate,
        endDateExclusive: LocalDate,
    ): Flow<List<DailyTotal>>

    /** Emits the Daily note for [date], or null when the day has none. */
    fun observeDailyNote(date: LocalDate): Flow<String?>

    /** Scales [food] to [grams] and stores it in today's diary. */
    suspend fun addEntry(food: FoodItem, grams: Double)

    suspend fun deleteEntry(entry: FoodEntry)

    /** Saves the trimmed note, or removes the note when it is empty. */
    suspend fun saveDailyNote(date: LocalDate, text: String)

    /** Searches Open Food Facts. Wraps network and parsing failures in [Result]. */
    suspend fun searchFoods(query: String): Result<List<FoodItem>>
}
