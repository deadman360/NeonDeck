package dev.deadman.neondeck.ui.soundboard

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.deadman.neondeck.ui.soundboard.components.WaveformTrimmer
import dev.deadman.neondeck.ui.theme.Dimens
import dev.deadman.neondeck.ui.theme.NeonOutline
import dev.deadman.neondeck.ui.theme.NeonOutlineVariant
import dev.deadman.neondeck.ui.theme.NeonPrimaryContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerLow
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerHighest
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import java.io.File
import java.util.Locale

@Composable
fun AddSoundDialog(
    viewModel: AddSoundViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.loadAudio(context, uri)
            }
        }
    )

    LaunchedEffect(Unit) {
        viewModel.reset()
    }

    Dialog(
        onDismissRequest = onDismiss,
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
                        text = "New Sound",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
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
                    // Image Selector
                    ImageSelector(
                        selectedImageUri = selectedImageUri,
                        onImageSelected = { selectedImageUri = it },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(Dimens.StackLg))

                    when (val currentState = state) {
                        is AddSoundState.Idle -> {
                            Spacer(modifier = Modifier.height(Dimens.StackSm))
                            SelectAudioButton(onClick = { audioPickerLauncher.launch("audio/*") })
                        }
                        is AddSoundState.ProcessingWaveform -> {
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
                        }
                        is AddSoundState.AudioLoaded -> {
                            var isFocused by remember { mutableStateOf(false) }
                            val bottomBorderColor = if (isFocused) NeonPrimaryContainer else NeonOutlineVariant

                            Text(
                                text = "SOUND NAME",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 1.sp
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehindBorderBottom(bottomBorderColor, 1.dp)
                                    .padding(vertical = 8.dp)
                            ) {
                                if (currentState.title.isEmpty()) {
                                    Text(
                                        text = "e.g., Synth Stab",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        )
                                    )
                                }
                                BasicTextField(
                                    value = currentState.title,
                                    onValueChange = { viewModel.updateTitle(it) },
                                    textStyle = LocalTextStyle.current.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp
                                    ),
                                    cursorBrush = SolidColor(NeonPrimaryContainer),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { isFocused = it.isFocused }
                                )
                            }

                            Spacer(modifier = Modifier.height(Dimens.StackLg))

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
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = String.format(
                                        Locale.getDefault(),
                                        "%.1fs - %.1fs",
                                        currentState.trimStart,
                                        currentState.trimEnd
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = NeonPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(Dimens.StackSm))

                            WaveformTrimmer(
                                amplitudes = currentState.amplitudes,
                                duration = currentState.duration,
                                trimStart = currentState.trimStart,
                                trimEnd = currentState.trimEnd,
                                onTrimChanged = { start, end -> viewModel.updateTrim(start, end) }
                            )
                        }
                        is AddSoundState.Saving -> {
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
                                        text = "Cropping and saving audio files...",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                        is AddSoundState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Dimens.StackMd),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Error: ${currentState.message}",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = MaterialTheme.colorScheme.error
                                    )
                                )
                                Spacer(modifier = Modifier.height(Dimens.StackMd))
                                SelectAudioButton(onClick = { audioPickerLauncher.launch("audio/*") })
                            }
                        }
                        is AddSoundState.Success -> {
                            // Handled by dismiss closure
                        }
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
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Cancel",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(Dimens.StackMd))

                    val isSaveEnabled = state is AddSoundState.AudioLoaded &&
                            (state as AddSoundState.AudioLoaded).title.isNotBlank()

                    TextButton(
                        onClick = { viewModel.saveSound(context, selectedImageUri, onComplete = onDismiss) },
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

@Composable
private fun SelectAudioButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.RadiusLg))
            .background(NeonSurfaceContainerLow)
            .border(BorderStroke(1.dp, NeonOutlineVariant), RoundedCornerShape(Dimens.RadiusLg))
            .clickable { onClick() }
            .padding(vertical = Dimens.StackMd, horizontal = Dimens.ContainerPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.UploadFile,
            contentDescription = "Select Audio Icon",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(Dimens.StackSm))
        Text(
            text = "Select Audio File",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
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

private fun Modifier.drawDashedBorder(color: Color, strokeWidth: Dp, dashWidth: Dp): Modifier = this.drawBehind {
    val stroke = strokeWidth.toPx()
    val dash = dashWidth.toPx()
    drawRoundRect(
        color = color,
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f)
        ),
        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
    )
}

@Composable
fun ImageSelector(
    selectedImageUri: Uri?,
    onImageSelected: (Uri?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val singlePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> onImageSelected(uri) }
    )

    val imageBitmap = remember(selectedImageUri) {
        if (selectedImageUri != null) {
            try {
                context.contentResolver.openInputStream(selectedImageUri)?.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        } else {
            null
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Preview Area (Square)
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(Dimens.RadiusXl))
                .background(NeonSurfaceContainerLow)
                .run {
                    if (imageBitmap == null) {
                        this.drawDashedBorder(NeonOutlineVariant, 2.dp, 8.dp)
                    } else {
                        this.border(
                            BorderStroke(1.dp, NeonOutlineVariant),
                            RoundedCornerShape(Dimens.RadiusXl)
                        )
                    }
                }
                .clickable {
                    singlePhotoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Selected image preview",
                    modifier = Modifier.size(96.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "Add Thumbnail",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "THUMBNAIL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.StackSm))

        // "SELECT IMAGE" Button
        Button(
            onClick = {
                singlePhotoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonSurfaceContainerLow,
                contentColor = NeonPrimaryContainer
            ),
            border = BorderStroke(1.dp, NeonOutlineVariant),
            shape = RoundedCornerShape(Dimens.RadiusDefault),
            modifier = Modifier.height(36.dp)
        ) {
            Text(
                text = "SELECT IMAGE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )
        }
    }
}
