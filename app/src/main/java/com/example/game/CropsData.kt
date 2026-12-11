package com.example.game

import com.example.R

/**
 * Static registry of starter crops and companion planting parameters.
 * Future phases (Hybrid Lab, Dynamic Market) can extend or wrap this catalog.
 */
object CropsData {

    val allCrops: List<CropDefinition> = listOf(
        CropDefinition(
            id = CropId.TOMATO,
            arabicName = "طماطم",
            shortTraitArabic = "ري متوسط • -١٠٪ خصوبة",
            companionTipArabic = "تستهلك ١٠٪ من خصوبة التربة عند الحصاد، وتنتج +٢٠٪ أكثر بجانب الريحان.",
            seedCost = 15,
            baseSellPrice = 38,
            growthDays = 3,
            waterNeedPerDay = 18,
            soilFertilityDeltaOnHarvest = -10,
            imageRes = R.drawable.img_crop_tomato_1797019659766
        ),
        CropDefinition(
            id = CropId.BASIL,
            arabicName = "ريحان",
            shortTraitArabic = "حماية الجيران • +٢٠٪ إنتاج",
            companionTipArabic = "يحمي الأحواض المجاورة (أعلى/أسفل/يمين/يسار) من الآفات ويزيد إنتاجها +٢٠٪.",
            seedCost = 18,
            baseSellPrice = 28,
            growthDays = 2,
            waterNeedPerDay = 12,
            soilFertilityDeltaOnHarvest = 0,
            protectsNeighborsFromPests = true,
            neighborYieldBonusPercent = 20,
            imageRes = R.drawable.img_crop_basil_1797019659545
        ),
        CropDefinition(
            id = CropId.BEANS,
            arabicName = "فول",
            shortTraitArabic = "يخصب التربة +١٥٪ للجوار",
            companionTipArabic = "يعيد +١٥٪ من الخصوبة لتربته والأحواض المجاورة بعد الحصاد.",
            seedCost = 12,
            baseSellPrice = 26,
            growthDays = 3,
            waterNeedPerDay = 14,
            soilFertilityDeltaOnHarvest = 15,
            restoresAdjacentFertilityOnHarvest = 15,
            imageRes = R.drawable.img_crop_beans_1797019659589
        ),
        CropDefinition(
            id = CropId.CORN,
            arabicName = "ذرة",
            shortTraitArabic = "ربح عالٍ • يجذب الآفات",
            companionTipArabic = "عائد مرتفع واستهلاك ماء عالٍ؛ يجذب الآفات ما لم يُزرع بجانب الريحان.",
            seedCost = 25,
            baseSellPrice = 65,
            growthDays = 4,
            waterNeedPerDay = 28,
            soilFertilityDeltaOnHarvest = -15,
            attractsPestsWithoutBasil = true,
            imageRes = R.drawable.img_crop_corn_1797019660030
        )
    )

    private val byId: Map<CropId, CropDefinition> = allCrops.associateBy { it.id }

    fun get(id: CropId): CropDefinition = byId.getValue(id)
}
