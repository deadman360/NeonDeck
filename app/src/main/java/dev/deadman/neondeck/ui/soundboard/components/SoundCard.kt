package dev.deadman.neondeck.ui.soundboard.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.deadman.neondeck.domain.model.Sound
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.BitmapFactory
import java.io.File
import dev.deadman.neondeck.ui.theme.Dimens
import dev.deadman.neondeck.ui.theme.NeonOutlineVariant
import dev.deadman.neondeck.ui.theme.NeonPrimaryContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerLow
import java.util.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun SoundCard(
    sound: Sound,
    onPlayToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPlaying = sound.isPlaying
    var showMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val imageBitmap = remember(sound.imagePath) {
        sound.imagePath?.let { path ->
            val file = File(path)
            if (file.exists()) {
                try {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            } else {
                null
            }
        }
    }

    val borderStroke = if (isPlaying) {
        BorderStroke(1.dp, NeonPrimaryContainer)
    } else {
        BorderStroke(1.dp, NeonOutlineVariant)
    }

    val backgroundColor = if (isPlaying) {
        NeonSurfaceContainer
    } else {
        NeonSurfaceContainerLow
    }

    val infiniteTransition = rememberInfiniteTransition(label = "card_pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_pulse_alpha"
    )

    val containerModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(Dimens.RadiusLg))
        .background(backgroundColor)
        .border(borderStroke, RoundedCornerShape(Dimens.RadiusLg))
        .then(
            if (isPlaying) {
                Modifier.drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NeonPrimaryContainer.copy(alpha = glowAlpha),
                                Color.Transparent
                            ),
                            radius = size.maxDimension
                        )
                    )
                }
            } else Modifier
        )
        .clickable { onPlayToggle() }
        .padding(Dimens.StackSm)

    Box(
        modifier = containerModifier
    ) {
        // Compacter MoreVert action button at the top-right corner (Alignment.TopEnd) wrapping the DropdownMenu
        Box(
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            IconButton(
                onClick = { showMenu = true },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More Options",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Trim") },
                    onClick = {
                        showMenu = false
                        Toast.makeText(context, "Coming Soon", Toast.LENGTH_SHORT).show()
                    },
                    leadingIcon = {
                        Icon(Icons.Default.ContentCut, contentDescription = null)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete") },
                    onClick = {
                        showMenu = false
                        onDelete()
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                )
            }
        }

        // Centered vertical Column
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Square thumbnail image loader
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Dimens.RadiusDefault))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        if (isPlaying) BorderStroke(1.dp, NeonPrimaryContainer.copy(alpha = 0.5f))
                        else BorderStroke(1.dp, NeonOutlineVariant.copy(alpha = 0.3f)),
                        RoundedCornerShape(Dimens.RadiusDefault)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NeonPrimaryContainer.copy(alpha = 0.15f))
                    )
                }

                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Sound Thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Sound Thumbnail Placeholder",
                        tint = if (isPlaying) NeonPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title (maximum 2 lines, centered, ellipsis overflow)
            Text(
                text = sound.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (isPlaying) NeonPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (isPlaying) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Metadata (duration and format) or pulsating volume indicators/playing text.
            if (isPlaying) {
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val pulseAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.4f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(800),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "alpha"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Playing Indicator",
                        tint = NeonPrimaryContainer.copy(alpha = pulseAlpha),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Playing...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NeonPrimaryContainer.copy(alpha = 0.8f)
                        )
                    )
                }
            } else {
                val minutes = (sound.displayDuration / 60).toInt()
                val seconds = (sound.displayDuration % 60).toInt()
                val durationText = String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
                val metadataText = "${durationText} • ${sound.fileFormat.lowercase()}"

                Text(
                    text = metadataText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
