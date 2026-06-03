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
import androidx.compose.runtime.rememberUpdatedState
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
    val latestActiveTab by rememberUpdatedState(activeTab)
    val latestOnTabSelected by rememberUpdatedState(onTabSelected)
    var visualActiveTab by remember(activeTab) { mutableIntStateOf(activeTab) }

    // Outer container animations
    val height by animateDpAsState(
        targetValue = if (isExpanded) 180.dp else 64.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "BottomBarHeight"
    )
    val width by animateDpAsState(
        targetValue = if (isExpanded) 240.dp else 220.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "BottomBarWidth"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isExpanded) 24.dp else 32.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "BottomBarCornerRadius"
    )

    // Items horizontal alignment offsets (collapsed = row spaced, expanded = centered)
    val xOffset0 by animateDpAsState(
        targetValue = if (isExpanded) 0.dp else (-60).dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "xOffset0"
    )
    val xOffset1 by animateDpAsState(
        targetValue = 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "xOffset1"
    )
    val xOffset2 by animateDpAsState(
        targetValue = if (isExpanded) 0.dp else 60.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "xOffset2"
    )

    // Items vertical alignment offsets (collapsed = centered, expanded = column spaced with staggered spring rise effect)
    val yOffset0 by animateDpAsState(
        targetValue = if (isExpanded) (-48).dp else 0.dp,
        animationSpec = spring(stiffness = 250f, dampingRatio = 0.6f),
        label = "yOffset0"
    )
    val yOffset1 by animateDpAsState(
        targetValue = if (isExpanded) 0.dp else 0.dp,
        animationSpec = spring(stiffness = 180f, dampingRatio = 0.6f),
        label = "yOffset1"
    )
    val yOffset2 by animateDpAsState(
        targetValue = if (isExpanded) 48.dp else 0.dp,
        animationSpec = spring(stiffness = 110f, dampingRatio = 0.6f),
        label = "yOffset2"
    )

    // Width animation of each individual item to reveal the label
    val itemWidth by animateDpAsState(
        targetValue = if (isExpanded) 140.dp else 24.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "itemWidth"
    )

    // Fade-in animation for labels
    val labelAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(durationMillis = if (isExpanded) 250 else 80),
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
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(cornerRadius))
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
                        // Long press gesture: expand the menu
                        isExpanded = true
                        var currentTab = latestActiveTab
                        visualActiveTab = latestActiveTab

                        // Continuously track dragging movements to select items (Apple liquid-glass slide select)
                        while (true) {
                            val event = awaitPointerEvent()
                            val anyPressed = event.changes.any { it.pressed }
                            if (!anyPressed) {
                                break
                            }
                            val change = event.changes.firstOrNull()
                            if (change != null) {
                                val fingerDistPx = size.height - change.position.y
                                val libraryTargetPx = 138.dp.toPx()
                                val recordTargetPx = 90.dp.toPx()
                                val settingsTargetPx = 42.dp.toPx()

                                val distToLibrary = kotlin.math.abs(fingerDistPx - libraryTargetPx)
                                val distToRecord = kotlin.math.abs(fingerDistPx - recordTargetPx)
                                val distToSettings = kotlin.math.abs(fingerDistPx - settingsTargetPx)

                                val index = if (distToLibrary < distToRecord && distToLibrary < distToSettings) {
                                    0
                                } else if (distToRecord < distToSettings) {
                                    1
                                } else {
                                    2
                                }

                                if (index != currentTab) {
                                    currentTab = index
                                    visualActiveTab = index
                                }
                                change.consume()
                            }
                        }
                        isExpanded = false
                        latestOnTabSelected(currentTab)
                    } else {
                        // Immediate tap gesture: switch active tab based on horizontal position
                        val tapX = upOrCancel.position.x
                        if (containerWidth > 0) {
                            val itemWidthPx = containerWidth / 3f
                            val tappedIndex = (tapX / itemWidthPx).toInt().coerceIn(0, 2)
                            latestOnTabSelected(tappedIndex)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        items.forEach { item ->
            val index = item.index
            val isSelected = visualActiveTab == index
            val tint = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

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
