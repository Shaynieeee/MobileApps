package com.example.nutritrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyNoteDao {

    @Query("SELECT note FROM daily_notes WHERE day = :day")
    fun observeNote(day: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: DailyNoteEntity)

    @Query("DELETE FROM daily_notes WHERE day = :day")
    suspend fun delete(day: String)
}
