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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.BottomTab
import com.example.game.FarmViewModel
import com.example.ui.components.AnimalsCoopBottomSheet
import com.example.ui.components.BarnAndMarketBottomSheet
import com.example.ui.components.BuildAndShopBottomSheet
import com.example.ui.components.FarmBottomDock
import com.example.ui.components.FarmTopHud
import com.example.ui.components.FarmWorldCanvas
import com.example.ui.components.SeedPickerBottomSheet
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EcoFarmTheme
import com.example.ui.theme.PestCrimson
import com.example.ui.theme.SoftPestRose
import com.example.ui.theme.SoftSage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcoFarmTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    EcoFarmWorldScreen()
                }
            }
        }
    }
}

@Composable
fun EcoFarmWorldScreen(
    viewModel: FarmViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val world = uiState.world

    Box(modifier = Modifier.fillMaxSize()) {
        // Large Scrollable / Pannable 2D Farm World Map
        FarmWorldCanvas(
            world = world,
            floatingPopups = uiState.floatingPopups,
            onPlotTapped = viewModel::onPlotTapped,
            onAnimalTapped = viewModel::onAnimalTapped,
            onBarnTapped = { viewModel.selectBottomTab(BottomTab.BARN) },
            modifier = Modifier.fillMaxSize()
        )

        // Minimal Floating Top HUD
        FarmTopHud(
            coins = world.coins,
            level = world.level,
            xp = world.xp,
            barnItemCount = world.barn.totalItems(),
            isMuted = world.isMuted,
            onBarnClick = { viewModel.selectBottomTab(BottomTab.BARN) },
            onToggleMute = viewModel::toggleMute,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )

        // Transient feedback toast pill above bottom dock
        AnimatedVisibility(
            visible = uiState.feedbackMessage != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 104.dp, start = 20.dp, end = 20.dp)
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

        // Compact, Unclipped Bottom Bar
        FarmBottomDock(
            activeTab = uiState.activeTab,
            expandMode = world.expandMode,
            onSelectTab = viewModel::selectBottomTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Seed Picker Bottom Sheet (opens on tapping any empty plot)
    if (uiState.seedPickerPlotId != null) {
        SeedPickerBottomSheet(
            playerCoins = world.coins,
            world = world,
            onPlantCrop = viewModel::plantInSelectedPlot,
            onDismiss = viewModel::dismissModal
        )
    }

    // Bottom Tab Modals
    when (uiState.activeTab) {
        BottomTab.BARN -> {
            BarnAndMarketBottomSheet(
                world = world,
                onSellCrop = viewModel::sellCrop,
                onSellProduct = viewModel::sellProduct,
                onResetFarm = viewModel::resetFarm,
                onDismiss = viewModel::dismissModal
            )
        }
        BottomTab.ANIMALS -> {
            AnimalsCoopBottomSheet(
                world = world,
                onInteractAnimal = viewModel::onAnimalTapped,
                onBuyAnimal = viewModel::buyAnimal,
                onDismiss = viewModel::dismissModal
            )
        }
        BottomTab.SHOP -> {
            BuildAndShopBottomSheet(
                world = world,
                onBuyAnimal = viewModel::buyAnimal,
                onEnterExpandMode = {
                    viewModel.dismissModal()
                    viewModel.selectBottomTab(BottomTab.EXPAND)
                },
                onDismiss = viewModel::dismissModal
            )
        }
        BottomTab.NONE, BottomTab.EXPAND -> Unit
    }
}
