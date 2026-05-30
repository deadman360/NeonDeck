package dev.deadman.neondeck.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.deadman.neondeck.ui.theme.NeonOutlineVariant
import dev.deadman.neondeck.ui.theme.NeonPrimaryContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainer
import dev.deadman.neondeck.ui.theme.NeonOnSurfaceVariant
import kotlinx.coroutines.withTimeoutOrNull

private data class BottomBarItem(
    val label: String,
    val icon: ImageVector,
    val index: Int
)

@Composable
fun NeonBottomBar(
    activeTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    var containerWidth by remember { mutableIntStateOf(0) }

    val height by animateDpAsState(
        targetValue = if (isExpanded) 220.dp else 64.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "BottomBarHeight"
    )
    val width by animateDpAsState(
        targetValue = if (isExpanded) 280.dp else 220.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "BottomBarWidth"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isExpanded) 20.dp else 32.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "BottomBarCornerRadius"
    )

    val items = listOf(
        BottomBarItem("Library", Icons.Default.GridView, 0),
        BottomBarItem("Record", Icons.Default.Mic, 1),
        BottomBarItem("Settings", Icons.Default.Settings, 2)
    )

    Box(
        modifier = modifier
            .testTag("NeonBottomBar")
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(NeonSurfaceContainer)
            .border(BorderStroke(1.dp, NeonOutlineVariant), RoundedCornerShape(cornerRadius))
            .onGloballyPositioned { coordinates ->
                containerWidth = coordinates.size.width
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val upOrCancel = withTimeoutOrNull(400) {
                        waitForUpOrCancellation()
                    }
                    if (upOrCancel == null) {
                        isExpanded = true
                        waitForUpOrCancellation()
                        isExpanded = false
                    } else {
                        val tapX = upOrCancel.position.x
                        if (containerWidth > 0) {
                            val itemWidth = containerWidth / 3f
                            val tappedIndex = (tapX / itemWidth).toInt().coerceIn(0, 2)
                            onTabSelected(tappedIndex)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (!isExpanded) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = activeTab == item.index
                    val tint = if (isSelected) NeonPrimaryContainer else NeonOnSurfaceVariant
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp, horizontal = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NEONDECK NAVIGATION",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = NeonOnSurfaceVariant,
                        letterSpacing = 1.5.sp
                    )
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items.forEach { item ->
                        val isSelected = activeTab == item.index
                        val tint = if (isSelected) NeonPrimaryContainer else NeonOnSurfaceVariant
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = "${item.label} Icon",
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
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
}
