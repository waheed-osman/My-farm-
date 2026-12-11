package com.example.game

import androidx.annotation.DrawableRes
import com.squareup.moshi.JsonClass

/**
 * Core identifiers for starter crops. Easily extensible in Phase 2/3 (e.g., Hybrid Lab).
 */
enum class CropId {
    TOMATO,
    BASIL,
    BEANS,
    CORN
}

enum class FarmActionTool {
    PLANT,
    WATER,
    HARVEST,
    SOIL_INFO
}

enum class PestRiskLevel {
    NONE,
    WARNING,
    INFESTED
}

/**
 * Future Phase 2 placeholder enum for Weather integration.
 */
enum class WeatherType {
    SUNNY,
    RAINY,
    BREEZY
}

data class CropDefinition(
    val id: CropId,
    val arabicName: String,
    val shortTraitArabic: String,
    val companionTipArabic: String,
    val seedCost: Int,
    val baseSellPrice: Int,
    val growthDays: Int,
    val waterNeedPerDay: Int,
    val soilFertilityDeltaOnHarvest: Int,
    val protectsNeighborsFromPests: Boolean = false,
    val neighborYieldBonusPercent: Int = 0,
    val restoresAdjacentFertilityOnHarvest: Int = 0,
    val attractsPestsWithoutBasil: Boolean = false,
    @DrawableRes val imageRes: Int
)

@JsonClass(generateAdapter = true)
data class SoilPlot(
    val index: Int,
    val fertility: Int = 80,
    val moisture: Int = 65,
    val plantedCropId: CropId? = null,
    val growthProgress: Int = 0,
    val hasPests: Boolean = false
)

data class NeighborSynergyStatus(
    val hasPositiveSynergy: Boolean,
    val isPestProtected: Boolean,
    val yieldMultiplier: Float,
    val soilMultiplier: Float,
    val pestRiskLevel: PestRiskLevel,
    val activeBuffsArabic: List<String>,
    val activeDebuffsArabic: List<String>
)

@JsonClass(generateAdapter = true)
data class DaySummary(
    val dayNumber: Int,
    val cropsGrownCount: Int,
    val newlyReadyCount: Int,
    val pestOutbreakCount: Int,
    val dryWarningCount: Int,
    val waterRefilled: Int
)

@JsonClass(generateAdapter = true)
data class FarmGameState(
    val day: Int = 1,
    val coins: Int = 120,
    val waterSupply: Int = 100,
    val maxWaterSupply: Int = 100,
    val selectedTool: FarmActionTool = FarmActionTool.PLANT,
    val selectedSeed: CropId = CropId.TOMATO,
    val plots: List<SoilPlot> = emptyList(),
    val totalHarvested: Int = 0,
    val weatherType: WeatherType = WeatherType.SUNNY,
    val lastDaySummary: DaySummary? = null
)

data class FarmActionOutcome(
    val newState: FarmGameState,
    val feedbackArabic: String,
    val isWarning: Boolean = false,
    val openDetailPlotIndex: Int? = null
)
