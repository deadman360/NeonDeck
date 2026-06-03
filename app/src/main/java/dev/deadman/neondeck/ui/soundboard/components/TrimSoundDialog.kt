package dev.deadman.neondeck.ui.soundboard.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.ui.theme.Dimens
import dev.deadman.neondeck.ui.theme.NeonOutlineVariant
import dev.deadman.neondeck.ui.theme.NeonPrimaryContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerLow
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerHighest
import java.util.Locale

@Composable
fun TrimSoundDialog(
    sound: Sound,
    isDecodingWaveform: Boolean,
    trimAmplitudes: List<Float>,
    trimStart: Float,
    trimEnd: Float,
    isPreviewPlaying: Boolean,
    onPreviewToggle: () -> Unit,
    onTrimChanged: (Float, Float) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(Dimens.RadiusXl))
                .background(NeonSurfaceContainer)
                .border(BorderStroke(1.dp, NeonOutlineVariant), RoundedCornerShape(Dimens.RadiusXl))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehindBorderBottom(NeonOutlineVariant, 1.dp)
                        .padding(horizontal = Dimens.ContainerPadding, vertical = Dimens.StackMd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Trim Sound",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Dialog",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.ContainerPadding)
                ) {
                    Text(
                        text = "SOUND TITLE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = sound.title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(Dimens.StackLg))

                    if (isDecodingWaveform) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = NeonPrimaryContainer)
                                Spacer(modifier = Modifier.height(Dimens.StackMd))
                                Text(
                                    text = "Decoding audio & generating waveform...",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TRIM RANGE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 1.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = onPreviewToggle,
                                modifier = Modifier.size(24.dp)
                            ) {
                                val icon = if (isPreviewPlaying) Icons.Default.Stop else Icons.Default.PlayArrow
                                val tint = if (isPreviewPlaying) NeonPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                Icon(
                                    imageVector = icon,
                                    contentDescription = if (isPreviewPlaying) "Stop Preview" else "Play Preview",
                                    tint = tint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "%.1fs - %.1fs",
                                    trimStart,
                                    trimEnd
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = NeonPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimens.StackSm))

                        WaveformTrimmer(
                            amplitudes = trimAmplitudes,
                            duration = sound.duration,
                            trimStart = trimStart,
                            trimEnd = trimEnd,
                            onTrimChanged = onTrimChanged
                        )
                    }
                }

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NeonSurfaceContainerLow)
                        .drawBehindBorderTop(NeonOutlineVariant, 1.dp)
                        .padding(horizontal = Dimens.ContainerPadding, vertical = Dimens.StackMd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
                ) {
                    TextButton(onClick = onCancel) {
                        Text(
                            text = "Cancel",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(Dimens.StackMd))

                    val isSaveEnabled = !isDecodingWaveform

                    TextButton(
                        onClick = onSave,
                        enabled = isSaveEnabled,
                        modifier = Modifier
                            .clip(RoundedCornerShape(Dimens.RadiusDefault))
                            .background(
                                if (isSaveEnabled) NeonSurfaceContainerHighest else Color.Transparent
                            )
                            .border(
                                BorderStroke(
                                    1.dp,
                                    if (isSaveEnabled) NeonPrimaryContainer else NeonOutlineVariant
                                ),
                                RoundedCornerShape(Dimens.RadiusDefault)
                            )
                            .padding(horizontal = Dimens.StackMd, vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save Icon",
                                tint = if (isSaveEnabled) NeonPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Save",
                                color = if (isSaveEnabled) NeonPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.drawBehindBorderBottom(color: Color, widthDp: Dp): Modifier = this.drawBehind {
    val strokeWidth = widthDp.toPx()
    val y = size.height - strokeWidth / 2
    drawLine(
        color = color,
        start = androidx.compose.ui.geometry.Offset(0f, y),
        end = androidx.compose.ui.geometry.Offset(size.width, y),
        strokeWidth = strokeWidth
    )
}

private fun Modifier.drawBehindBorderTop(color: Color, widthDp: Dp): Modifier = this.drawBehind {
    val strokeWidth = widthDp.toPx()
    val y = strokeWidth / 2
    drawLine(
        color = color,
        start = androidx.compose.ui.geometry.Offset(0f, y),
        end = androidx.compose.ui.geometry.Offset(size.width, y),
        strokeWidth = strokeWidth
    )
}
