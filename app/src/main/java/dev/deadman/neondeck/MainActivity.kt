package dev.deadman.neondeck

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import dev.deadman.neondeck.ui.soundboard.SoundboardScreen
import dev.deadman.neondeck.ui.soundboard.SoundboardViewModel
import dev.deadman.neondeck.ui.theme.NeonDeckTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NeonDeckTheme {
                val viewModel: SoundboardViewModel = koinViewModel()
                SoundboardScreen(
                    viewModel = viewModel,
                    onAddSoundClick = {
                        Toast.makeText(
                            this,
                            "Importing audio trimmer is coming in the next feature branch!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}