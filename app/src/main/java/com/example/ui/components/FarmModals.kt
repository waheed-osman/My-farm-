package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AnimalType
import com.example.game.CropId
import com.example.game.CropsData
import com.example.game.FarmWorldState
import com.example.game.GameLogic
import com.example.game.ProductId
import com.example.ui.theme.CrispCream
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EarthyBark
import com.example.ui.theme.InkBrown
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.PestCrimson
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SoftPestRose
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSunbeam
import com.example.ui.theme.SunbeamGold
import com.example.ui.theme.WarmParchment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeedPickerBottomSheet(
    playerCoins: Int,
    world: FarmWorldState,
    onPlantCrop: (CropId) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CrispCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "اختر بذرة للزراعة",
                style = MaterialTheme.typography.titleLarge,
                color = DeepForest
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CropsData.allCrops.forEach { crop ->
                    val canAfford = playerCoins >= crop.seedCost
                    val owned = world.barn.cropCount(crop.id)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (canAfford) WarmParchment else WarmParchment.copy(alpha = 0.45f))
                            .border(1.dp, if (canAfford) LeafGreen.copy(alpha = 0.4f) else SoftOutline, RoundedCornerShape(16.dp))
                            .clickable(enabled = canAfford) { onPlantCrop(crop.id) }
                            .padding(horizontal = 6.dp, vertical = 10.dp)
                            .testTag("pick_seed_${crop.id.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = when (crop.id) {
                                CropId.WHEAT -> SunbeamGold
                                CropId.CORN -> Color(0xFFE5A100)
                                CropId.CARROT -> Color(0xFFEA6E1E)
                                CropId.TOMATO -> PestCrimson
                            },
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = crop.arabicName,
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepForest
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, null, tint = EarthyBark, modifier = Modifier.size(11.dp))
                            Text(
                                text = "${crop.growthDurationSec}ث",
                                style = MaterialTheme.typography.labelSmall,
                                color = EarthyBark
                            )
                        }
                        Text(
                            text = if (crop.seedCost == 0) "مجاني" else "${crop.seedCost} عملة",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (canAfford) InkBrown else Color.Gray
                        )
                        Text(
                            text = "بالمخزن: $owned",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarnAndMarketBottomSheet(
    world: FarmWorldState,
    onSellCrop: (CropId, Boolean) -> Unit,
    onSellProduct: (ProductId, Boolean) -> Unit,
    onResetFarm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmReset by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CrispCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "المخزن والسوق",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepForest
                )
                Text(
                    text = "الإجمالي: ${world.barn.totalItems()} منتج",
                    style = MaterialTheme.typography.labelLarge,
                    color = EarthyBark
                )
            }

            // Harvested Crops Section
            Text(
                text = "المحاصيل المحصودة",
                style = MaterialTheme.typography.titleMedium,
                color = InkBrown
            )
            CropsData.allCrops.forEach { crop ->
                val count = world.barn.cropCount(crop.id)
                BarnSellRow(
                    title = crop.arabicName,
                    count = count,
                    unitPrice = crop.sellPrice,
                    onSellOne = { onSellCrop(crop.id, false) },
                    onSellAll = { onSellCrop(crop.id, true) }
                )
            }

            // Animal Products Section
            Text(
                text = "منتجات الحيوانات",
                style = MaterialTheme.typography.titleMedium,
                color = InkBrown
            )
            CropsData.allAnimals.forEach { animal ->
                val count = world.barn.productCount(animal.productId)
                BarnSellRow(
                    title = animal.productArabicName,
                    count = count,
                    unitPrice = animal.productSellPrice,
                    onSellOne = { onSellProduct(animal.productId, false) },
                    onSellAll = { onSellProduct(animal.productId, true) }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = { confirmReset = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("reset_farm_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftPestRose,
                    contentColor = PestCrimson
                )
            ) {
                Icon(Icons.Rounded.RestartAlt, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.reset_farm), style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = CrispCream,
            title = { Text(stringResource(R.string.reset_confirm_title), color = PestCrimson) },
            text = { Text(stringResource(R.string.reset_confirm_msg), color = InkBrown) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetFarm()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PestCrimson, contentColor = CrispCream)
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(stringResource(R.string.cancel), color = InkBrown)
                }
            }
        )
    }
}

@Composable
private fun BarnSellRow(
    title: String,
    count: Int,
    unitPrice: Int,
    onSellOne: () -> Unit,
    onSellAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WarmParchment)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$title (×$count)",
                style = MaterialTheme.typography.labelLarge,
                color = DeepForest
            )
            Text(
                text = "سعر الوحدة: $unitPrice عملة",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
                onClick = onSellOne,
                enabled = count > 0,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("بيع ١", style = MaterialTheme.typography.labelSmall)
            }
            Button(
                onClick = onSellAll,
                enabled = count > 0,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SunbeamGold,
                    contentColor = InkBrown
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (count > 0) "الكل (+${count * unitPrice})" else "بيع الكل",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalsCoopBottomSheet(
    world: FarmWorldState,
    onInteractAnimal: (String) -> Unit,
    onBuyAnimal: (AnimalType) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CrispCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "حظيرة الحيوانات والمرعى",
                style = MaterialTheme.typography.titleLarge,
                color = DeepForest
            )

            // Owned Animals
            world.animals.forEach { animal ->
                val def = CropsData.animal(animal.type)
                val feedCrop = CropsData.crop(def.feedCropId)
                val isReady = GameLogic.isAnimalReady(animal)
                val statusText = when {
                    isReady -> "${def.productArabicName} جاهز للجمع!"
                    animal.isFed -> "تنتج ${def.productArabicName} (${def.productionDurationSec - animal.elapsedProductionSec}ث)"
                    else -> "تحتاج ١ ${feedCrop.arabicName} للإطعام"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isReady) SoftSunbeam else WarmParchment)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Pets, null, tint = EarthyBark, modifier = Modifier.size(20.dp))
                        Column {
                            Text(def.arabicName, style = MaterialTheme.typography.labelLarge, color = DeepForest)
                            Text(statusText, style = MaterialTheme.typography.labelSmall, color = InkBrown)
                        }
                    }

                    Button(
                        onClick = { onInteractAnimal(animal.id) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isReady) SunbeamGold else LeafGreen,
                            contentColor = if (isReady) InkBrown else CrispCream
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = when {
                                isReady -> "جمع"
                                animal.isFed -> "قريباً"
                                else -> "إطعام"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Buy New Animals
            Text(
                text = "شراء حيوانات جديدة",
                style = MaterialTheme.typography.titleMedium,
                color = InkBrown
            )

            CropsData.allAnimals.forEach { def ->
                val count = world.animals.count { it.type == def.type }
                val canBuy = world.coins >= def.costCoins && count < GameLogic.MAX_ANIMALS_PER_TYPE
                val feedName = CropsData.crop(def.feedCropId).arabicName

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftSage.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${def.arabicName} ($count/${GameLogic.MAX_ANIMALS_PER_TYPE})",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepForest
                        )
                        Text(
                            text = "تأكل $feedName ← تنتج ${def.productArabicName} (${def.productSellPrice} عملة)",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkBrown
                        )
                    }

                    Button(
                        onClick = { onBuyAnimal(def.type) },
                        enabled = canBuy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SunbeamGold,
                            contentColor = InkBrown
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${def.costCoins}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildAndShopBottomSheet(
    world: FarmWorldState,
    onBuyAnimal: (AnimalType) -> Unit,
    onEnterExpandMode: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lockedPlots = world.plots.filter { !it.isUnlocked }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CrispCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "البناء والشراء",
                style = MaterialTheme.typography.titleLarge,
                color = DeepForest
            )

            // Land Expansion Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SoftSage)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "توسيع أحواض الزراعة",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForest
                    )
                    Text(
                        text = if (lockedPlots.isNotEmpty())
                            "متاح ${lockedPlots.size} قطع أرض خضراء إضافية للفتح"
                        else
                            "تم فتح جميع أراضي المزرعة!",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkBrown
                    )
                }
                if (lockedPlots.isNotEmpty()) {
                    Button(
                        onClick = onEnterExpandMode,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LeafGreen, contentColor = CrispCream)
                    ) {
                        Icon(Icons.Rounded.OpenInFull, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("عرض على الخريطة", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Text(
                text = "حيوانات المزرعة",
                style = MaterialTheme.typography.titleMedium,
                color = InkBrown
            )

            CropsData.allAnimals.forEach { def ->
                val count = world.animals.count { it.type == def.type }
                val canBuy = world.coins >= def.costCoins && count < GameLogic.MAX_ANIMALS_PER_TYPE
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WarmParchment)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${def.arabicName} ($count/${GameLogic.MAX_ANIMALS_PER_TYPE})",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepForest
                        )
                        Text(
                            text = "إنتاج ${def.productArabicName} بقيمة ${def.productSellPrice} عملة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { onBuyAnimal(def.type) },
                        enabled = canBuy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SunbeamGold, contentColor = InkBrown)
                    ) {
                        Text("${def.costCoins} عملة", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
