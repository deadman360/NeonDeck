package dev.deadman.neondeck.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
        targetValue = if (isExpanded) 240.dp else 72.dp,
        animationSpec = tween(durationMillis = 300),
        label = "SidebarWidth"
    )

    val navItems = listOf(
        NavigationItemInfo("Library", Icons.Default.GridView),
        NavigationItemInfo("Explore", Icons.Default.Explore),
        NavigationItemInfo("Record", Icons.Default.Mic),
        NavigationItemInfo("Settings", Icons.Default.Settings)
    )

    Column(
        modifier = modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .background(NeonSurfaceContainer)
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = NeonOutlineVariant,
                    start = Offset(size.width - strokeWidth / 2, 0f),
                    end = Offset(size.width - strokeWidth / 2, size.height),
                    strokeWidth = strokeWidth
                )
            }
    ) {
        // Logo / Title area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = Dimens.StackMd),
            contentAlignment = Alignment.CenterStart
        ) {
            if (isExpanded) {
                Text(
                    text = "NEONDECK",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = NeonPrimaryContainer,
                        letterSpacing = 0.1.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.StackMd))

        // Navigation Items
        navItems.forEachIndexed { index, item ->
            val isSelected = activeTab == index
            val tint = if (isSelected) NeonPrimaryContainer else NeonOnSurfaceVariant

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clickable { onTabSelected(index) }
                    .drawBehind {
                        if (isSelected) {
                            val indicatorWidth = 2.dp.toPx()
                            drawLine(
                                color = NeonPrimaryContainer,
                                start = Offset(indicatorWidth / 2, 0f),
                                end = Offset(indicatorWidth / 2, size.height),
                                strokeWidth = indicatorWidth
                            )
                        }
                    }
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isExpanded) Arrangement.Start else Arrangement.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )

                if (isExpanded) {
                    Spacer(modifier = Modifier.width(Dimens.StackMd))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = tint
                        )
                    )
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
