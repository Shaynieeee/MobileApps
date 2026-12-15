package com.example.nutritrack.data.repository

import com.example.nutritrack.data.local.ActivityDao
import com.example.nutritrack.data.local.ActivityEntity
import com.example.nutritrack.data.local.DailyActivityRow
import com.example.nutritrack.domain.fillMissingActivityDays
import com.example.nutritrack.domain.model.Activity
import com.example.nutritrack.domain.model.DailyActivityTotal
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ActivityRepositoryImpl @Inject constructor(
    private val activityDao: ActivityDao,
) : ActivityRepository {

    override fun observeActivities(date: LocalDate): Flow<List<Activity>> {
        val zone = ZoneId.systemDefault()
        val startInclusive = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endExclusive = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return activityDao.observeActivitiesBetween(startInclusive, endExclusive)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun observeDailyActivityTotals(
        startDate: LocalDate,
        endDateExclusive: LocalDate,
    ): Flow<List<DailyActivityTotal>> {
        val zone = ZoneId.systemDefault()
        val startInclusive = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val endExclusive = endDateExclusive.atStartOfDay(zone).toInstant().toEpochMilli()
        val dayCount = ChronoUnit.DAYS.between(startDate, endDateExclusive).toInt()
        return activityDao.observeDailyActivityTotals(startInclusive, endExclusive)
            .map { rows -> rows.map { it.toDomain() }.fillMissingActivityDays(startDate, dayCount) }
    }

    override suspend fun addActivity(
        name: String,
        durationMinutes: Int,
        caloriesBurned: Int,
    ): Long {
        val trimmedName = name.trim()
        require(trimmedName.isNotEmpty()) { "activity name must not be blank" }
        require(durationMinutes > 0) { "durationMinutes must be positive, was $durationMinutes" }
        require(caloriesBurned > 0) { "caloriesBurned must be positive, was $caloriesBurned" }
        return activityDao.insert(
            ActivityEntity(
                name = trimmedName,
                durationMinutes = durationMinutes,
                caloriesBurned = caloriesBurned,
                loggedAtEpochMillis = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun deleteActivity(activity: Activity) {
        activityDao.deleteById(activity.id)
    }
}

private fun ActivityEntity.toDomain(): Activity = Activity(
    id = id,
    name = name,
    durationMinutes = durationMinutes,
    caloriesBurned = caloriesBurned,
    loggedAtEpochMillis = loggedAtEpochMillis,
)

private fun DailyActivityRow.toDomain(): DailyActivityTotal = DailyActivityTotal(
    date = LocalDate.parse(day),
    minutes = minutes,
    caloriesBurned = caloriesBurned,
    activityCount = activityCount,
)
