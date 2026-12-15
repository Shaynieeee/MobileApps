package com.example.nutritrack.domain.model

/** One logged activity, such as a workout, with its duration and calories burned. */
data class Activity(
    val id: Long,
    val name: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val loggedAtEpochMillis: Long,
)
