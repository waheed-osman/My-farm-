package com.example.game

object CropsData {

    val allCrops: List<CropDefinition> = listOf(
        CropDefinition(
            id = CropId.WHEAT,
            arabicName = "قمح",
            seedCost = 0, // Free starter crop so players never get stuck
            sellPrice = 6,
            growthDurationSec = 10,
            xpReward = 4
        ),
        CropDefinition(
            id = CropId.CORN,
            arabicName = "ذرة",
            seedCost = 5,
            sellPrice = 15,
            growthDurationSec = 18,
            xpReward = 7
        ),
        CropDefinition(
            id = CropId.CARROT,
            arabicName = "جزر",
            seedCost = 8,
            sellPrice = 24,
            growthDurationSec = 26,
            xpReward = 11
        ),
        CropDefinition(
            id = CropId.TOMATO,
            arabicName = "طماطم",
            seedCost = 12,
            sellPrice = 36,
            growthDurationSec = 36,
            xpReward = 16
        )
    )

    val allAnimals: List<AnimalDefinition> = listOf(
        AnimalDefinition(
            type = AnimalType.CHICKEN,
            arabicName = "دجاجة",
            costCoins = 35,
            feedCropId = CropId.WHEAT,
            productId = ProductId.EGG,
            productArabicName = "بيض",
            productionDurationSec = 15,
            productSellPrice = 20,
            xpReward = 10
        ),
        AnimalDefinition(
            type = AnimalType.SHEEP,
            arabicName = "خروف",
            costCoins = 60,
            feedCropId = CropId.CARROT,
            productId = ProductId.WOOL,
            productArabicName = "صوف",
            productionDurationSec = 20,
            productSellPrice = 42,
            xpReward = 15
        ),
        AnimalDefinition(
            type = AnimalType.COW,
            arabicName = "بقرة",
            costCoins = 80,
            feedCropId = CropId.CORN,
            productId = ProductId.MILK,
            productArabicName = "حليب",
            productionDurationSec = 24,
            productSellPrice = 46,
            xpReward = 18
        )
    )

    private val cropById = allCrops.associateBy { it.id }
    private val animalByType = allAnimals.associateBy { it.type }
    private val productById = allAnimals.associateBy { it.productId }

    fun crop(id: CropId): CropDefinition = cropById.getValue(id)
    fun animal(type: AnimalType): AnimalDefinition = animalByType.getValue(type)
    fun productInfo(productId: ProductId): AnimalDefinition = productById.getValue(productId)
}
