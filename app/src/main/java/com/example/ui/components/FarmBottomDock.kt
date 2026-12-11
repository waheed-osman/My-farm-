package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CropDefinition
import com.example.game.CropId
import com.example.game.CropsData
import com.example.game.FarmActionTool
import com.example.ui.theme.BrookBlue
import com.example.ui.theme.CrispCream
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EarthyBark
import com.example.ui.theme.InkBrown
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SoftBrook
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSunbeam
import com.example.ui.theme.SunbeamGold
import com.example.ui.theme.WarmAmberText
import com.example.ui.theme.WarmClay
import com.example.ui.theme.WarmParchment

@Composable
fun FarmBottomDock(
    selectedTool: FarmActionTool,
    selectedSeed: CropId,
    playerCoins: Int,
    onSelectTool: (FarmActionTool) -> Unit,
    onSelectSeed: (CropId) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CrispCream,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Seed tray appears cleanly when Plant tool is active
            AnimatedVisibility(
                visible = selectedTool == FarmActionTool.PLANT,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CropsData.allCrops.forEach { crop ->
                        SeedChipCard(
                            crop = crop,
                            isSelected = selectedSeed == crop.id,
                            canAfford = playerCoins >= crop.seedCost,
                            onClick = { onSelectSeed(crop.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("seed_option_${crop.id.name.lowercase()}")
                        )
                    }
                }
            }

            // 4 Thumb-friendly Action Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DockActionTab(
                    label = stringResource(R.string.tool_plant),
                    icon = Icons.Rounded.Spa,
                    isSelected = selectedTool == FarmActionTool.PLANT,
                    activeColor = LeafGreen,
                    activeBg = SoftSage,
                    onClick = { onSelectTool(FarmActionTool.PLANT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tool_plant")
                )
                DockActionTab(
                    label = stringResource(R.string.tool_water),
                    icon = Icons.Rounded.WaterDrop,
                    isSelected = selectedTool == FarmActionTool.WATER,
                    activeColor = BrookBlue,
                    activeBg = SoftBrook,
                    onClick = { onSelectTool(FarmActionTool.WATER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tool_water")
                )
                DockActionTab(
                    label = stringResource(R.string.tool_harvest),
                    icon = Icons.Rounded.ShoppingBasket,
                    isSelected = selectedTool == FarmActionTool.HARVEST,
                    activeColor = WarmAmberText,
                    activeBg = SoftSunbeam,
                    onClick = { onSelectTool(FarmActionTool.HARVEST) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tool_harvest")
                )
                DockActionTab(
                    label = stringResource(R.string.tool_info),
                    icon = Icons.Rounded.Info,
                    isSelected = selectedTool == FarmActionTool.SOIL_INFO,
                    activeColor = EarthyBark,
                    activeBg = WarmClay,
                    onClick = { onSelectTool(FarmActionTool.SOIL_INFO) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tool_info")
                )
            }
        }
    }
}

@Composable
private fun SeedChipCard(
    crop: CropDefinition,
    isSelected: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) SoftSage else WarmParchment
    val borderColor = if (isSelected) LeafGreen else SoftOutline

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(CrispCream)
                .border(1.dp, SoftOutline, CircleShape)
        ) {
            Image(
                painter = painterResource(id = crop.imageRes),
                contentDescription = crop.arabicName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Text(
            text = crop.arabicName,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
            color = if (isSelected) DeepForest else InkBrown,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = null,
                tint = if (canAfford) SunbeamGold else Color.Gray,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = "${crop.seedCost}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (canAfford) InkBrown else Color.Gray
            )
        }
    }
}

@Composable
private fun DockActionTab(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    activeColor: Color,
    activeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = if (isSelected) activeBg else WarmParchment.copy(alpha = 0.7f)
    val contentColor = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = if (isSelected) activeColor.copy(alpha = 0.65f) else SoftOutline.copy(alpha = 0.6f)

    Column(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
