package com.example.nutritrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {

    @Query(
        """
        SELECT * FROM activities
        WHERE loggedAtEpochMillis >= :startInclusive
          AND loggedAtEpochMillis < :endExclusive
        ORDER BY loggedAtEpochMillis DESC
        """,
    )
    fun observeActivitiesBetween(
        startInclusive: Long,
        endExclusive: Long,
    ): Flow<List<ActivityEntity>>

    @Query(
        """
        SELECT strftime('%Y-%m-%d', loggedAtEpochMillis / 1000, 'unixepoch', 'localtime') AS day,
               SUM(durationMinutes) AS minutes,
               SUM(caloriesBurned) AS caloriesBurned,
               COUNT(*) AS activityCount
        FROM activities
        WHERE loggedAtEpochMillis >= :startInclusive
          AND loggedAtEpochMillis < :endExclusive
        GROUP BY day
        ORDER BY day ASC
        """,
    )
    fun observeDailyActivityTotals(
        startInclusive: Long,
        endExclusive: Long,
    ): Flow<List<DailyActivityRow>>

    @Insert
    suspend fun insert(activity: ActivityEntity): Long

    @Query("DELETE FROM activities WHERE id = :id")
    suspend fun deleteById(id: Long)
}
