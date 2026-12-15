package com.example.nutritrack.data.repository

import com.example.nutritrack.domain.model.Activity
import com.example.nutritrack.domain.model.DailyActivityTotal
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface ActivityRepository {

    /** Emits the activities logged on [date], newest first. */
    fun observeActivities(date: LocalDate): Flow<List<Activity>>

    /**
     * Emits one [DailyActivityTotal] per calendar day from [startDate] up to
     * [endDateExclusive], including days with no activities.
     */
    fun observeDailyActivityTotals(
        startDate: LocalDate,
        endDateExclusive: LocalDate,
    ): Flow<List<DailyActivityTotal>>

    /** Stores an activity in today's list and returns its new id. */
    suspend fun addActivity(name: String, durationMinutes: Int, caloriesBurned: Int): Long

    suspend fun deleteActivity(activity: Activity)
}
