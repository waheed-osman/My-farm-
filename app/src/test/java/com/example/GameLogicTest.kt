package com.example

import com.example.game.CropId
import com.example.game.CropsData
import com.example.game.GameLogic
import com.example.game.PestRiskLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameLogicTest {

    @Test
    fun basilProtectsAdjacentCornAndBoostsYield() {
        var state = GameLogic.createInitialState()
        // Plant Corn at plot 5 (row 1, col 1)
        state = GameLogic.plantSeed(state, 5, CropId.CORN).newState
        val withoutBasil = GameLogic.evaluatePlotSynergy(state.plots[5], state.plots)
        assertFalse(withoutBasil.isPestProtected)
        assertEquals(PestRiskLevel.WARNING, withoutBasil.pestRiskLevel)

        // Plant Basil at plot 6 (row 1, col 2 — adjacent right)
        state = GameLogic.plantSeed(state, 6, CropId.BASIL).newState
        val withBasil = GameLogic.evaluatePlotSynergy(state.plots[5], state.plots)
        assertTrue(withBasil.isPestProtected)
        assertTrue(withBasil.hasPositiveSynergy)
        assertEquals(PestRiskLevel.NONE, withBasil.pestRiskLevel)
        assertEquals(1.20f, withBasil.yieldMultiplier, 0.001f)
    }

    @Test
    fun beansRestoreFertilityToSelfAndAdjacentPlotsOnHarvest() {
        var state = GameLogic.createInitialState()
        // Lower fertility on plot 0 and plot 1 to test restoration
        val loweredPlots = state.plots.toMutableList()
        loweredPlots[0] = loweredPlots[0].copy(fertility = 50, moisture = 90)
        loweredPlots[1] = loweredPlots[1].copy(fertility = 50, moisture = 90)
        loweredPlots[4] = loweredPlots[4].copy(fertility = 50, moisture = 90)
        state = state.copy(plots = loweredPlots)

        state = GameLogic.plantSeed(state, 0, CropId.BEANS).newState
        state = GameLogic.plantSeed(state, 1, CropId.TOMATO).newState
        val beansGrowthDays = CropsData.get(CropId.BEANS).growthDays
        repeat(beansGrowthDays) {
            state = GameLogic.advanceDay(state, Random(42))
        }

        val harvestOutcome = GameLogic.harvestPlot(state, 0)
        val after = harvestOutcome.newState

        assertEquals(65, after.plots[0].fertility)
        assertEquals(65, after.plots[1].fertility)
        assertEquals(71, after.plots[4].fertility) // 50 + 6 (3 resting days) + 15 (Beans bonus)
    }

    @Test
    fun tomatoLowersFertilitySlightlyOnHarvest() {
        var state = GameLogic.createInitialState()
        val initialPlots = state.plots.toMutableList()
        initialPlots[0] = initialPlots[0].copy(fertility = 80, moisture = 90)
        state = state.copy(plots = initialPlots)

        state = GameLogic.plantSeed(state, 0, CropId.TOMATO).newState
        repeat(CropsData.get(CropId.TOMATO).growthDays) {
            state = GameLogic.advanceDay(state, Random(1))
        }
        val after = GameLogic.harvestPlot(state, 0).newState
        assertEquals(70, after.plots[0].fertility)
    }
}
