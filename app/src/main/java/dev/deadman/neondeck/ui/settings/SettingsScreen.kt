package dev.deadman.neondeck.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.deadman.neondeck.ui.theme.NeonBackground
import dev.deadman.neondeck.ui.theme.NeonDeckTheme
import dev.deadman.neondeck.ui.theme.NeonError
import dev.deadman.neondeck.ui.theme.NeonOnSurface
import dev.deadman.neondeck.ui.theme.NeonOnSurfaceVariant
import dev.deadman.neondeck.ui.theme.NeonOutlineVariant
import dev.deadman.neondeck.ui.theme.NeonPrimaryContainer
import dev.deadman.neondeck.ui.theme.NeonPrimaryFixed
import dev.deadman.neondeck.ui.theme.NeonSurface
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainer
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerHigh
import dev.deadman.neondeck.ui.theme.NeonSurfaceContainerHighest

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier
) {
    var selectedThemeIndex by remember { mutableIntStateOf(1) } // 0=Light, 1=Dark, 2=System

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NeonBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Profile Header
        ProfileHeader()

        Spacer(modifier = Modifier.height(32.dp))

        // Settings List
        SettingsMenuItem(
            icon = Icons.Filled.ManageAccounts,
            label = "Account"
        )
        Spacer(modifier = Modifier.height(16.dp))

        SettingsMenuItem(
            icon = Icons.Filled.HighQuality,
            label = "Audio Quality",
            trailingText = "Lossless"
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Theme Selection
        ThemeSelector(
            selectedIndex = selectedThemeIndex,
            onSelected = { selectedThemeIndex = it }
        )
        Spacer(modifier = Modifier.height(16.dp))

        SettingsMenuItem(
            icon = Icons.Filled.Notifications,
            label = "Notifications"
        )
        Spacer(modifier = Modifier.height(16.dp))

        SettingsMenuItem(
            icon = Icons.Filled.Help,
            label = "Help & Support"
        )

        Spacer(modifier = Modifier.height(32.dp))

        // About Section
        AboutSection()

        Spacer(modifier = Modifier.height(24.dp))

        // Sign Out Button
        SignOutButton()

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ProfileHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        // Avatar
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(NeonSurfaceContainer)
                    .border(
                        BorderStroke(2.dp, NeonOutlineVariant),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Profile",
                    tint = NeonOnSurfaceVariant,
                    modifier = Modifier.size(40.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(NeonSurfaceContainerHighest)
                    .border(
                        BorderStroke(1.dp, NeonOutlineVariant),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit Profile",
                    tint = NeonPrimaryFixed,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Name
        Text(
            text = "Alex Mercer",
            style = MaterialTheme.typography.headlineLarge,
            color = NeonOnSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        // PRO CREATOR badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .border(
                    BorderStroke(1.dp, NeonPrimaryFixed),
                    RoundedCornerShape(50)
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Verified",
                tint = NeonPrimaryFixed,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "PRO CREATOR",
                style = MaterialTheme.typography.labelMedium,
                color = NeonPrimaryFixed
            )
        }
    }
}

@Composable
private fun SettingsMenuItem(
    icon: ImageVector,
    label: String,
    trailingText: String? = null,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(NeonSurfaceContainer)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(NeonSurfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = NeonOnSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = NeonOnSurface
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonPrimaryFixed
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Navigate",
                tint = NeonOnSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun ThemeSelector(
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    val options = listOf("Light", "Dark", "System")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(NeonSurfaceContainer)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(NeonSurfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = "Theme",
                    tint = NeonOnSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Theme",
                style = MaterialTheme.typography.bodyLarge,
                color = NeonOnSurface
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Segmented control
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(NeonSurfaceContainerHighest)
                .border(
                    BorderStroke(1.dp, NeonOutlineVariant.copy(alpha = 0.5f)),
                    RoundedCornerShape(6.dp)
                )
                .padding(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(NeonSurface)
                                    .border(
                                        BorderStroke(1.dp, NeonPrimaryFixed),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .shadow(
                                        elevation = 0.dp,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelected(index) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) NeonPrimaryFixed else NeonOnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutSection() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 16.dp)
    ) {
        Text(
            text = "App Version 1.0",
            style = MaterialTheme.typography.bodySmall,
            color = NeonOnSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "CREATOR: NEONLOGIC STUDIO",
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 0.1.sp
            ),
            color = NeonOnSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun SignOutButton(
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(
                BorderStroke(1.dp, NeonError),
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Sign Out",
            style = MaterialTheme.typography.headlineMedium,
            color = NeonError
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF190C2D)
@Composable
private fun SettingsScreenPreview() {
    NeonDeckTheme {
        SettingsScreen()
    }
}
