package com.example

import com.example.game.AnimalType
import com.example.game.CropId
import com.example.game.CropsData
import com.example.game.GameLogic
import com.example.game.ProductId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameLogicTest {

    @Test
    fun starterFarmHas12UnlockedPlotsAndExpandablePlots() {
        val state = GameLogic.createInitialState(0L)
        assertEquals(12, state.plots.count { it.isUnlocked })
        assertEquals(8, state.plots.count { !it.isUnlocked })
    }

    @Test
    fun plantingAndRealTimeHarvestAddsCropToBarnAndXp() {
        var state = GameLogic.createInitialState(0L)
        val initialWheat = state.barn.cropCount(CropId.WHEAT)
        state = GameLogic.plantCrop(state, 0, CropId.WHEAT).newState
        assertFalse(GameLogic.isPlotReady(state.plots[0]))

        val duration = CropsData.crop(CropId.WHEAT).growthDurationSec
        state = GameLogic.advanceTimers(state, duration, wanderAnimals = false, random = Random(1))
        assertTrue(GameLogic.isPlotReady(state.plots[0]))

        val harvested = GameLogic.harvestPlot(state, 0).newState
        assertEquals(initialWheat + 1, harvested.barn.cropCount(CropId.WHEAT))
        assertEquals(1, harvested.totalHarvested)
        assertTrue(harvested.xp > 0)
    }

    @Test
    fun feedingAndCollectingFromCowProducesMilkAndSellsForCoins() {
        var state = GameLogic.createInitialState(0L)
        val cow = state.animals.first { it.type == AnimalType.COW }
        val cornBefore = state.barn.cropCount(CropId.CORN)
        assertTrue(cornBefore >= 1)

        // Feed cow with Corn
        state = GameLogic.interactWithAnimal(state, cow.id).newState
        assertEquals(cornBefore - 1, state.barn.cropCount(CropId.CORN))
        assertTrue(state.animals.first { it.id == cow.id }.isFed)

        // Advance time until milk is ready
        val milkSec = CropsData.animal(AnimalType.COW).productionDurationSec
        state = GameLogic.advanceTimers(state, milkSec, wanderAnimals = false, random = Random(2))
        assertTrue(GameLogic.isAnimalReady(state.animals.first { it.id == cow.id }))

        // Collect milk
        state = GameLogic.interactWithAnimal(state, cow.id).newState
        assertEquals(1, state.barn.productCount(ProductId.MILK))

        // Sell milk from Barn
        val coinsBeforeSell = state.coins
        state = GameLogic.sellProductFromBarn(state, ProductId.MILK, sellAll = true).newState
        assertEquals(0, state.barn.productCount(ProductId.MILK))
        assertEquals(coinsBeforeSell + CropsData.animal(AnimalType.COW).productSellPrice, state.coins)
    }

    @Test
    fun unlockingLockedPlotExpandsFarm() {
        val state = GameLogic.createInitialState(0L).copy(coins = 200)
        val lockedPlot = state.plots.first { !it.isUnlocked }
        val after = GameLogic.unlockPlot(state, lockedPlot.id).newState
        assertTrue(after.plots.first { it.id == lockedPlot.id }.isUnlocked)
        assertEquals(200 - lockedPlot.unlockCost, after.coins)
    }
}
