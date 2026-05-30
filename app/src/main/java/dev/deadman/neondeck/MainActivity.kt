package dev.deadman.neondeck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.deadman.neondeck.ui.settings.SettingsViewModel
import dev.deadman.neondeck.ui.soundboard.AddSoundDialog
import dev.deadman.neondeck.ui.soundboard.AddSoundViewModel
import dev.deadman.neondeck.ui.soundboard.SoundboardScreen
import dev.deadman.neondeck.ui.soundboard.SoundboardViewModel
import dev.deadman.neondeck.ui.theme.NeonDeckTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val themeMode by settingsViewModel.themeMode.collectAsState()

            NeonDeckTheme(themeMode = themeMode) {
                val viewModel: SoundboardViewModel = koinViewModel()
                val addSoundViewModel: AddSoundViewModel = koinViewModel()
                var showAddSoundDialog by remember { mutableStateOf(false) }

                SoundboardScreen(
                    viewModel = viewModel,
                    onAddSoundClick = { showAddSoundDialog = true },
                    modifier = Modifier.fillMaxSize()
                )

                if (showAddSoundDialog) {
                    AddSoundDialog(
                        viewModel = addSoundViewModel,
                        onDismiss = { showAddSoundDialog = false }
                    )
                }
            }
        }
    }
}