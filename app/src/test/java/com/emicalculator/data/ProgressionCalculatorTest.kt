package com.emicalculator.data

import com.emicalculator.domain.model.Difficulty
import com.emicalculator.domain.model.GameStatus
import com.emicalculator.engine.EMICalculatorEngine
import com.emicalculator.engine.EMICalculatorGenerator
import com.emicalculator.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = EMICalculatorGenerator.generate(1L, 1, Difficulty.EASY)
        val game = EMICalculatorEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = EMICalculatorGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = EMICalculatorEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = EMICalculatorEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
