package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CropId
import com.example.game.CropsData
import com.example.game.FarmActionTool
import com.example.game.GameLogic
import com.example.game.NeighborSynergyStatus
import com.example.game.PestRiskLevel
import com.example.game.SoilPlot
import com.example.ui.theme.BrookBlue
import com.example.ui.theme.CrispCream
import com.example.ui.theme.DeepForest
import com.example.ui.theme.DrySoil
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MeadowGlow
import com.example.ui.theme.MoistSoil
import com.example.ui.theme.PestCrimson
import com.example.ui.theme.RichSoil
import com.example.ui.theme.SoftPestRose
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSunbeam
import com.example.ui.theme.SoilRim
import com.example.ui.theme.SunbeamGold
import com.example.ui.theme.WarmParchment

@Composable
fun FarmGrid(
    plots: List<SoilPlot>,
    selectedTool: FarmActionTool,
    onPlotClick: (Int) -> Unit,
    onPlotLongClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val maxGridWidth = maxWidth.coerceAtMost(440.dp)
        val maxGridHeight = maxHeight

        // Ensure 4x4 grid fits comfortably inside portrait viewport with zero scroll
        val cellAspectRatio = if (maxGridHeight < maxGridWidth * 1.05f) 1.04f else 0.90f

        Surface(
            modifier = Modifier
                .widthIn(max = maxGridWidth)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = SoftSage.copy(alpha = 0.55f),
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp,
                        color = LeafGreen.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                for (row in 0 until GameLogic.GRID_SIZE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        for (col in 0 until GameLogic.GRID_SIZE) {
                            val index = row * GameLogic.GRID_SIZE + col
                            val plot = plots.getOrNull(index)
                            if (plot != null) {
                                val synergy = GameLogic.evaluatePlotSynergy(plot, plots)
                                FarmPlotCard(
                                    plot = plot,
                                    synergy = synergy,
                                    selectedTool = selectedTool,
                                    onClick = { onPlotClick(index) },
                                    onLongClick = { onPlotLongClick(index) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(cellAspectRatio)
                                        .testTag("farm_plot_$index")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FarmPlotCard(
    plot: SoilPlot,
    synergy: NeighborSynergyStatus,
    selectedTool: FarmActionTool,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val crop = plot.plantedCropId?.let(CropsData::get)
    val isReady = crop != null && plot.growthProgress >= crop.growthDays

    val moistureFraction = (plot.moisture / 100f).coerceIn(0f, 1f)
    val soilTopColor by animateColorAsState(
        targetValue = lerp(DrySoil, MoistSoil, moistureFraction),
        label = "soilColor"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "plotPulse")
    val readyPulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "readyAlpha"
    )

    val borderColor = when {
        synergy.pestRiskLevel == PestRiskLevel.INFESTED -> PestCrimson
        isReady -> SunbeamGold.copy(alpha = readyPulse)
        synergy.hasPositiveSynergy -> MeadowGlow
        synergy.pestRiskLevel == PestRiskLevel.WARNING -> SunbeamGold
        else -> SoilRim.copy(alpha = 0.55f)
    }

    val borderWidth = when {
        synergy.pestRiskLevel == PestRiskLevel.INFESTED || isReady || synergy.hasPositiveSynergy -> 2.dp
        else -> 1.2.dp
    }

    // Isometric-feel 3D soil tile with raised lip at the bottom
    Box(
        modifier = modifier
            .shadow(
                elevation = if (synergy.hasPositiveSynergy || isReady) 5.dp else 2.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = if (synergy.hasPositiveSynergy) MeadowGlow else RichSoil
            )
            .clip(RoundedCornerShape(16.dp))
            .background(SoilRim) // 3D earth lip base
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        // Raised top soil face leaving 4.dp isometric bottom rim visible
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            soilTopColor.copy(alpha = 0.92f),
                            soilTopColor
                        )
                    )
                )
        ) {
            // Subtle green glow overlay for companion synergy
            if (synergy.hasPositiveSynergy) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MeadowGlow.copy(alpha = 0.24f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // Soil furrows when empty, or moisture speckles
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (crop == null) {
                    val furrowColor = Color.Black.copy(alpha = 0.14f)
                    for (i in 1..3) {
                        val y = h * (0.30f + i * 0.16f)
                        drawLine(
                            color = furrowColor,
                            start = Offset(w * 0.18f, y),
                            end = Offset(w * 0.82f, y),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top indicators: Fertility + Synergy / Pest icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Soil fertility micro pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = if (plot.fertility >= 60) Color(0xFF9CE69F) else SoftSunbeam,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = "${plot.fertility}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CrispCream
                        )
                    }

                    // Synergy or Pest indicator
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (synergy.hasPositiveSynergy) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(MeadowGlow),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "تآزر إيجابي",
                                    tint = CrispCream,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                        if (synergy.pestRiskLevel != PestRiskLevel.NONE) {
                            val isInfested = synergy.pestRiskLevel == PestRiskLevel.INFESTED
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (isInfested) PestCrimson else SunbeamGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isInfested) Icons.Rounded.BugReport else Icons.Rounded.WarningAmber,
                                    contentDescription = "تحذير آفات",
                                    tint = CrispCream,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }

                // Center Crop / Sprout / Empty Indicator
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (crop == null) {
                        if (selectedTool == FarmActionTool.PLANT) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(CrispCream.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "زراعة",
                                    tint = CrispCream.copy(alpha = 0.72f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    } else if (isReady) {
                        // Ripe illustrated crop portrait inside soft sunlit badge
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(WarmParchment)
                                .border(1.5.dp, SunbeamGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = crop.imageRes),
                                contentDescription = crop.arabicName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    } else {
                        // Growing botanical sprout drawn cleanly on Canvas
                        GrowingCropIllustration(
                            cropId = crop.id,
                            progressFraction = (plot.growthProgress.toFloat() / crop.growthDays.coerceAtLeast(1))
                                .coerceIn(0f, 1f),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Bottom micro bar: Moisture dot + Crop name / stage
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = if (plot.moisture < 25) SoftPestRose else Color(0xFF7FD4FF),
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = "${plot.moisture}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = CrispCream.copy(alpha = 0.92f)
                        )
                    }

                    if (crop != null) {
                        val badgeBg = if (isReady) SunbeamGold else Color.Black.copy(alpha = 0.34f)
                        val badgeText = if (isReady) "جاهز" else "${plot.growthProgress}/${crop.growthDays}"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeBg)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "${crop.arabicName} $badgeText",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isReady) DeepForest else CrispCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GrowingCropIllustration(
    cropId: CropId,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Small earthy mound at base
        drawRoundRect(
            color = Color(0xFF3A2516),
            topLeft = Offset(cx - w * 0.25f, h * 0.78f),
            size = Size(w * 0.50f, h * 0.16f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        if (progressFraction <= 0.05f) {
            // Newly planted seeds
            drawCircle(
                color = Color(0xFFE7C57D),
                radius = w * 0.08f,
                center = Offset(cx - w * 0.09f, h * 0.74f)
            )
            drawCircle(
                color = Color(0xFFD5A957),
                radius = w * 0.07f,
                center = Offset(cx + w * 0.10f, h * 0.76f)
            )
        } else {
            val stemHeight = h * (0.28f + progressFraction * 0.42f)
            val topY = h * 0.80f - stemHeight
            val stemColor = Color(0xFF69C36D)

            // Main stem
            drawLine(
                color = stemColor,
                start = Offset(cx, h * 0.80f),
                end = Offset(cx, topY),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )

            // Left leaf
            val leftLeaf = Path().apply {
                moveTo(cx, topY + stemHeight * 0.45f)
                quadraticTo(cx - w * 0.30f, topY + stemHeight * 0.15f, cx - w * 0.26f, topY + stemHeight * 0.48f)
                quadraticTo(cx - w * 0.12f, topY + stemHeight * 0.62f, cx, topY + stemHeight * 0.45f)
            }
            drawPath(leftLeaf, color = Color(0xFF7AD97E))

            // Right leaf
            val rightLeaf = Path().apply {
                moveTo(cx, topY + stemHeight * 0.25f)
                quadraticTo(cx + w * 0.30f, topY - stemHeight * 0.02f, cx + w * 0.26f, topY + stemHeight * 0.32f)
                quadraticTo(cx + w * 0.12f, topY + stemHeight * 0.44f, cx, topY + stemHeight * 0.25f)
            }
            drawPath(rightLeaf, color = Color(0xFF54B258))

            // Crop-specific budding accent when mid-grown
            if (progressFraction >= 0.45f) {
                val budColor = when (cropId) {
                    CropId.TOMATO -> Color(0xFFFF6B57)
                    CropId.BASIL -> Color(0xFF399E5A)
                    CropId.BEANS -> Color(0xFFA6E26B)
                    CropId.CORN -> Color(0xFFF6C445)
                }
                drawCircle(
                    color = budColor,
                    radius = w * 0.09f,
                    center = Offset(cx, topY + h * 0.04f)
                )
            }
        }
    }
}
