package dev.deadman.neondeck.ui.record

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.deadman.neondeck.ui.theme.*
import kotlinx.coroutines.delay

enum class RecordingState {
    IDLE,
    RECORDING,
    FINISHED
}

@Composable
fun RecordScreen(
    modifier: Modifier = Modifier
) {
    var recordingState by remember { mutableStateOf(RecordingState.IDLE) }
    var soundName by remember { mutableStateOf("") }
    var seconds by remember { mutableIntStateOf(0) }

    // Timer effect
    LaunchedEffect(recordingState) {
        if (recordingState == RecordingState.RECORDING) {
            seconds = 0
            while (true) {
                delay(1000L)
                seconds++
            }
        }
    }

    val formatTime = remember {
        { totalSeconds: Int ->
            val h = totalSeconds / 3600
            val m = (totalSeconds % 3600) / 60
            val s = totalSeconds % 60
            String.format("%02d:%02d:%02d", h, m, s)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NeonBackground)
            .padding(horizontal = Dimens.ContainerPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Status & Timer Display
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = Dimens.StackLg)
        ) {
            val statusText = when (recordingState) {
                RecordingState.IDLE -> "READY"
                RecordingState.RECORDING -> "RECORDING"
                RecordingState.FINISHED -> "FINISHED"
            }
            val statusColor = when (recordingState) {
                RecordingState.RECORDING -> Color(0xFFFF3B30) // Red
                else -> NeonOnSurfaceVariant
            }

            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            val timerColor = when (recordingState) {
                RecordingState.RECORDING -> NeonPrimaryFixed // Cyan
                else -> NeonSurfaceContainerHighest
            }

            Text(
                text = formatTime(seconds),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = timerColor
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Record Button Area
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(160.dp)
        ) {
            // Button Pulse / Glow Transition
            val pulseTransition = rememberInfiniteTransition(label = "pulse")
            val scale by if (recordingState == RecordingState.RECORDING) {
                pulseTransition.animateFloat(
                    initialValue = 1.0f,
                    targetValue = 1.08f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scale"
                )
            } else {
                remember { mutableStateOf(1.0f) }
            }

            val glowColor = when (recordingState) {
                RecordingState.RECORDING -> Color(0xFFFF3B30) // Red glow
                else -> NeonPrimaryFixed // Cyan glow
            }

            // Glow Background
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .drawBehind {
                        val strokeRadius = size.minDimension / 2
                        if (recordingState == RecordingState.RECORDING) {
                            drawCircle(
                                color = glowColor.copy(alpha = 0.15f),
                                radius = strokeRadius + 20.dp.toPx()
                            )
                            drawCircle(
                                color = glowColor.copy(alpha = 0.35f),
                                radius = strokeRadius + 8.dp.toPx()
                            )
                        } else {
                            drawCircle(
                                color = glowColor.copy(alpha = 0.05f),
                                radius = strokeRadius + 8.dp.toPx()
                            )
                        }
                    }
            )

            // Circular Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size((128 * scale).dp)
                    .clip(CircleShape)
                    .background(NeonSurfaceContainer)
                    .border(
                        BorderStroke(
                            1.dp,
                            if (recordingState == RecordingState.RECORDING) Color(0xFFFF3B30) else NeonPrimaryFixed
                        ),
                        CircleShape
                    )
                    .clickable {
                        recordingState = when (recordingState) {
                            RecordingState.IDLE -> RecordingState.RECORDING
                            RecordingState.RECORDING -> RecordingState.FINISHED
                            RecordingState.FINISHED -> RecordingState.RECORDING
                        }
                    }
            ) {
                val icon = if (recordingState == RecordingState.RECORDING) {
                    Icons.Default.Stop
                } else {
                    Icons.Default.Mic
                }
                val iconTint = if (recordingState == RecordingState.RECORDING) {
                    Color(0xFFFF3B30)
                } else {
                    NeonPrimaryFixed
                }

                Icon(
                    imageVector = icon,
                    contentDescription = "Record Button",
                    tint = iconTint,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Waveform Visualizer
        val isAnimating = recordingState == RecordingState.RECORDING
        WaveformVisualizer(
            isAnimating = isAnimating,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Sound Name Input (only visible/interactable in IDLE and FINISHED states)
        AnimatedVisibility(
            visible = recordingState != RecordingState.RECORDING,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
        ) {
            var isFocused by remember { mutableStateOf(false) }
            val borderBottomColor = if (isFocused) NeonPrimaryFixed else NeonOutline

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .width(280.dp)
                    .drawBehind {
                        val strokeWidth = 1.dp.toPx()
                        val y = size.height - strokeWidth / 2
                        drawLine(
                            color = borderBottomColor,
                            start = androidx.compose.ui.geometry.Offset(0f, y),
                            end = androidx.compose.ui.geometry.Offset(size.width, y),
                            strokeWidth = strokeWidth
                        )
                    }
                    .padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Name",
                    tint = if (isFocused) NeonPrimaryFixed else NeonOnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box(modifier = Modifier.weight(1f)) {
                    if (soundName.isEmpty()) {
                        Text(
                            text = "Sound Name...",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = NeonOnSurfaceVariant.copy(alpha = 0.5f)
                            )
                        )
                    }
                    BasicTextField(
                        value = soundName,
                        onValueChange = { soundName = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = NeonOnSurface
                        ),
                        cursorBrush = SolidColor(NeonPrimaryFixed),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Row (Save / Discard) - visible when FINISHED
        AnimatedVisibility(
            visible = recordingState == RecordingState.FINISHED,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
        ) {
            Row(
                modifier = Modifier.width(280.dp),
                horizontalArrangement = Arrangement.spacedBy(Dimens.GridGutter)
            ) {
                // Discard Button
                Button(
                    onClick = {
                        recordingState = RecordingState.IDLE
                        soundName = ""
                        seconds = 0
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = NeonError
                    ),
                    shape = RoundedCornerShape(Dimens.RadiusLg),
                    border = BorderStroke(1.dp, NeonError.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Discard",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Save Button
                Button(
                    onClick = {
                        // Logic to save (UI state reset in this phase)
                        recordingState = RecordingState.IDLE
                        soundName = ""
                        seconds = 0
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonSurfaceContainer,
                        contentColor = NeonPrimaryFixed
                    ),
                    shape = RoundedCornerShape(Dimens.RadiusLg),
                    border = BorderStroke(1.dp, NeonPrimaryFixed),
                    modifier = Modifier
                        .weight(1f)
                        .drawBehind {
                            // Light active bloom
                            drawCircle(
                                color = NeonPrimaryFixed.copy(alpha = 0.1f),
                                radius = size.minDimension / 2 + 4.dp.toPx()
                            )
                        }
                ) {
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun WaveformVisualizer(
    isAnimating: Boolean,
    modifier: Modifier = Modifier
) {
    val barCount = 28
    // Cache base random heights so they remain static in resting state
    val baseHeights = remember { List(barCount) { (15..45).random() / 100f } }

    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val animValues = List(barCount) { index ->
        if (isAnimating) {
            infiniteTransition.animateFloat(
                initialValue = 0.1f,
                targetValue = (50..100).random() / 100f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = (400..900).random(),
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$index"
            )
        } else {
            remember { mutableStateOf(baseHeights[index]) }
        }
    }

    Row(
        modifier = modifier.clip(RoundedCornerShape(Dimens.RadiusMd)),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Bottom
    ) {
        animValues.forEach { animState ->
            val heightFraction = animState.value
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight(heightFraction)
                    .clip(RoundedCornerShape(topStart = Dimens.RadiusSm, topEnd = Dimens.RadiusSm))
                    .background(NeonPrimaryFixed.copy(alpha = if (isAnimating) 1f else 0.4f))
            )
        }
    }
}

@Preview
@Preview(showBackground = true, backgroundColor = 0xFF190C2D)
@Composable
fun RecordScreenIdlePreview() {
    NeonDeckTheme {
        RecordScreen()
    }
}
