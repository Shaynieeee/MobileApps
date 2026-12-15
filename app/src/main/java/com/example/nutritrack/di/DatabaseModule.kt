package com.example.nutritrack.di

import android.content.Context
import androidx.room.Room
import com.example.nutritrack.data.local.ActivityDao
import com.example.nutritrack.data.local.DailyNoteDao
import com.example.nutritrack.data.local.FoodEntryDao
import com.example.nutritrack.data.local.NutriTrackDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NutriTrackDatabase =
        Room.databaseBuilder(
            context,
            NutriTrackDatabase::class.java,
            "nutritrack.db",
        )
            .addMigrations(
                NutriTrackDatabase.MIGRATION_1_2,
                NutriTrackDatabase.MIGRATION_2_3,
            )
            .build()

    @Provides
    fun provideFoodEntryDao(database: NutriTrackDatabase): FoodEntryDao =
        database.foodEntryDao()

    @Provides
    fun provideDailyNoteDao(database: NutriTrackDatabase): DailyNoteDao =
        database.dailyNoteDao()

    @Provides
    fun provideActivityDao(database: NutriTrackDatabase): ActivityDao =
        database.activityDao()
}
