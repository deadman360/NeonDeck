package dev.deadman.neondeck.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.deadman.neondeck.ui.theme.Dimens
import dev.deadman.neondeck.ui.theme.NeonOutlineVariant
import dev.deadman.neondeck.ui.theme.NeonPrimaryContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainer
import dev.deadman.neondeck.ui.theme.NeonOnSurfaceVariant

@Composable
fun NeonSidebar(
    activeTab: Int,
    isExpanded: Boolean,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val sidebarWidth by animateDpAsState(
        targetValue = if (isExpanded) 200.dp else 60.dp,
        animationSpec = tween(durationMillis = 300),
        label = "SidebarWidth"
    )

    val navItems = listOf(
        NavigationItemInfo("Library", Icons.Default.GridView),
        NavigationItemInfo("Explore", Icons.Default.Explore),
        NavigationItemInfo("Record", Icons.Default.Mic),
        NavigationItemInfo("Settings", Icons.Default.Settings)
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(sidebarWidth + 12.dp)
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(
            modifier = Modifier
                .width(sidebarWidth)
                .wrapContentHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(NeonSurfaceContainer)
                .border(BorderStroke(1.dp, NeonOutlineVariant), RoundedCornerShape(20.dp))
                .padding(vertical = Dimens.StackSm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Optional logo area when expanded
            if (isExpanded) {
                Text(
                    text = "NEONDECK",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = NeonPrimaryContainer,
                        letterSpacing = 2.sp
                    ),
                    modifier = Modifier.padding(vertical = Dimens.StackSm)
                )
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Navigation Items
            navItems.forEachIndexed { index, item ->
                val isSelected = activeTab == index
                val tint = if (isSelected) NeonPrimaryContainer else NeonOnSurfaceVariant

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelected(index) }
                        .drawBehind {
                            if (isSelected) {
                                val indicatorWidth = 3.dp.toPx()
                                drawLine(
                                    color = NeonPrimaryContainer,
                                    start = Offset(indicatorWidth / 2, 8.dp.toPx()),
                                    end = Offset(indicatorWidth / 2, size.height - 8.dp.toPx()),
                                    strokeWidth = indicatorWidth
                                )
                            }
                        }
                        .padding(horizontal = if (isExpanded) 16.dp else 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (isExpanded) Arrangement.Start else Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )

                    if (isExpanded) {
                        Spacer(modifier = Modifier.width(Dimens.StackMd))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = tint
                            )
                        )
                    }
                }
            }
        }
    }
}

private data class NavigationItemInfo(
    val label: String,
    val icon: ImageVector
)

@Preview
@Composable
private fun NeonSidebarCollapsedPreview() {
    MaterialTheme {
        NeonSidebar(
            activeTab = 0,
            isExpanded = false,
            onTabSelected = {}
        )
    }
}

@Preview
@Composable
private fun NeonSidebarExpandedPreview() {
    MaterialTheme {
        NeonSidebar(
            activeTab = 0,
            isExpanded = true,
            onTabSelected = {}
        )
    }
}
