package com.example.nutritrack.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activities",
    indices = [Index(value = ["loggedAtEpochMillis"])],
)
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val loggedAtEpochMillis: Long,
)
