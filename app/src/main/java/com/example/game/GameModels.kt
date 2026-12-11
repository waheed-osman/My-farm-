package com.example.game

import com.squareup.moshi.JsonClass

enum class CropId {
    WHEAT,
    CORN,
    CARROT,
    TOMATO
}

enum class AnimalType {
    CHICKEN,
    COW,
    SHEEP
}

enum class ProductId {
    EGG,
    MILK,
    WOOL
}

enum class BottomTab {
    NONE,
    SHOP,
    ANIMALS,
    BARN,
    EXPAND
}

data class CropDefinition(
    val id: CropId,
    val arabicName: String,
    val seedCost: Int,
    val sellPrice: Int,
    val growthDurationSec: Int,
    val xpReward: Int
)

data class AnimalDefinition(
    val type: AnimalType,
    val arabicName: String,
    val costCoins: Int,
    val feedCropId: CropId,
    val productId: ProductId,
    val productArabicName: String,
    val productionDurationSec: Int,
    val productSellPrice: Int,
    val xpReward: Int
)

@JsonClass(generateAdapter = true)
data class SoilPlot(
    val id: Int,
    val row: Int,
    val col: Int,
    val isUnlocked: Boolean,
    val unlockCost: Int = 40,
    val plantedCropId: CropId? = null,
    val elapsedGrowthSec: Int = 0
)

@JsonClass(generateAdapter = true)
data class FarmAnimal(
    val id: String,
    val type: AnimalType,
    val isFed: Boolean = false,
    val elapsedProductionSec: Int = 0,
    val posX: Float = 0.5f, // normalized 0..1 inside its fenced enclosure
    val posY: Float = 0.5f,
    val facingRight: Boolean = true
)

@JsonClass(generateAdapter = true)
data class BarnInventory(
    val crops: Map<CropId, Int> = emptyMap(),
    val products: Map<ProductId, Int> = emptyMap()
) {
    fun cropCount(id: CropId): Int = crops[id] ?: 0
    fun productCount(id: ProductId): Int = products[id] ?: 0
    fun totalItems(): Int = crops.values.sum() + products.values.sum()
}

@JsonClass(generateAdapter = true)
data class FarmWorldState(
    val coins: Int = 90,
    val xp: Int = 0,
    val level: Int = 1,
    val plots: List<SoilPlot> = emptyList(),
    val animals: List<FarmAnimal> = emptyList(),
    val barn: BarnInventory = BarnInventory(
        crops = mapOf(CropId.WHEAT to 4, CropId.CORN to 1)
    ),
    val isMuted: Boolean = false,
    val expandMode: Boolean = false,
    val totalHarvested: Int = 0,
    val lastSavedEpochMs: Long = 0L
)

data class WorldActionOutcome(
    val newState: FarmWorldState,
    val feedbackArabic: String = "",
    val isWarning: Boolean = false,
    val openSeedPickerPlotId: Int? = null,
    val floatingText: String? = null,
    val floatingPlotId: Int? = null,
    val floatingAnimalId: String? = null
)
