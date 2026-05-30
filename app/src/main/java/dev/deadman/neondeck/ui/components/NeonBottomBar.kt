package dev.deadman.neondeck.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var containerWidth by remember { mutableIntStateOf(0) }

    // Snappy outer container animations for a subtler, faster transition
    val height by animateDpAsState(
        targetValue = if (isExpanded) 180.dp else 64.dp,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.8f),
        label = "BottomBarHeight"
    )
    val width by animateDpAsState(
        targetValue = if (isExpanded) 240.dp else 220.dp,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.8f),
        label = "BottomBarWidth"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isExpanded) 24.dp else 32.dp,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.8f),
        label = "BottomBarCornerRadius"
    )

    // Items horizontal alignment offsets (collapsed = row spaced, expanded = centered)
    val xOffset0 by animateDpAsState(
        targetValue = if (isExpanded) 0.dp else (-60).dp,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.8f),
        label = "xOffset0"
    )
    val xOffset1 by animateDpAsState(
        targetValue = 0.dp,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.8f),
        label = "xOffset1"
    )
    val xOffset2 by animateDpAsState(
        targetValue = if (isExpanded) 0.dp else 60.dp,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.8f),
        label = "xOffset2"
    )

    // Items vertical alignment offsets (collapsed = centered, expanded = column spaced with staggered snappy spring rise effect)
    val yOffset0 by animateDpAsState(
        targetValue = if (isExpanded) (-48).dp else 0.dp,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.8f),
        label = "yOffset0"
    )
    val yOffset1 by animateDpAsState(
        targetValue = if (isExpanded) 0.dp else 0.dp,
        animationSpec = spring(stiffness = 550f, dampingRatio = 0.8f),
        label = "yOffset1"
    )
    val yOffset2 by animateDpAsState(
        targetValue = if (isExpanded) 48.dp else 0.dp,
        animationSpec = spring(stiffness = 400f, dampingRatio = 0.8f),
        label = "yOffset2"
    )

    // Width animation of each individual item to reveal the label
    val itemWidth by animateDpAsState(
        targetValue = if (isExpanded) 140.dp else 24.dp,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.8f),
        label = "itemWidth"
    )

    // Fast fade-in animation for labels
    val labelAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(durationMillis = if (isExpanded) 120 else 50),
        label = "labelAlpha"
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
            .pointerInput(activeTab, isExpanded) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val upOrCancel = withTimeoutOrNull(400) {
                        waitForUpOrCancellation()
                    }
                    if (upOrCancel == null) {
                        // Long press gesture: expand the menu and keep it open
                        onExpandedChange(true)
                        var currentTab = activeTab

                        // Continuously track dragging movements to select items (Apple liquid-glass slide select)
                        while (true) {
                            val event = awaitPointerEvent()
                            val anyPressed = event.changes.any { it.pressed }
                            if (!anyPressed) {
                                break
                            }
                            val change = event.changes.firstOrNull()
                            if (change != null) {
                                val currentY = change.position.y
                                val heightPx = size.height
                                if (heightPx > 0) {
                                    // Divide container height into 3 vertical selection segments
                                    val segment = heightPx / 3f
                                    val index = (currentY / segment).toInt().coerceIn(0, 2)
                                    if (index != currentTab) {
                                        currentTab = index
                                        onTabSelected(index)
                                    }
                                }
                                change.consume()
                            }
                        }
                    } else {
                        // Immediate tap gesture
                        if (isExpanded) {
                            // If already expanded, tapping on an option selects it and collapses the menu
                            val tapY = upOrCancel.position.y
                            val heightPx = size.height
                            if (heightPx > 0) {
                                val segment = heightPx / 3f
                                val tappedIndex = (tapY / segment).toInt().coerceIn(0, 2)
                                onTabSelected(tappedIndex)
                                onExpandedChange(false)
                            }
                        } else {
                            // If collapsed, immediate tab switch based on horizontal position
                            val tapX = upOrCancel.position.x
                            if (containerWidth > 0) {
                                val itemWidthPx = containerWidth / 3f
                                val tappedIndex = (tapX / itemWidthPx).toInt().coerceIn(0, 2)
                                onTabSelected(tappedIndex)
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        items.forEach { item ->
            val index = item.index
            val isSelected = activeTab == index
            val tint = if (isSelected) NeonPrimaryContainer else NeonOnSurfaceVariant

            val xOffset = when (index) {
                0 -> xOffset0
                1 -> xOffset1
                else -> xOffset2
            }
            val yOffset = when (index) {
                0 -> yOffset0
                1 -> yOffset1
                else -> yOffset2
            }

            Box(
                modifier = Modifier
                    .offset(x = xOffset, y = yOffset)
                    .width(itemWidth)
                    .clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                    if (isExpanded) {
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = tint
                            ),
                            modifier = Modifier.graphicsLayer(alpha = labelAlpha),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
