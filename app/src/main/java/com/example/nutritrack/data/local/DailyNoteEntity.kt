package com.example.nutritrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A free-text note attached to one local calendar day.
 *
 * [day] is an ISO-8601 local date (`yyyy-MM-dd`), which keeps the primary key
 * readable and sorts chronologically.
 */
@Entity(tableName = "daily_notes")
data class DailyNoteEntity(
    @PrimaryKey
    val day: String,
    val note: String,
    val updatedAtEpochMillis: Long,
)
