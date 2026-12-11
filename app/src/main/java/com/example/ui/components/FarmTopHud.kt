package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameLogic
import com.example.ui.theme.CrispCream
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EarthyBark
import com.example.ui.theme.InkBrown
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSunbeam
import com.example.ui.theme.SunbeamGold
import com.example.ui.theme.WarmAmberText

/**
 * Minimal floating top HUD: Coins, Player Level/XP bar, Barn button, and Sound toggle.
 */
@Composable
fun FarmTopHud(
    coins: Int,
    level: Int,
    xp: Int,
    barnItemCount: Int,
    isMuted: Boolean,
    onBarnClick: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val xpNeeded = GameLogic.xpRequiredForLevel(level).coerceAtLeast(1)
    val xpRatio = (xp.toFloat() / xpNeeded).coerceIn(0f, 1f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Coins Pill
        Surface(
            modifier = Modifier.height(40.dp),
            shape = RoundedCornerShape(99.dp),
            color = SoftSunbeam.copy(alpha = 0.95f),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .border(1.2.dp, SunbeamGold.copy(alpha = 0.7f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = WarmAmberText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "$coins",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkBrown,
                    maxLines = 1
                )
            }
        }

        // Player Level & XP Bar Pill
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
            shape = RoundedCornerShape(99.dp),
            color = SoftSage.copy(alpha = 0.95f),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .border(1.2.dp, LeafGreen.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = SunbeamGold,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "مستوى $level",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                            color = DeepForest
                        )
                        Text(
                            text = "$xp/$xpNeeded",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = DeepForest.copy(alpha = 0.8f)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { xpRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = LeafGreen,
                        trackColor = SoftOutline.copy(alpha = 0.5f)
                    )
                }
            }
        }

        // Quick Barn Button
        Surface(
            onClick = onBarnClick,
            modifier = Modifier
                .height(40.dp)
                .testTag("hud_barn_button"),
            shape = RoundedCornerShape(99.dp),
            color = CrispCream.copy(alpha = 0.95f),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .border(1.2.dp, EarthyBark.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Inventory2,
                    contentDescription = stringResource(R.string.barn_label),
                    tint = EarthyBark,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "$barnItemCount",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = InkBrown
                )
            }
        }

        // Sound Toggle
        Surface(
            shape = CircleShape,
            color = CrispCream.copy(alpha = 0.95f),
            shadowElevation = 4.dp
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("hud_sound_toggle")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    contentDescription = "تبديل الصوت",
                    tint = if (isMuted) SoftOutline else DeepForest,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
