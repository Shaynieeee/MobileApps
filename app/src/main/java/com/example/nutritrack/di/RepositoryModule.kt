package com.example.nutritrack.di

import com.example.nutritrack.data.repository.ActivityRepository
import com.example.nutritrack.data.repository.ActivityRepositoryImpl
import com.example.nutritrack.data.repository.FoodRepository
import com.example.nutritrack.data.repository.FoodRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFoodRepository(impl: FoodRepositoryImpl): FoodRepository

    @Binds
    @Singleton
    abstract fun bindActivityRepository(impl: ActivityRepositoryImpl): ActivityRepository
}
