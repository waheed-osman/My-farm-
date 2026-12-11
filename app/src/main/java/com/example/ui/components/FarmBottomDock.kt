package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pets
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BottomTab
import com.example.ui.theme.CrispCream
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EarthyBark
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSunbeam
import com.example.ui.theme.WarmAmberText
import com.example.ui.theme.WarmClay
import com.example.ui.theme.WarmParchment

/**
 * Slim floating icon-first bottom dock (~56.dp pill bar) that stays compact in both
 * Portrait and Landscape screens without eating vertical gameplay space.
 */
@Composable
fun FarmBottomDock(
    activeTab: BottomTab,
    expandMode: Boolean,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            color = CrispCream.copy(alpha = 0.94f),
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftOutline.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SlimDockItem(
                    label = stringResource(R.string.shop_tab),
                    icon = Icons.Rounded.AddBusiness,
                    isSelected = activeTab == BottomTab.SHOP,
                    activeColor = DeepForest,
                    activeBg = SoftSage,
                    onClick = { onSelectTab(BottomTab.SHOP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_shop")
                )
                SlimDockItem(
                    label = stringResource(R.string.animals_tab),
                    icon = Icons.Rounded.Pets,
                    isSelected = activeTab == BottomTab.ANIMALS,
                    activeColor = WarmAmberText,
                    activeBg = SoftSunbeam,
                    onClick = { onSelectTab(BottomTab.ANIMALS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_animals")
                )
                SlimDockItem(
                    label = stringResource(R.string.barn_tab),
                    icon = Icons.Rounded.Inventory2,
                    isSelected = activeTab == BottomTab.BARN,
                    activeColor = EarthyBark,
                    activeBg = WarmClay,
                    onClick = { onSelectTab(BottomTab.BARN) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_barn")
                )
                SlimDockItem(
                    label = stringResource(R.string.expand_tab),
                    icon = Icons.Rounded.OpenInFull,
                    isSelected = expandMode || activeTab == BottomTab.EXPAND,
                    activeColor = LeafGreen,
                    activeBg = SoftSage,
                    onClick = { onSelectTab(BottomTab.EXPAND) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_expand")
                )
            }
        }
    }
}

@Composable
private fun SlimDockItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    activeColor: Color,
    activeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = if (isSelected) activeBg else WarmParchment.copy(alpha = 0.72f)
    val contentColor = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = if (isSelected) activeColor.copy(alpha = 0.65f) else Color.Transparent

    Column(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 10.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
