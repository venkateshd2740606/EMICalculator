package com.emicalculator.di

import com.emicalculator.data.repository.ChallengeRepositoryImpl
import com.emicalculator.data.repository.GameRepositoryImpl
import com.emicalculator.data.repository.PreferencesRepositoryImpl
import com.emicalculator.data.repository.ProgressionRepositoryImpl
import com.emicalculator.domain.repository.ChallengeRepository
import com.emicalculator.domain.repository.GameRepository
import com.emicalculator.domain.repository.PreferencesRepository
import com.emicalculator.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
