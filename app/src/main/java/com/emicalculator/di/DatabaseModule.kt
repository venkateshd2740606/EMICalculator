package com.emicalculator.di

import android.content.Context
import androidx.room.Room
import com.emicalculator.data.local.database.EMICalculatorDatabase
import com.emicalculator.data.local.database.dao.AchievementDao
import com.emicalculator.data.local.database.dao.ChallengeDao
import com.emicalculator.data.local.database.dao.EconomyDao
import com.emicalculator.data.local.database.dao.GameDao
import com.emicalculator.data.local.database.dao.ProfileDao
import com.emicalculator.data.local.database.dao.StatsDao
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
    fun provideDatabase(@ApplicationContext context: Context): EMICalculatorDatabase =
        Room.databaseBuilder(context, EMICalculatorDatabase::class.java, "emicalculator.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: EMICalculatorDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: EMICalculatorDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: EMICalculatorDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: EMICalculatorDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: EMICalculatorDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: EMICalculatorDatabase): ProfileDao = db.profileDao()
}
