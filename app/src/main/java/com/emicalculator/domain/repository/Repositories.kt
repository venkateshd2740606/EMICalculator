package com.emicalculator.domain.repository

import com.emicalculator.domain.model.Achievement
import com.emicalculator.domain.model.ChallengeRecord
import com.emicalculator.domain.model.ChallengeType
import com.emicalculator.domain.model.EMICalculatorGame
import com.emicalculator.domain.model.EMICalculatorLevel
import com.emicalculator.domain.model.Difficulty
import com.emicalculator.domain.model.EconomyState
import com.emicalculator.domain.model.PuzzleProfile
import com.emicalculator.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): EMICalculatorGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): EMICalculatorGame
    suspend fun createTutorialGame(tutorialIndex: Int): EMICalculatorGame?
    suspend fun createEndlessGame(wave: Int): EMICalculatorGame
    suspend fun saveGame(game: EMICalculatorGame): Long
    suspend fun getGame(gameId: Long): EMICalculatorGame?
    suspend fun getInProgressGame(): EMICalculatorGame?
    fun observeInProgressGame(): Flow<EMICalculatorGame?>
    suspend fun completeGame(game: EMICalculatorGame): EMICalculatorGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): EMICalculatorLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): EMICalculatorGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: EMICalculatorGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: EMICalculatorGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.emicalculator.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.emicalculator.domain.model.UserPreferences) -> com.emicalculator.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
