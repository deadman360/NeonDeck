package dev.deadman.neondeck.ui.soundboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.ui.components.NeonBottomBar
import dev.deadman.neondeck.ui.record.RecordScreen
import dev.deadman.neondeck.ui.soundboard.components.SoundCard
import dev.deadman.neondeck.ui.soundboard.components.TrimSoundDialog
import dev.deadman.neondeck.ui.theme.Dimens
// Theme imports removed

import org.koin.androidx.compose.koinViewModel
import dev.deadman.neondeck.ui.record.RecordViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundboardScreen(
    viewModel: SoundboardViewModel,
    onAddSoundClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recordViewModel: RecordViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var isSearching by remember { mutableStateOf(false) }
    var soundToDelete by remember { mutableStateOf<Sound?>(null) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Library, 1: Record, 2: Settings

    val soundBeingTrimmed by viewModel.soundBeingTrimmed.collectAsState()
    val isDecodingWaveform by viewModel.isDecodingWaveform.collectAsState()
    val trimAmplitudes by viewModel.trimAmplitudes.collectAsState()
    val trimStart by viewModel.trimStart.collectAsState()
    val trimEnd by viewModel.trimEnd.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    val focusManager = LocalFocusManager.current

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        if (isSearching) {
                            var isFocused by remember { mutableStateOf(false) }
                            val bottomBorderColor = if (isFocused) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.outline

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 16.dp)
                                    .drawBehindBorderBottom(bottomBorderColor, 1.dp)
                                    .padding(vertical = 8.dp)
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search sounds...",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                                    textStyle = LocalTextStyle.current.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primaryContainer),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        imeAction = ImeAction.Search
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onSearch = { focusManager.clearFocus() }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { isFocused = it.isFocused }
                                )
                            }
                        } else {
                            Text(
                                text = "NEONDECK",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    letterSpacing = 0.1.sp
                                )
                            )
                        }
                    },
                    actions = {
                        if (isSearching) {
                            IconButton(onClick = {
                                isSearching = false
                                viewModel.onSearchQueryChanged("")
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            IconButton(onClick = { isSearching = true }) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.statusBarsPadding()
                )
            },
            floatingActionButton = {
                if (activeTab == 0) {
                    FloatingActionButton(
                        onClick = onAddSoundClick,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(Dimens.RadiusLg),
                        modifier = Modifier.padding(bottom = 80.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Sound",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    0 -> {
                        LibraryContent(
                            state = state,
                            onPlayToggle = { viewModel.togglePlay(it) },
                            onDeleteClick = { soundToDelete = it },
                            onTrimClick = { viewModel.startTrimming(it) }
                        )
                    }
                    1 -> RecordScreen(viewModel = recordViewModel)
                    2 -> dev.deadman.neondeck.ui.settings.SettingsScreen()
                }
            }
        }

        NeonBottomBar(
            activeTab = activeTab,
            onTabSelected = { activeTab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        )
    }

    soundToDelete?.let { sound ->
        AlertDialog(
            onDismissRequest = { soundToDelete = null },
            title = {
                Text(
                    text = "Delete Sound",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${sound.title}'? This will permanently delete the audio file from your device.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSound(sound)
                        soundToDelete = null
                    }
                ) {
                    Text(
                        text = "DELETE",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { soundToDelete = null }) {
                    Text(
                        text = "CANCEL",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(Dimens.RadiusXl),
            modifier = Modifier.border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(Dimens.RadiusXl))
        )
    }

    soundBeingTrimmed?.let { sound ->
        TrimSoundDialog(
            sound = sound,
            isDecodingWaveform = isDecodingWaveform,
            trimAmplitudes = trimAmplitudes,
            trimStart = trimStart,
            trimEnd = trimEnd,
            onTrimChanged = { start, end -> viewModel.updateTrim(start, end) },
            onSave = { viewModel.saveTrim(context) },
            onCancel = { viewModel.cancelTrimming() }
        )
    }
}

@Composable
private fun LibraryContent(
    state: SoundboardState,
    onPlayToggle: (Sound) -> Unit,
    onDeleteClick: (Sound) -> Unit,
    onTrimClick: (Sound) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.ContainerPadding)
    ) {
        Text(
            text = "MY SOUNDS",
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.padding(top = Dimens.StackMd, bottom = Dimens.StackMd)
        )

        when (state) {
            is SoundboardState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primaryContainer)
                }
            }
            is SoundboardState.Success -> {
                val sounds = state.sounds
                if (sounds.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No sounds in your library.\nTap '+' to import and trim audio.",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 120.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Dimens.GridGutter),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Dimens.GridGutter)
                    ) {
                        items(sounds, key = { it.id }) { sound ->
                            SoundCard(
                                sound = sound,
                                onPlayToggle = { onPlayToggle(sound) },
                                onDelete = { onDeleteClick(sound) },
                                onTrim = { onTrimClick(sound) }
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
