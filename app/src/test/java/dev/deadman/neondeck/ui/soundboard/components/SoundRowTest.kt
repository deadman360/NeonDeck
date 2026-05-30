package dev.deadman.neondeck.ui.soundboard.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.deadman.neondeck.domain.model.Sound
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.After
import org.koin.core.context.stopKoin
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(instrumentedPackages = ["androidx.loader.content"], sdk = [34])
class SoundRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()


    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun soundRow_showsTitleAndDuration() {
        val sound = Sound(
            id = 1,
            title = "Laser Blast",
            duration = 65f,
            fileFormat = "WAV",
            filePath = "/path",
            isPlaying = false
        )
        
        composeTestRule.setContent {
            SoundRow(
                sound = sound,
                onPlayToggle = {},
                onDelete = {}
            )
        }

        composeTestRule.onNodeWithText("Laser Blast").assertExists()
        composeTestRule.onNodeWithText("1:05 • wav").assertExists()
        composeTestRule.onNodeWithContentDescription("Play").assertExists()
    }

    @Test
    fun soundRow_clickPlayToggle_callsCallback() {
        val sound = Sound(
            id = 1,
            title = "Laser Blast",
            duration = 65f,
            fileFormat = "WAV",
            filePath = "/path",
            isPlaying = false
        )
        
        var toggleCalled = false
        composeTestRule.setContent {
            SoundRow(
                sound = sound,
                onPlayToggle = { toggleCalled = true },
                onDelete = {}
            )
        }

        composeTestRule.onNodeWithContentDescription("Play").performClick()
        assertTrue(toggleCalled)
    }

    @Test
    fun soundRow_clickDelete_callsCallback() {
        val sound = Sound(
            id = 1,
            title = "Laser Blast",
            duration = 65f,
            fileFormat = "WAV",
            filePath = "/path",
            isPlaying = false
        )
        
        var deleteCalled = false
        composeTestRule.setContent {
            SoundRow(
                sound = sound,
                onPlayToggle = {},
                onDelete = { deleteCalled = true }
            )
        }

        composeTestRule.onNodeWithContentDescription("Delete Sound").performClick()
        assertTrue(deleteCalled)
    }

    @Test
    fun soundRow_isPlayingTrue_showsPlayingState() {
        val sound = Sound(
            id = 1,
            title = "Laser Blast",
            duration = 65f,
            fileFormat = "WAV",
            filePath = "/path",
            isPlaying = true
        )
        
        composeTestRule.setContent {
            SoundRow(
                sound = sound,
                onPlayToggle = {},
                onDelete = {}
            )
        }

        // Icon should still be PlayArrow according to requirement: "static icon"
        composeTestRule.onNodeWithContentDescription("Play").assertExists()
        
        // When playing, it should show "Playing..." text and the playing indicator
        composeTestRule.onNodeWithText("Playing...").assertExists()
        composeTestRule.onNodeWithContentDescription("Playing Indicator").assertExists()
        
        // It shouldn't show duration metadata text anymore when playing
        composeTestRule.onNodeWithText("1:05 • wav").assertDoesNotExist()
    }
}
