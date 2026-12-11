package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.FarmActionTool
import com.example.game.FarmViewModel
import com.example.game.GameLogic
import com.example.ui.components.FarmBottomDock
import com.example.ui.components.FarmGrid
import com.example.ui.components.FarmTopHud
import com.example.ui.components.PlotDetailBottomSheet
import com.example.ui.components.SettingsModal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EcoFarmTheme
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.PestCrimson
import com.example.ui.theme.SoftPestRose
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SunlitLinen
import com.example.ui.theme.WarmParchment

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcoFarmTheme {
                // Enforce full Arabic RTL layout across the entire application
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    EcoFarmScreen()
                }
            }
        }
    }
}

@Composable
fun EcoFarmScreen(
    viewModel: FarmViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val gameState = uiState.gameState

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SoftSage.copy(alpha = 0.48f),
                        SunlitLinen,
                        WarmParchment
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD Bar
            FarmTopHud(
                day = gameState.day,
                coins = gameState.coins,
                waterSupply = gameState.waterSupply,
                maxWaterSupply = gameState.maxWaterSupply,
                onNextDayClick = viewModel::advanceDay,
                onSettingsClick = viewModel::openSettings
            )

            // Subtle contextual hint / active tool banner
            ActiveToolBanner(
                selectedTool = gameState.selectedTool,
                isFarmEmpty = gameState.plots.all { it.plantedCropId == null },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )

            // Center 4x4 Farm Grid
            FarmGrid(
                plots = gameState.plots,
                selectedTool = gameState.selectedTool,
                onPlotClick = viewModel::onPlotTapped,
                onPlotLongClick = viewModel::inspectPlot,
                modifier = Modifier.weight(1f)
            )

            // Bottom Thumb-Friendly Dock
            FarmBottomDock(
                selectedTool = gameState.selectedTool,
                selectedSeed = gameState.selectedSeed,
                playerCoins = gameState.coins,
                onSelectTool = viewModel::selectTool,
                onSelectSeed = viewModel::selectSeed
            )
        }

        // Transient feedback pill floating cleanly above the bottom dock
        AnimatedVisibility(
            visible = uiState.feedbackMessage != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 148.dp, start = 20.dp, end = 20.dp)
        ) {
            val msg = uiState.feedbackMessage.orEmpty()
            val bg = if (uiState.feedbackIsWarning) SoftPestRose else SoftSage
            val fg = if (uiState.feedbackIsWarning) PestCrimson else DeepForest
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bg,
                shadowElevation = 6.dp,
                modifier = Modifier.border(1.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.feedbackIsWarning) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }
    }

    // Plot Detail Bottom Sheet Modal
    val inspectedIndex = uiState.inspectedPlotIndex
    if (inspectedIndex != null) {
        val plot = gameState.plots.getOrNull(inspectedIndex)
        if (plot != null) {
            val synergy = GameLogic.evaluatePlotSynergy(plot, gameState.plots)
            PlotDetailBottomSheet(
                plot = plot,
                synergy = synergy,
                playerCoins = gameState.coins,
                waterSupply = gameState.waterSupply,
                onDismiss = viewModel::dismissPlotInspection,
                onWaterPlot = viewModel::waterInspectedPlot,
                onHarvestPlot = viewModel::harvestInspectedPlot,
                onPlantSeed = viewModel::plantInInspectedPlot
            )
        }
    }

    // Settings & Companion Planting Guide Modal
    if (uiState.showSettingsModal) {
        SettingsModal(
            day = gameState.day,
            totalHarvested = gameState.totalHarvested,
            onDismiss = viewModel::dismissSettings,
            onResetFarm = viewModel::resetFarm
        )
    }
}

@Composable
private fun ActiveToolBanner(
    selectedTool: FarmActionTool,
    isFarmEmpty: Boolean,
    modifier: Modifier = Modifier
) {
    val hintText = when {
        isFarmEmpty && selectedTool == FarmActionTool.PLANT ->
            "اختر بذرة من الأسفل ثم اضغط على حوض تربة للبدء • الريحان يحمي الذرة!"
        selectedTool == FarmActionTool.PLANT ->
            "اضغط على حوض فارغ لزراعة البذرة المختارة (أو مطولاً للتفاصيل)"
        selectedTool == FarmActionTool.WATER ->
            "اضغط على أي حوض لسقيه (+٣٥٪ رطوبة بتكلفة ١٥ ماء)"
        selectedTool == FarmActionTool.HARVEST ->
            "اضغط على المحاصيل الناضجة لحصادها وكسب العملات"
        selectedTool == FarmActionTool.SOIL_INFO ->
            "اضغط على أي حوض لعرض حالة التربة وتأثيرات الجيران"
        else -> ""
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(WarmParchment.copy(alpha = 0.85f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = LeafGreen,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = hintText,
            style = MaterialTheme.typography.bodyMedium,
            color = DeepForest
        )
    }
}
