package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.game.CropsData
import com.example.ui.theme.CrispCream
import com.example.ui.theme.DeepForest
import com.example.ui.theme.InkBrown
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.PestCrimson
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SoftPestRose
import com.example.ui.theme.SoftSage
import com.example.ui.theme.WarmParchment

@Composable
fun SettingsModal(
    day: Int,
    totalHarvested: Int,
    onDismiss: () -> Unit,
    onResetFarm: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CrispCream,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepForest
                )

                // Farm summary pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SoftSage)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "اليوم الحالي",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForest
                        )
                        Text(
                            text = "$day",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkBrown
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "المحاصيل المحصودة",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForest
                        )
                        Text(
                            text = "$totalHarvested",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkBrown
                        )
                    }
                }

                // Companion Planting Guide
                Text(
                    text = stringResource(R.string.companion_guide_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBrown
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CropsData.allCrops.forEach { crop ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(WarmParchment)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, SoftOutline, CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = crop.imageRes),
                                    contentDescription = crop.arabicName,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${crop.arabicName} (${crop.growthDays} أيام • بيع ${crop.baseSellPrice})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepForest
                                )
                                Text(
                                    text = crop.companionTipArabic,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Reset Farm button
                Button(
                    onClick = { confirmReset = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_farm_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftPestRose,
                        contentColor = PestCrimson
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.reset_farm),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = stringResource(R.string.close),
                        style = MaterialTheme.typography.labelLarge,
                        color = LeafGreen
                    )
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = CrispCream,
            title = {
                Text(
                    text = stringResource(R.string.reset_confirm_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = PestCrimson
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_confirm_msg),
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkBrown
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetFarm()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PestCrimson,
                        contentColor = CrispCream
                    ),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(text = stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(text = stringResource(R.string.cancel), color = InkBrown)
                }
            }
        )
    }
}
