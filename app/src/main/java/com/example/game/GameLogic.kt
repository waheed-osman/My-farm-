package com.example.game

import kotlin.random.Random

object GameLogic {

    const val FIELD_ROWS = 4
    const val FIELD_COLS = 5
    const val INITIAL_UNLOCKED_COUNT = 12
    const val MAX_ANIMALS_PER_TYPE = 5

    fun xpRequiredForLevel(level: Int): Int = 35 + (level - 1) * 25

    fun createInitialState(nowMs: Long = System.currentTimeMillis()): FarmWorldState {
        // 4 rows x 5 cols = 20 plots total; first 12 unlocked (rows 0..2, cols 0..3), 8 expandable
        val plots = mutableListOf<SoilPlot>()
        var idx = 0
        for (r in 0 until FIELD_ROWS) {
            for (c in 0 until FIELD_COLS) {
                val isStarterUnlocked = r < 3 && c < 4
                val unlockCost = 35 + (r * 10) + (c * 8)
                plots.add(
                    SoilPlot(
                        id = idx++,
                        row = r,
                        col = c,
                        isUnlocked = isStarterUnlocked,
                        unlockCost = unlockCost
                    )
                )
            }
        }

        // Start with 2 cute chickens and 1 cow so the farm already feels alive!
        val starterAnimals = listOf(
            FarmAnimal(
                id = "chicken_1",
                type = AnimalType.CHICKEN,
                isFed = true,
                elapsedProductionSec = 10,
                posX = 0.30f,
                posY = 0.42f,
                facingRight = true
            ),
            FarmAnimal(
                id = "chicken_2",
                type = AnimalType.CHICKEN,
                isFed = false,
                elapsedProductionSec = 0,
                posX = 0.72f,
                posY = 0.65f,
                facingRight = false
            ),
            FarmAnimal(
                id = "cow_1",
                type = AnimalType.COW,
                isFed = false,
                elapsedProductionSec = 0,
                posX = 0.45f,
                posY = 0.52f,
                facingRight = true
            )
        )

        return FarmWorldState(
            coins = 90,
            xp = 0,
            level = 1,
            plots = plots,
            animals = starterAnimals,
            barn = BarnInventory(
                crops = mapOf(CropId.WHEAT to 4, CropId.CORN to 2)
            ),
            isMuted = false,
            expandMode = false,
            totalHarvested = 0,
            lastSavedEpochMs = nowMs
        )
    }

    fun isPlotReady(plot: SoilPlot): Boolean {
        val cropId = plot.plantedCropId ?: return false
        return plot.elapsedGrowthSec >= CropsData.crop(cropId).growthDurationSec
    }

    fun isAnimalReady(animal: FarmAnimal): Boolean {
        if (!animal.isFed) return false
        return animal.elapsedProductionSec >= CropsData.animal(animal.type).productionDurationSec
    }

    fun advanceTimers(
        state: FarmWorldState,
        deltaSeconds: Int,
        wanderAnimals: Boolean = true,
        random: Random = Random.Default
    ): FarmWorldState {
        if (deltaSeconds <= 0 && !wanderAnimals) return state

        val nextPlots = state.plots.map { plot ->
            val cropId = plot.plantedCropId
            if (cropId == null) {
                plot
            } else {
                val maxSec = CropsData.crop(cropId).growthDurationSec
                if (plot.elapsedGrowthSec >= maxSec) plot
                else plot.copy(elapsedGrowthSec = (plot.elapsedGrowthSec + deltaSeconds).coerceAtMost(maxSec))
            }
        }

        val nextAnimals = state.animals.map { animal ->
            val def = CropsData.animal(animal.type)
            val nextSec = if (animal.isFed && animal.elapsedProductionSec < def.productionDurationSec) {
                (animal.elapsedProductionSec + deltaSeconds).coerceAtMost(def.productionDurationSec)
            } else {
                animal.elapsedProductionSec
            }

            if (wanderAnimals && random.nextFloat() < 0.35f) {
                val dx = (random.nextFloat() - 0.5f) * 0.14f
                val dy = (random.nextFloat() - 0.5f) * 0.12f
                val nx = (animal.posX + dx).coerceIn(0.14f, 0.86f)
                val ny = (animal.posY + dy).coerceIn(0.22f, 0.84f)
                val facing = if (dx > 0.01f) true else if (dx < -0.01f) false else animal.facingRight
                animal.copy(
                    elapsedProductionSec = nextSec,
                    posX = nx,
                    posY = ny,
                    facingRight = facing
                )
            } else {
                animal.copy(elapsedProductionSec = nextSec)
            }
        }

        return state.copy(plots = nextPlots, animals = nextAnimals)
    }

    fun plantCrop(state: FarmWorldState, plotId: Int, cropId: CropId): WorldActionOutcome {
        val plot = state.plots.find { it.id == plotId }
            ?: return WorldActionOutcome(state, "الحوض غير موجود", isWarning = true)
        if (!plot.isUnlocked) {
            return WorldActionOutcome(state, "هذه الأرض مغلقة — افتحها بالعملات أولاً", isWarning = true)
        }
        if (plot.plantedCropId != null) {
            return WorldActionOutcome(state, "هذا الحوض مزروع بالفعل")
        }
        val crop = CropsData.crop(cropId)
        if (state.coins < crop.seedCost) {
            return WorldActionOutcome(
                state,
                "تحتاج ${crop.seedCost} عملة لزراعة ${crop.arabicName}",
                isWarning = true
            )
        }
        val nextPlots = state.plots.map {
            if (it.id == plotId) it.copy(plantedCropId = cropId, elapsedGrowthSec = 0) else it
        }
        return WorldActionOutcome(
            newState = state.copy(coins = state.coins - crop.seedCost, plots = nextPlots),
            feedbackArabic = "تمت زراعة ${crop.arabicName}!",
            floatingText = crop.arabicName,
            floatingPlotId = plotId
        )
    }

    fun harvestPlot(state: FarmWorldState, plotId: Int): WorldActionOutcome {
        val plot = state.plots.find { it.id == plotId }
            ?: return WorldActionOutcome(state, "الحوض غير موجود", isWarning = true)
        val cropId = plot.plantedCropId
            ?: return WorldActionOutcome(state, "", openSeedPickerPlotId = plotId)
        val crop = CropsData.crop(cropId)
        if (plot.elapsedGrowthSec < crop.growthDurationSec) {
            val remaining = crop.growthDurationSec - plot.elapsedGrowthSec
            return WorldActionOutcome(
                state,
                "${crop.arabicName} ينمو... متبقي $remaining ثانية"
            )
        }

        val currentCrops = state.barn.crops.toMutableMap()
        currentCrops[cropId] = (currentCrops[cropId] ?: 0) + 1
        val nextPlots = state.plots.map {
            if (it.id == plotId) it.copy(plantedCropId = null, elapsedGrowthSec = 0) else it
        }
        // Small immediate coin tip + Barn item + XP
        val tipCoins = 2
        val withXp = addXp(
            state.copy(
                coins = state.coins + tipCoins,
                plots = nextPlots,
                barn = state.barn.copy(crops = currentCrops),
                totalHarvested = state.totalHarvested + 1
            ),
            crop.xpReward
        )
        return WorldActionOutcome(
            newState = withXp,
            feedbackArabic = "+١ ${crop.arabicName} إلى المخزن!",
            floatingText = "+١ ${crop.arabicName} • +$tipCoins",
            floatingPlotId = plotId
        )
    }

    fun unlockPlot(state: FarmWorldState, plotId: Int): WorldActionOutcome {
        val plot = state.plots.find { it.id == plotId }
            ?: return WorldActionOutcome(state, "الحوض غير موجود", isWarning = true)
        if (plot.isUnlocked) {
            return WorldActionOutcome(state, "هذه الأرض مفتوحة بالفعل")
        }
        if (state.coins < plot.unlockCost) {
            return WorldActionOutcome(
                state,
                "تحتاج ${plot.unlockCost} عملة لتوسيع هذه القطعة",
                isWarning = true
            )
        }
        val nextPlots = state.plots.map {
            if (it.id == plotId) it.copy(isUnlocked = true) else it
        }
        val withXp = addXp(
            state.copy(coins = state.coins - plot.unlockCost, plots = nextPlots),
            12
        )
        return WorldActionOutcome(
            newState = withXp,
            feedbackArabic = "تم توسيع المزرعة! قطعة تربة جديدة جاهزة",
            floatingText = "أرض جديدة!",
            floatingPlotId = plotId
        )
    }

    fun buyAnimal(state: FarmWorldState, type: AnimalType): WorldActionOutcome {
        val def = CropsData.animal(type)
        val currentCount = state.animals.count { it.type == type }
        if (currentCount >= MAX_ANIMALS_PER_TYPE) {
            return WorldActionOutcome(
                state,
                "وصلت للحد الأقصى من ${def.arabicName} ($MAX_ANIMALS_PER_TYPE)",
                isWarning = true
            )
        }
        if (state.coins < def.costCoins) {
            return WorldActionOutcome(
                state,
                "تحتاج ${def.costCoins} عملة لشراء ${def.arabicName}",
                isWarning = true
            )
        }
        val newAnimal = FarmAnimal(
            id = "${type.name.lowercase()}_${System.nanoTime()}",
            type = type,
            isFed = false,
            elapsedProductionSec = 0,
            posX = 0.25f + (currentCount * 0.14f).coerceAtMost(0.55f),
            posY = 0.35f + ((currentCount % 2) * 0.28f),
            facingRight = currentCount % 2 == 0
        )
        val withXp = addXp(
            state.copy(
                coins = state.coins - def.costCoins,
                animals = state.animals + newAnimal
            ),
            15
        )
        return WorldActionOutcome(
            newState = withXp,
            feedbackArabic = "انضمت ${def.arabicName} جديدة إلى الحظيرة!",
            floatingText = "+${def.arabicName}",
            floatingAnimalId = newAnimal.id
        )
    }

    fun interactWithAnimal(state: FarmWorldState, animalId: String): WorldActionOutcome {
        val animal = state.animals.find { it.id == animalId }
            ?: return WorldActionOutcome(state)
        val def = CropsData.animal(animal.type)

        // 1. Ready to collect!
        if (isAnimalReady(animal)) {
            val nextProducts = state.barn.products.toMutableMap()
            nextProducts[def.productId] = (nextProducts[def.productId] ?: 0) + 1
            val nextAnimals = state.animals.map {
                if (it.id == animalId) it.copy(isFed = false, elapsedProductionSec = 0) else it
            }
            val withXp = addXp(
                state.copy(
                    animals = nextAnimals,
                    barn = state.barn.copy(products = nextProducts)
                ),
                def.xpReward
            )
            return WorldActionOutcome(
                newState = withXp,
                feedbackArabic = "تم جمع +١ ${def.productArabicName} إلى المخزن!",
                floatingText = "+١ ${def.productArabicName}",
                floatingAnimalId = animalId
            )
        }

        // 2. Currently producing
        if (animal.isFed) {
            val left = (def.productionDurationSec - animal.elapsedProductionSec).coerceAtLeast(1)
            return WorldActionOutcome(
                state,
                "${def.arabicName} تنتج ${def.productArabicName}... متبقي $left ثانية"
            )
        }

        // 3. Hungry -> try to feed from Barn
        val feedCrop = CropsData.crop(def.feedCropId)
        val available = state.barn.cropCount(def.feedCropId)
        if (available <= 0) {
            return WorldActionOutcome(
                state,
                "تحتاج ١ ${feedCrop.arabicName} من المخزن لإطعام ${def.arabicName}!",
                isWarning = true
            )
        }

        val nextCrops = state.barn.crops.toMutableMap()
        if (available <= 1) nextCrops.remove(def.feedCropId) else nextCrops[def.feedCropId] = available - 1

        val nextAnimals = state.animals.map {
            if (it.id == animalId) it.copy(isFed = true, elapsedProductionSec = 0) else it
        }
        return WorldActionOutcome(
            newState = state.copy(
                animals = nextAnimals,
                barn = state.barn.copy(crops = nextCrops)
            ),
            feedbackArabic = "تم إطعام ${def.arabicName} بـ${feedCrop.arabicName}!",
            floatingText = "تم الإطعام",
            floatingAnimalId = animalId
        )
    }

    fun sellCropFromBarn(state: FarmWorldState, cropId: CropId, sellAll: Boolean): WorldActionOutcome {
        val count = state.barn.cropCount(cropId)
        if (count <= 0) return WorldActionOutcome(state, "لا يوجد مخزون للبيع", isWarning = true)

        val qty = if (sellAll) count else 1
        val crop = CropsData.crop(cropId)
        val earned = qty * crop.sellPrice
        val nextCrops = state.barn.crops.toMutableMap()
        val remaining = count - qty
        if (remaining <= 0) nextCrops.remove(cropId) else nextCrops[cropId] = remaining

        return WorldActionOutcome(
            newState = state.copy(
                coins = state.coins + earned,
                barn = state.barn.copy(crops = nextCrops)
            ),
            feedbackArabic = "تم بيع $qty ${crop.arabicName} مقابل +$earned عملة!"
        )
    }

    fun sellProductFromBarn(state: FarmWorldState, productId: ProductId, sellAll: Boolean): WorldActionOutcome {
        val count = state.barn.productCount(productId)
        if (count <= 0) return WorldActionOutcome(state, "لا يوجد مخزون للبيع", isWarning = true)

        val qty = if (sellAll) count else 1
        val def = CropsData.productInfo(productId)
        val earned = qty * def.productSellPrice
        val nextProducts = state.barn.products.toMutableMap()
        val remaining = count - qty
        if (remaining <= 0) nextProducts.remove(productId) else nextProducts[productId] = remaining

        return WorldActionOutcome(
            newState = state.copy(
                coins = state.coins + earned,
                barn = state.barn.copy(products = nextProducts)
            ),
            feedbackArabic = "تم بيع $qty ${def.productArabicName} مقابل +$earned عملة!"
        )
    }

    private fun addXp(state: FarmWorldState, gainedXp: Int): FarmWorldState {
        var totalXp = state.xp + gainedXp
        var level = state.level
        while (totalXp >= xpRequiredForLevel(level)) {
            totalXp -= xpRequiredForLevel(level)
            level++
        }
        return state.copy(xp = totalXp, level = level)
    }
}
