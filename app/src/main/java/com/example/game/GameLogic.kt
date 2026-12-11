package com.example.game

import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Pure, deterministic-friendly game logic for the 4x4 Eco-Farm & Companion Planting mechanics.
 */
object GameLogic {

    const val GRID_SIZE = 4
    const val TOTAL_PLOTS = GRID_SIZE * GRID_SIZE
    const val WATER_ACTION_COST = 15
    const val WATER_ACTION_GAIN = 35
    const val DAILY_WATER_REFILL = 45

    fun createInitialState(): FarmGameState {
        val initialFertilities = listOf(
            82, 85, 78, 80,
            84, 90, 86, 79,
            77, 88, 84, 81,
            80, 83, 76, 85
        )
        val initialMoistures = listOf(
            65, 70, 60, 68,
            72, 75, 66, 62,
            64, 70, 68, 60,
            62, 66, 70, 65
        )
        val plots = (0 until TOTAL_PLOTS).map { idx ->
            SoilPlot(
                index = idx,
                fertility = initialFertilities[idx],
                moisture = initialMoistures[idx]
            )
        }
        return FarmGameState(
            day = 1,
            coins = 120,
            waterSupply = 100,
            maxWaterSupply = 100,
            selectedTool = FarmActionTool.PLANT,
            selectedSeed = CropId.TOMATO,
            plots = plots,
            totalHarvested = 0,
            weatherType = WeatherType.SUNNY,
            lastDaySummary = null
        )
    }

    fun getAdjacentIndices(index: Int): List<Int> {
        val row = index / GRID_SIZE
        val col = index % GRID_SIZE
        val neighbors = mutableListOf<Int>()
        if (row > 0) neighbors.add((row - 1) * GRID_SIZE + col)
        if (row < GRID_SIZE - 1) neighbors.add((row + 1) * GRID_SIZE + col)
        if (col > 0) neighbors.add(row * GRID_SIZE + (col - 1))
        if (col < GRID_SIZE - 1) neighbors.add(row * GRID_SIZE + (col + 1))
        return neighbors
    }

    fun evaluatePlotSynergy(plot: SoilPlot, allPlots: List<SoilPlot>): NeighborSynergyStatus {
        val neighborPlots = getAdjacentIndices(plot.index).mapNotNull { allPlots.getOrNull(it) }
        val neighborCrops = neighborPlots.mapNotNull { it.plantedCropId?.let(CropsData::get) }

        val protectingBasils = neighborCrops.count { it.protectsNeighborsFromPests }
        val adjacentBeans = neighborCrops.count { it.restoresAdjacentFertilityOnHarvest > 0 }
        val isPestProtected = protectingBasils > 0

        val buffs = mutableListOf<String>()
        val debuffs = mutableListOf<String>()

        var yieldMultiplier = 1.0f
        if (protectingBasils > 0) {
            yieldMultiplier += 0.20f
            buffs.add("حماية من الآفات وزيادة الإنتاج +٢٠٪ بفضل الريحان المجاور")
        }

        if (adjacentBeans > 0) {
            buffs.add("جوار الفول سيجدد خصوبة هذه التربة (+١٥٪) عند حصاده")
        }

        val currentCrop = plot.plantedCropId?.let(CropsData::get)
        if (currentCrop != null && currentCrop.id == CropId.BASIL && neighborCrops.isNotEmpty()) {
            buffs.add("يحمي هذا الريحان جيرانه من الآفات ويعزز إنتاجهم +٢٠٪")
        }

        val soilMultiplier = when {
            plot.fertility >= 85 -> 1.10f
            plot.fertility >= 60 -> 1.0f
            plot.fertility >= 35 -> 0.85f
            else -> 0.65f
        }
        if (plot.fertility >= 85) {
            buffs.add("تربة غنية جداً (+١٠٪ جودة المحصول)")
        } else if (plot.fertility < 40) {
            debuffs.add("خصوبة التربة منخفضة — ازرع الفول لتجديدها")
        }

        var pestRisk = PestRiskLevel.NONE
        if (currentCrop != null && currentCrop.attractsPestsWithoutBasil) {
            if (plot.hasPests && !isPestProtected) {
                pestRisk = PestRiskLevel.INFESTED
                debuffs.add("إصابة بالآفات! يقل الإنتاج ٤٠٪ — ازرع ريحاناً في حوض مجاور")
            } else if (!isPestProtected) {
                pestRisk = PestRiskLevel.WARNING
                debuffs.add("تحذير آفات: الذرة مكشوفة وتحتاج ريحاناً في حوض مجاور")
            } else {
                buffs.add("الذرة محمية تماماً من الآفات بفضل الريحان")
            }
        }

        if (currentCrop != null && plot.moisture < currentCrop.waterNeedPerDay) {
            debuffs.add("رطوبة التربة منخفضة — يُنصح بالسقي قبل اليوم التالي")
        }

        val hasPositive = protectingBasils > 0 ||
            adjacentBeans > 0 ||
            (currentCrop?.id == CropId.BASIL && neighborCrops.isNotEmpty())

        return NeighborSynergyStatus(
            hasPositiveSynergy = hasPositive,
            isPestProtected = isPestProtected,
            yieldMultiplier = yieldMultiplier,
            soilMultiplier = soilMultiplier,
            pestRiskLevel = pestRisk,
            activeBuffsArabic = buffs,
            activeDebuffsArabic = debuffs
        )
    }

    fun handlePlotTap(state: FarmGameState, plotIndex: Int): FarmActionOutcome {
        val plot = state.plots.getOrNull(plotIndex)
            ?: return FarmActionOutcome(state, "الحوض غير موجود", isWarning = true)

        return when (state.selectedTool) {
            FarmActionTool.PLANT -> plantSeed(state, plotIndex, state.selectedSeed)
            FarmActionTool.WATER -> waterPlot(state, plotIndex)
            FarmActionTool.HARVEST -> harvestPlot(state, plotIndex)
            FarmActionTool.SOIL_INFO -> FarmActionOutcome(
                newState = state,
                feedbackArabic = "",
                openDetailPlotIndex = plotIndex
            )
        }
    }

    fun plantSeed(state: FarmGameState, plotIndex: Int, cropId: CropId): FarmActionOutcome {
        val plot = state.plots[plotIndex]
        if (plot.plantedCropId != null) {
            // Tapping an occupied plot with Plant tool opens its info sheet so taps always feel helpful
            return FarmActionOutcome(
                newState = state,
                feedbackArabic = "هذا الحوض مزروع بالفعل",
                isWarning = false,
                openDetailPlotIndex = plotIndex
            )
        }
        val crop = CropsData.get(cropId)
        if (state.coins < crop.seedCost) {
            return FarmActionOutcome(
                newState = state,
                feedbackArabic = "لا تملك عملات كافية لزراعة ${crop.arabicName} (${crop.seedCost} عملة)",
                isWarning = true
            )
        }

        val updatedPlots = state.plots.toMutableList()
        updatedPlots[plotIndex] = plot.copy(
            plantedCropId = cropId,
            growthProgress = 0,
            hasPests = false
        )

        // If Basil is planted, immediately protect & clear pests on adjacent plots!
        if (crop.protectsNeighborsFromPests) {
            getAdjacentIndices(plotIndex).forEach { adjIdx ->
                val adjPlot = updatedPlots[adjIdx]
                if (adjPlot.hasPests) {
                    updatedPlots[adjIdx] = adjPlot.copy(hasPests = false)
                }
            }
        }

        val newState = state.copy(
            coins = state.coins - crop.seedCost,
            plots = updatedPlots
        )
        return FarmActionOutcome(
            newState = newState,
            feedbackArabic = "تمت زراعة ${crop.arabicName} بنجاح!"
        )
    }

    fun waterPlot(state: FarmGameState, plotIndex: Int): FarmActionOutcome {
        val plot = state.plots[plotIndex]
        if (state.waterSupply < WATER_ACTION_COST) {
            return FarmActionOutcome(
                newState = state,
                feedbackArabic = "مخزون المياه غير كافٍ! انتقل لليوم التالي لتجديد المياه",
                isWarning = true
            )
        }
        if (plot.moisture >= 100) {
            return FarmActionOutcome(
                newState = state,
                feedbackArabic = "التربة مشبعة بالرطوبة بالفعل (١٠٠٪)"
            )
        }

        val updatedPlots = state.plots.toMutableList()
        updatedPlots[plotIndex] = plot.copy(
            moisture = (plot.moisture + WATER_ACTION_GAIN).coerceAtMost(100)
        )
        return FarmActionOutcome(
            newState = state.copy(
                waterSupply = (state.waterSupply - WATER_ACTION_COST).coerceAtLeast(0),
                plots = updatedPlots
            ),
            feedbackArabic = "تم سقي الحوض (+${WATER_ACTION_GAIN}٪ رطوبة)"
        )
    }

    fun harvestPlot(state: FarmGameState, plotIndex: Int): FarmActionOutcome {
        val plot = state.plots[plotIndex]
        val cropId = plot.plantedCropId
            ?: return FarmActionOutcome(
                newState = state,
                feedbackArabic = "هذا الحوض فارغ — ازرع بذرة أولاً",
                isWarning = true
            )

        val crop = CropsData.get(cropId)
        if (plot.growthProgress < crop.growthDays) {
            return FarmActionOutcome(
                newState = state,
                feedbackArabic = "لم ينضج ${crop.arabicName} بعد (${plot.growthProgress}/${crop.growthDays} أيام)",
                openDetailPlotIndex = plotIndex
            )
        }

        val synergy = evaluatePlotSynergy(plot, state.plots)
        val pestFactor = if (synergy.pestRiskLevel == PestRiskLevel.INFESTED) 0.60f else 1.0f
        val earnedCoins = (crop.baseSellPrice * synergy.yieldMultiplier * synergy.soilMultiplier * pestFactor)
            .roundToInt()
            .coerceAtLeast(1)

        val updatedPlots = state.plots.toMutableList()
        val newOwnFertility = (plot.fertility + crop.soilFertilityDeltaOnHarvest).coerceIn(0, 100)
        updatedPlots[plotIndex] = plot.copy(
            fertility = newOwnFertility,
            plantedCropId = null,
            growthProgress = 0,
            hasPests = false
        )

        // Beans restore +15% fertility to adjacent plots on harvest!
        if (crop.restoresAdjacentFertilityOnHarvest > 0) {
            getAdjacentIndices(plotIndex).forEach { adjIdx ->
                val adjPlot = updatedPlots[adjIdx]
                updatedPlots[adjIdx] = adjPlot.copy(
                    fertility = (adjPlot.fertility + crop.restoresAdjacentFertilityOnHarvest)
                        .coerceIn(0, 100)
                )
            }
        }

        val bonusNote = buildString {
            append("تم حصاد ${crop.arabicName}: +$earnedCoins عملة")
            if (crop.restoresAdjacentFertilityOnHarvest > 0) {
                append(" • +${crop.restoresAdjacentFertilityOnHarvest}٪ خصوبة للجوار!")
            } else if (synergy.yieldMultiplier > 1.0f) {
                append(" (شامل مكافأة الريحان!)")
            }
        }

        return FarmActionOutcome(
            newState = state.copy(
                coins = state.coins + earnedCoins,
                plots = updatedPlots,
                totalHarvested = state.totalHarvested + 1
            ),
            feedbackArabic = bonusNote
        )
    }

    fun advanceDay(
        state: FarmGameState,
        random: Random = Random.Default
    ): FarmGameState {
        var cropsGrown = 0
        var newlyReady = 0
        var pestOutbreaks = 0
        var dryWarnings = 0

        val currentPlots = state.plots
        val nextPlots = currentPlots.map { plot ->
            val cropId = plot.plantedCropId
            if (cropId == null) {
                // Resting soil slowly recovers a tiny bit of fertility and loses mild evaporation
                plot.copy(
                    moisture = (plot.moisture - 5).coerceAtLeast(15),
                    fertility = if (plot.fertility < 80) (plot.fertility + 2).coerceAtMost(80) else plot.fertility,
                    hasPests = false
                )
            } else {
                val crop = CropsData.get(cropId)
                val adjacentBasils = getAdjacentIndices(plot.index)
                    .mapNotNull { currentPlots.getOrNull(it)?.plantedCropId }
                    .count { it == CropId.BASIL }
                val isProtectedByBasil = adjacentBasils > 0

                val hasEnoughMoisture = plot.moisture >= (crop.waterNeedPerDay / 2).coerceAtLeast(8)
                val newMoisture = (plot.moisture - crop.waterNeedPerDay).coerceAtLeast(0)

                val wasReady = plot.growthProgress >= crop.growthDays
                val newGrowth = if (hasEnoughMoisture && !wasReady) {
                    cropsGrown++
                    (plot.growthProgress + 1).coerceAtMost(crop.growthDays)
                } else {
                    if (!hasEnoughMoisture && !wasReady) {
                        dryWarnings++
                    }
                    plot.growthProgress
                }
                if (!wasReady && newGrowth >= crop.growthDays) {
                    newlyReady++
                }

                val newHasPests = when {
                    isProtectedByBasil -> false
                    crop.attractsPestsWithoutBasil && !plot.hasPests -> {
                        val infested = random.nextFloat() < 0.55f
                        if (infested) pestOutbreaks++
                        infested
                    }
                    else -> plot.hasPests
                }

                plot.copy(
                    moisture = newMoisture,
                    growthProgress = newGrowth,
                    hasPests = newHasPests
                )
            }
        }

        val previousWater = state.waterSupply
        val refilledWater = (previousWater + DAILY_WATER_REFILL).coerceAtMost(state.maxWaterSupply)
        val actualGain = refilledWater - previousWater

        return state.copy(
            day = state.day + 1,
            waterSupply = refilledWater,
            plots = nextPlots,
            lastDaySummary = DaySummary(
                dayNumber = state.day + 1,
                cropsGrownCount = cropsGrown,
                newlyReadyCount = newlyReady,
                pestOutbreakCount = pestOutbreaks,
                dryWarningCount = dryWarnings,
                waterRefilled = actualGain
            )
        )
    }
}
