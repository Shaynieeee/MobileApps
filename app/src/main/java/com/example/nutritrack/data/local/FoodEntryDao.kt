package com.example.nutritrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodEntryDao {

    @Query(
        """
        SELECT * FROM food_entries
        WHERE loggedAtEpochMillis >= :startInclusive
          AND loggedAtEpochMillis < :endExclusive
        ORDER BY loggedAtEpochMillis DESC
        """,
    )
    fun observeEntriesBetween(
        startInclusive: Long,
        endExclusive: Long,
    ): Flow<List<FoodEntryEntity>>

    /**
     * Groups entries into local calendar days. SQLite's `localtime` modifier
     * uses the device timezone, matching how the repository computes the
     * window boundaries.
     */
    @Query(
        """
        SELECT strftime('%Y-%m-%d', loggedAtEpochMillis / 1000, 'unixepoch', 'localtime') AS day,
               SUM(calories) AS calories,
               SUM(protein) AS protein,
               SUM(carbs) AS carbs,
               SUM(fat) AS fat,
               COUNT(*) AS entryCount
        FROM food_entries
        WHERE loggedAtEpochMillis >= :startInclusive
          AND loggedAtEpochMillis < :endExclusive
        GROUP BY day
        ORDER BY day ASC
        """,
    )
    fun observeDailyTotals(
        startInclusive: Long,
        endExclusive: Long,
    ): Flow<List<DailyTotalRow>>

    @Insert
    suspend fun insert(entry: FoodEntryEntity): Long

    @Query("DELETE FROM food_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}
