package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.CropId
import com.example.game.CropsData
import com.example.game.GameLogic
import com.example.game.NeighborSynergyStatus
import com.example.game.SoilPlot
import com.example.ui.theme.BrookBlue
import com.example.ui.theme.CrispCream
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EarthyBark
import com.example.ui.theme.InkBrown
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MeadowGlow
import com.example.ui.theme.PestCrimson
import com.example.ui.theme.SoftBrook
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SoftPestRose
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSunbeam
import com.example.ui.theme.SunbeamGold
import com.example.ui.theme.WarmParchment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlotDetailBottomSheet(
    plot: SoilPlot,
    synergy: NeighborSynergyStatus,
    playerCoins: Int,
    waterSupply: Int,
    onDismiss: () -> Unit,
    onWaterPlot: () -> Unit,
    onHarvestPlot: () -> Unit,
    onPlantSeed: (CropId) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val crop = plot.plantedCropId?.let(CropsData::get)
    val isReady = crop != null && plot.growthProgress >= crop.growthDays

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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with Crop Portrait or Empty Soil Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(WarmParchment)
                        .border(1.5.dp, SoftOutline, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (crop != null) {
                        Image(
                            painter = painterResource(id = crop.imageRes),
                            contentDescription = crop.arabicName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Grass,
                            contentDescription = null,
                            tint = EarthyBark,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (crop != null) "${crop.arabicName} • الحوض #${plot.index + 1}" else "حوض #${plot.index + 1}",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForest
                    )
                    Text(
                        text = crop?.companionTipArabic ?: stringResource(R.string.empty_plot),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Soil & Growth Metrics
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(WarmParchment)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBarRow(
                    icon = Icons.Rounded.Eco,
                    iconTint = LeafGreen,
                    label = stringResource(R.string.soil_fertility),
                    valueText = "${plot.fertility}%",
                    progress = plot.fertility / 100f,
                    barColor = if (plot.fertility >= 60) LeafGreen else SunbeamGold
                )

                MetricBarRow(
                    icon = Icons.Rounded.WaterDrop,
                    iconTint = BrookBlue,
                    label = stringResource(R.string.soil_moisture),
                    valueText = "${plot.moisture}%",
                    progress = plot.moisture / 100f,
                    barColor = if (plot.moisture >= 30) BrookBlue else PestCrimson
                )

                if (crop != null) {
                    val growthLabel = if (isReady) {
                        stringResource(R.string.ready_to_harvest)
                    } else {
                        "${plot.growthProgress} / ${crop.growthDays} أيام"
                    }
                    MetricBarRow(
                        icon = Icons.Rounded.Spa,
                        iconTint = if (isReady) SunbeamGold else DeepForest,
                        label = stringResource(R.string.growth_progress),
                        valueText = growthLabel,
                        progress = (plot.growthProgress.toFloat() / crop.growthDays.coerceAtLeast(1)).coerceIn(0f, 1f),
                        barColor = if (isReady) SunbeamGold else MeadowGlow
                    )
                }
            }

            // Companion Planting Synergy & Pest Warnings
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.synergies_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBrown
                )

                if (synergy.activeBuffsArabic.isEmpty() && synergy.activeDebuffsArabic.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(WarmParchment.copy(alpha = 0.6f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.no_synergies),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    synergy.activeBuffsArabic.forEach { buff ->
                        SynergyCalloutRow(
                            icon = Icons.Rounded.AutoAwesome,
                            text = buff,
                            bgColor = SoftSage,
                            contentColor = DeepForest
                        )
                    }
                    synergy.activeDebuffsArabic.forEach { debuff ->
                        SynergyCalloutRow(
                            icon = Icons.Rounded.WarningAmber,
                            text = debuff,
                            bgColor = SoftPestRose,
                            contentColor = PestCrimson
                        )
                    }
                }
            }

            // Quick Actions inside Bottom Sheet
            if (crop == null) {
                Text(
                    text = "زراعة سريعة في هذا الحوض:",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBrown
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CropsData.allCrops.forEach { option ->
                        val affordable = playerCoins >= option.seedCost
                        OutlinedButton(
                            onClick = { onPlantSeed(option.id) },
                            enabled = affordable,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = option.arabicName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (affordable) DeepForest else Color.Gray
                                )
                                Text(
                                    text = "${option.seedCost} عملة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (affordable) EarthyBark else Color.Gray
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onWaterPlot,
                        enabled = waterSupply >= GameLogic.WATER_ACTION_COST && plot.moisture < 100,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sheet_water_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftBrook,
                            contentColor = BrookBlue
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "سقي (-${GameLogic.WATER_ACTION_COST} ماء)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (isReady) {
                        Button(
                            onClick = onHarvestPlot,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sheet_harvest_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SunbeamGold,
                                contentColor = InkBrown
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingBasket,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "حصاد الآن",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBarRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    valueText: String,
    progress: Float,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkBrown
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = InkBrown
            )
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = barColor,
            trackColor = SoftOutline.copy(alpha = 0.45f)
        )
    }
}

@Composable
private fun SynergyCalloutRow(
    icon: ImageVector,
    text: String,
    bgColor: Color,
    contentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = contentColor
        )
    }
}
