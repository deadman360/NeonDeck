package dev.deadman.neondeck.ui.soundboard.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import dev.deadman.neondeck.ui.theme.NeonOutlineVariant
import dev.deadman.neondeck.ui.theme.NeonPrimaryContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerLowest
import kotlin.math.abs

@Composable
fun WaveformTrimmer(
    amplitudes: List<Float>,
    duration: Float,
    trimStart: Float,
    trimEnd: Float,
    onTrimChanged: (start: Float, end: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeHandle by remember { mutableStateOf<ActiveHandle?>(null) }
    val latestTrimStart by rememberUpdatedState(trimStart)
    val latestTrimEnd by rememberUpdatedState(trimEnd)
    val latestDuration by rememberUpdatedState(duration)
    val latestOnTrimChanged by rememberUpdatedState(onTrimChanged)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(NeonSurfaceContainerLowest)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val width = size.width.toFloat()
                            val startX = (latestTrimStart / latestDuration) * width
                            val endX = (latestTrimEnd / latestDuration) * width
                            val threshold = 40.dp.toPx()

                            val distToStart = abs(offset.x - startX)
                            val distToEnd = abs(offset.x - endX)

                            activeHandle = when {
                                distToStart < threshold && distToStart <= distToEnd -> ActiveHandle.Start
                                distToEnd < threshold -> ActiveHandle.End
                                else -> null
                            }
                        },
                        onDrag = { change, dragAmount ->
                            val width = size.width.toFloat()
                            if (width > 0f) {
                                val currentActive = activeHandle
                                if (currentActive != null) {
                                    change.consume()
                                    val deltaSec = (dragAmount.x / width) * latestDuration
                                    val minGapSec = 0.2f
                                    
                                    when (currentActive) {
                                        ActiveHandle.Start -> {
                                            val newStart = (latestTrimStart + deltaSec).coerceIn(0f, latestTrimEnd - minGapSec)
                                            latestOnTrimChanged(newStart, latestTrimEnd)
                                        }
                                        ActiveHandle.End -> {
                                            val newEnd = (latestTrimEnd + deltaSec).coerceIn(latestTrimStart + minGapSec, latestDuration)
                                            latestOnTrimChanged(latestTrimStart, newEnd)
                                        }
                                    }
                                }
                            }
                        },
                        onDragEnd = { activeHandle = null },
                        onDragCancel = { activeHandle = null }
                    )
                }
        ) {
            val width = size.width
            val height = size.height
            val startX = (trimStart / duration) * width
            val endX = (trimEnd / duration) * width

            // 1. Highlight area
            drawRect(
                color = NeonPrimaryContainer.copy(alpha = 0.08f),
                topLeft = Offset(startX, 0f),
                size = Size(endX - startX, height)
            )

            // 2. Draw Waveform bars
            if (amplitudes.isNotEmpty()) {
                val barWidth = 3.dp.toPx()
                val barGap = 2.dp.toPx()
                val totalBars = amplitudes.size
                val spaceNeeded = totalBars * barWidth + (totalBars - 1) * barGap
                val startOffset = (width - spaceNeeded) / 2f
                
                for (i in 0 until totalBars) {
                    val amp = amplitudes[i].coerceIn(0.05f, 1f)
                    val barHeight = amp * height * 0.85f
                    val x = startOffset + i * (barWidth + barGap)
                    val y = height - barHeight - 4.dp.toPx()
                    
                    val isInsideSelection = x in startX..endX
                    val barColor = if (isInsideSelection) NeonPrimaryContainer else NeonOutlineVariant.copy(alpha = 0.5f)
                    
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            }

            // 3. Draw vertical handles and touch handles
            val handleWidth = 4.dp.toPx()
            
            drawLine(
                color = NeonPrimaryContainer.copy(alpha = 0.5f),
                start = Offset(startX, 0f),
                end = Offset(endX, 0f),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = NeonPrimaryContainer.copy(alpha = 0.5f),
                start = Offset(startX, height),
                end = Offset(endX, height),
                strokeWidth = 1.dp.toPx()
            )

            // Left Handle
            drawRoundRect(
                color = NeonPrimaryContainer,
                topLeft = Offset(startX - handleWidth / 2, 0f),
                size = Size(handleWidth, height),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawCircle(
                color = NeonPrimaryContainer,
                radius = 6.dp.toPx(),
                center = Offset(startX, height / 2)
            )
            drawCircle(
                color = Color.White,
                radius = 2.dp.toPx(),
                center = Offset(startX, height / 2)
            )

            // Right Handle
            drawRoundRect(
                color = NeonPrimaryContainer,
                topLeft = Offset(endX - handleWidth / 2, 0f),
                size = Size(handleWidth, height),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawCircle(
                color = NeonPrimaryContainer,
                radius = 6.dp.toPx(),
                center = Offset(endX, height / 2)
            )
            drawCircle(
                color = Color.White,
                radius = 2.dp.toPx(),
                center = Offset(endX, height / 2)
            )
        }
    }
}

private enum class ActiveHandle {
    Start, End
}
