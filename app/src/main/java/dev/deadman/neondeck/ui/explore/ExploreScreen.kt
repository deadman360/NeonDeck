package dev.deadman.neondeck.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.deadman.neondeck.ui.theme.Dimens
import dev.deadman.neondeck.ui.theme.NeonBackground
import dev.deadman.neondeck.ui.theme.NeonDeckTheme
import dev.deadman.neondeck.ui.theme.NeonOutline
import dev.deadman.neondeck.ui.theme.NeonOutlineVariant
import dev.deadman.neondeck.ui.theme.NeonPrimaryContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerHighest
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerLow

data class FeaturedSoundboard(
    val id: String,
    val title: String,
    val creatorName: String,
    val gradientColors: List<Color>
)

data class TrendingSound(
    val id: String,
    val title: String,
    val tags: List<String>,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var activePlayingId by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    val featuredSoundboards = remember {
        listOf(
            FeaturedSoundboard(
                id = "1",
                title = "Synthwave Essentials",
                creatorName = "NeonKnights",
                gradientColors = listOf(Color(0xFF8A2387), Color(0xFFE94057), Color(0xFFF27121))
            ),
            FeaturedSoundboard(
                id = "2",
                title = "8-Bit Arcade",
                creatorName = "RetroDave",
                gradientColors = listOf(Color(0xFF11998E), Color(0xFF38EF7D))
            ),
            FeaturedSoundboard(
                id = "3",
                title = "Heavy Bass Drops",
                creatorName = "SubSonic",
                gradientColors = listOf(Color(0xFF7F00FF), Color(0xFFFF007F))
            ),
            FeaturedSoundboard(
                id = "4",
                title = "Studio Vocals",
                creatorName = "VoxMaster",
                gradientColors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
            )
        )
    }

    val trendingSounds = remember {
        listOf(
            TrendingSound(
                id = "t1",
                title = "Victory Fanfare",
                tags = listOf("GAMING"),
                icon = Icons.Default.EmojiEvents
            ),
            TrendingSound(
                id = "t2",
                title = "Cinematic Bass Drop",
                tags = listOf("SFX", "HEAVY"),
                icon = Icons.Default.GraphicEq
            ),
            TrendingSound(
                id = "t3",
                title = "Retro Jump",
                tags = listOf("ARCADE"),
                icon = Icons.Default.SportsEsports
            )
        )
    }

    // Filter featured and trending items if search query is not empty
    val filteredSoundboards = remember(searchQuery) {
        if (searchQuery.isBlank()) featuredSoundboards
        else featuredSoundboards.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.creatorName.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredTrendingSounds = remember(searchQuery) {
        if (searchQuery.isBlank()) trendingSounds
        else trendingSounds.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.tags.any { tag -> tag.contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NeonBackground)
            .padding(horizontal = Dimens.ContainerPadding)
    ) {
        // Search Bar (Minimal bottom border styling)
        var isSearchFocused by remember { mutableStateOf(false) }
        val searchBorderColor = if (isSearchFocused) NeonPrimaryContainer else NeonOutlineVariant
        val searchIconTint = if (isSearchFocused) NeonPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.StackMd)
                .drawBehindBorderBottom(searchBorderColor, 1.dp)
                .padding(bottom = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Icon",
                    tint = searchIconTint,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(Dimens.StackSm))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search sounds or creators",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(NeonPrimaryContainer),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { focusManager.clearFocus() }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isSearchFocused = it.isFocused }
                    )
                }
            }
        }

        // Content Area
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(Dimens.StackLg)
        ) {
            // Featured Soundboards Section
            item {
                Column {
                    Text(
                        text = "Featured Soundboards",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(bottom = Dimens.StackMd)
                    )

                    if (filteredSoundboards.isEmpty()) {
                        Text(
                            text = "No featured soundboards found",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(vertical = Dimens.StackSm)
                        )
                    } else {
                        // 2-Column Grid using Rows
                        val chunks = filteredSoundboards.chunked(2)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(Dimens.GridGutter)
                        ) {
                            chunks.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.GridGutter)
                                ) {
                                    rowItems.forEach { soundboard ->
                                        FeaturedCard(
                                            soundboard = soundboard,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowItems.size < 2) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Trending Sounds Section
            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = Dimens.StackMd),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Trending Sounds",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = NeonPrimaryContainer,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.clickable { /* View All clicked */ }
                        )
                    }

                    if (filteredTrendingSounds.isEmpty()) {
                        Text(
                            text = "No trending sounds found",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(vertical = Dimens.StackSm)
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(Dimens.StackSm)
                        ) {
                            filteredTrendingSounds.forEach { trendingSound ->
                                val isPlaying = activePlayingId == trendingSound.id
                                TrendingRow(
                                    trendingSound = trendingSound,
                                    isPlaying = isPlaying,
                                    onPlayToggle = {
                                        activePlayingId = if (isPlaying) null else trendingSound.id
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedCard(
    soundboard: FeaturedSoundboard,
    modifier: Modifier = Modifier
) {
    var isHovered by remember { mutableStateOf(false) }
    val borderColor = if (isHovered) NeonOutline else Color.Transparent

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Dimens.RadiusXl))
            .background(NeonSurfaceContainerLow)
            .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(Dimens.RadiusXl))
            .clickable { isHovered = !isHovered }
            .padding(bottom = Dimens.StackSm)
    ) {
        // Thumbnail Gradient Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(topStart = Dimens.RadiusXl, topEnd = Dimens.RadiusXl))
                .background(Brush.verticalGradient(soundboard.gradientColors)),
            contentAlignment = Alignment.Center
        ) {
            // Glow Overlay on bottom
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, NeonBackground.copy(alpha = 0.8f))
                        )
                    )
            )
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(Dimens.StackSm))

        Column(
            modifier = Modifier.padding(horizontal = Dimens.StackMd)
        ) {
            Text(
                text = soundboard.title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = soundboard.creatorName,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = NeonPrimaryContainer
                ),
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun TrendingRow(
    trendingSound: TrendingSound,
    isPlaying: Boolean,
    onPlayToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isHovered by remember { mutableStateOf(false) }
    val borderColor = if (isHovered) NeonOutline else Color.Transparent
    val backgroundColor = if (isHovered) NeonSurfaceContainer else NeonSurfaceContainerLow

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.RadiusLg))
            .background(backgroundColor)
            .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(Dimens.RadiusLg))
            .clickable { isHovered = !isHovered }
            .padding(Dimens.StackSm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Rounded Square Icon Box
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(Dimens.RadiusDefault))
                .background(NeonSurfaceContainerHighest),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = trendingSound.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(Dimens.StackMd))

        // Sound details
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = trendingSound.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.StackSm)
            ) {
                trendingSound.tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .border(BorderStroke(1.dp, NeonOutlineVariant), RoundedCornerShape(Dimens.RadiusFull))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }

        // Circular Play Button
        IconButton(
            onClick = onPlayToggle,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isPlaying) NeonPrimaryContainer else Color.Transparent)
                .border(BorderStroke(1.dp, NeonPrimaryContainer), CircleShape)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = if (isPlaying) NeonBackground else NeonPrimaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

private fun Modifier.drawBehindBorderBottom(color: Color, widthDp: androidx.compose.ui.unit.Dp): Modifier = this.drawBehind {
    val strokeWidth = widthDp.toPx()
    val y = size.height - strokeWidth / 2
    drawLine(
        color = color,
        start = androidx.compose.ui.geometry.Offset(0f, y),
        end = androidx.compose.ui.geometry.Offset(size.width, y),
        strokeWidth = strokeWidth
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF190C2D)
@Composable
fun ExploreScreenPreview() {
    NeonDeckTheme {
        ExploreScreen()
    }
}
