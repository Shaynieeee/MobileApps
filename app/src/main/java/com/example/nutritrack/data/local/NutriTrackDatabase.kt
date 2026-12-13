package com.example.nutritrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FoodEntryEntity::class, DailyNoteEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class NutriTrackDatabase : RoomDatabase() {
    abstract fun foodEntryDao(): FoodEntryDao
    abstract fun dailyNoteDao(): DailyNoteDao

    companion object {
        /** Adds the daily note table without touching existing food entries. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_notes` (
                        `day` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `updatedAtEpochMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`day`)
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}
