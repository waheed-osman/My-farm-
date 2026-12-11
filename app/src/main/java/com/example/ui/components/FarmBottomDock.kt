package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

@Composable
fun FarmBottomDock(
    activeTab: BottomTab,
    expandMode: Boolean,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CrispCream.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DockActionButton(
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
            DockActionButton(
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
            DockActionButton(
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
            DockActionButton(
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

@Composable
private fun DockActionButton(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    activeColor: Color,
    activeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = if (isSelected) activeBg else WarmParchment.copy(alpha = 0.88f)
    val contentColor = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = if (isSelected) activeColor.copy(alpha = 0.7f) else SoftOutline.copy(alpha = 0.75f)

    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 11.sp,
                lineHeight = 16.sp
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
