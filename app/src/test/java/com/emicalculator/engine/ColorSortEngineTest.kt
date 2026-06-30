package com.emicalculator.engine

import com.emicalculator.domain.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EMICalculatorEngineTest {

    @Test
    fun tutorialLevel_isValidAndSolvable() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(EMICalculatorEngine.validateLevel(level))
    }

    @Test
    fun pour_updatesTubeState() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = EMICalculatorEngine.createInitialGame(level)
        assertTrue(EMICalculatorEngine.canPour(game, 0, 2))
        game = EMICalculatorEngine.pour(game, 0, 2)
        assertEquals(1, game.moves)
        assertTrue(game.tubes[2].isNotEmpty())
    }

    @Test
    fun solveTutorial_completesGame() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = EMICalculatorEngine.createInitialGame(level)
        val solution = EMICalculatorEngine.solve(game)!!
        solution.forEach { (from, to) ->
            game = EMICalculatorEngine.pour(game, from, to)
        }
        assertTrue(EMICalculatorEngine.isWon(game))
    }

    @Test
    fun generatedLevel_isValid() {
        val level = EMICalculatorGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(EMICalculatorEngine.validateLevel(level))
    }

    @Test
    fun tubeSelection_poursWhenSecondTubeSelected() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = EMICalculatorEngine.createInitialGame(level)
        game = EMICalculatorEngine.onTubeSelected(game, 0)
        assertEquals(0, game.selectedTubeId)
        game = EMICalculatorEngine.onTubeSelected(game, 2)
        assertEquals(1, game.moves)
    }

    @Test
    fun generator_sameSeed_producesSameLevel() {
        val a = EMICalculatorGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = EMICalculatorGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.initialTubes, b.initialTubes)
    }
}
