package dev.deadman.neondeck.ui.record

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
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
@Config(sdk = [33], qualifiers = "w480dp-h1000dp")
class RecordScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun recordScreenContent_whenRecordingStateFinished_showsTrimRangeAndPlayStopButtons() {
        var previewToggleClicked = false
        val state = RecordUiState(
            recordingState = RecordingState.FINISHED,
            durationSeconds = 10,
            trimStart = 2f,
            trimEnd = 8f,
            isPreviewPlaying = false,
            decodedAmplitudes = listOf(0.1f, 0.2f, 0.3f)
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                RecordScreenContent(
                    state = state,
                    onRecordClick = {},
                    onSoundNameChange = {},
                    onDiscardClick = {},
                    onSaveClick = {},
                    onImageSelected = {},
                    onTrimChanged = { _, _ -> },
                    onPreviewToggle = { previewToggleClicked = true }
                )
            }
        }

        // Verify "TRIM RANGE" label
        composeTestRule.onNodeWithText("TRIM RANGE").assertIsDisplayed()
        
        // Verify formatted time range
        composeTestRule.onNodeWithText("2.0s - 8.0s").assertIsDisplayed()

        // Click Play Preview
        composeTestRule.onNodeWithContentDescription("Play Preview").performClick()
        assertTrue(previewToggleClicked)
    }

    @Test
    fun recordScreenContent_whenPreviewPlaying_showsStopPreviewButton() {
        var previewToggleClicked = false
        val state = RecordUiState(
            recordingState = RecordingState.FINISHED,
            durationSeconds = 10,
            trimStart = 2f,
            trimEnd = 8f,
            isPreviewPlaying = true,
            decodedAmplitudes = listOf(0.1f, 0.2f, 0.3f)
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                RecordScreenContent(
                    state = state,
                    onRecordClick = {},
                    onSoundNameChange = {},
                    onDiscardClick = {},
                    onSaveClick = {},
                    onImageSelected = {},
                    onTrimChanged = { _, _ -> },
                    onPreviewToggle = { previewToggleClicked = true }
                )
            }
        }

        // Click Stop Preview
        composeTestRule.onNodeWithContentDescription("Stop Preview").performClick()
        assertTrue(previewToggleClicked)
    }
}
