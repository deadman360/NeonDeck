package dev.deadman.neondeck.ui.soundboard.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.ui.theme.NeonDeckTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class TrimSoundDialogTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @After
    fun tearDown() {
        stopKoin()
    }

    private val sound = Sound(
        id = 1,
        title = "Laser Blast",
        duration = 5.0f,
        fileFormat = "WAV",
        filePath = "/path"
    )

    @Test
    fun trimSoundDialog_whenDecodingWaveform_showsLoadingIndicator() {
        composeTestRule.setContent {
            NeonDeckTheme {
                TrimSoundDialog(
                    sound = sound,
                    isDecodingWaveform = true,
                    trimAmplitudes = emptyList(),
                    trimStart = 0f,
                    trimEnd = 5f,
                    isPreviewPlaying = false,
                    onPreviewToggle = {},
                    onTrimChanged = { _, _ -> },
                    onSave = {},
                    onCancel = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Decoding audio & generating waveform...").assertIsDisplayed()
        composeTestRule.onNodeWithText("TRIM RANGE").assertDoesNotExist()
    }

    @Test
    fun trimSoundDialog_whenNotDecodingWaveform_showsTrimmerAndTriggersSaveCancel() {
        var cancelClicked = false
        var saveClicked = false

        composeTestRule.setContent {
            NeonDeckTheme {
                TrimSoundDialog(
                    sound = sound,
                    isDecodingWaveform = false,
                    trimAmplitudes = listOf(0.1f, 0.2f),
                    trimStart = 1f,
                    trimEnd = 4f,
                    isPreviewPlaying = false,
                    onPreviewToggle = {},
                    onTrimChanged = { _, _ -> },
                    onSave = { saveClicked = true },
                    onCancel = { cancelClicked = true }
                )
            }
        }

        // Verify title & range text
        composeTestRule.onNodeWithText("Laser Blast").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.0s - 4.0s").assertIsDisplayed()

        // Perform Save click
        composeTestRule.onNodeWithText("Save").performClick()
        assertTrue(saveClicked)

        // Perform Cancel click
        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(cancelClicked)
    }
    @Test
    fun trimSoundDialog_showsPlayPreviewButton_andTriggersToggle() {
        var previewToggleClicked = false
        composeTestRule.setContent {
            NeonDeckTheme {
                TrimSoundDialog(
                    sound = sound,
                    isDecodingWaveform = false,
                    trimAmplitudes = listOf(0.1f, 0.2f),
                    trimStart = 1f,
                    trimEnd = 4f,
                    isPreviewPlaying = false,
                    onPreviewToggle = { previewToggleClicked = true },
                    onTrimChanged = { _, _ -> },
                    onSave = {},
                    onCancel = {}
                )
            }
        }

        composeTestRule.onNodeWithText("TRIM RANGE").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Play Preview").performClick()
        assertTrue(previewToggleClicked)
    }

    @Test
    fun trimSoundDialog_whenPreviewPlaying_showsStopPreviewButton() {
        var previewToggleClicked = false
        composeTestRule.setContent {
            NeonDeckTheme {
                TrimSoundDialog(
                    sound = sound,
                    isDecodingWaveform = false,
                    trimAmplitudes = listOf(0.1f, 0.2f),
                    trimStart = 1f,
                    trimEnd = 4f,
                    isPreviewPlaying = true,
                    onPreviewToggle = { previewToggleClicked = true },
                    onTrimChanged = { _, _ -> },
                    onSave = {},
                    onCancel = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Stop Preview").performClick()
        assertTrue(previewToggleClicked)
    }
}