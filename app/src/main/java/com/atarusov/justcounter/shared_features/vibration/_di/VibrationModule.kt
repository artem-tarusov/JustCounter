package com.atarusov.justcounter.shared_features.vibration._di

import com.atarusov.justcounter.shared_features.vibration.data.VibrationRepository
import com.atarusov.justcounter.shared_features.vibration.data.VibrationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class VibrationModule {
    @Binds
    @Singleton
    abstract fun bindRepository(repository: VibrationRepositoryImpl): VibrationRepository
}
