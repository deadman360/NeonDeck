package dev.deadman.neondeck.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.deadman.neondeck.data.local.entity.SoundEntity
import dev.deadman.neondeck.ui.theme.NeonDeckTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SoundCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun soundCard_displaysTitleUppercase() {
        val sound = SoundEntity(
            title = "Test Sound",
            duration = 2f,
            filePath = "/path",
            fileFormat = "wav",
            isPlaying = false
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                SoundCard(sound = sound, onClick = {})
            }
        }

        // According to our design implementation, the label should be uppercase
        composeTestRule.onNodeWithText("TEST SOUND").assertExists()
    }

    @Test
    fun soundCard_triggersOnClick() {
        var clicked = false
        val sound = SoundEntity(
            title = "Click Me",
            duration = 1f,
            filePath = "/path",
            fileFormat = "mp3",
            isPlaying = false
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                SoundCard(sound = sound, onClick = { clicked = true })
            }
        }

        composeTestRule.onNodeWithText("CLICK ME").performClick()
        assertTrue(clicked)
    }

    @Test
    fun soundCard_rendersCorrectlyWhenPlaying() {
        val sound = SoundEntity(
            title = "Playing Sound",
            duration = 5f,
            filePath = "/path",
            fileFormat = "ogg",
            isPlaying = true
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                SoundCard(sound = sound, onClick = {})
            }
        }

        // Since we visually represent it with different colors and borders,
        // we mainly assert it doesn't crash and renders the title.
        // A visual screenshot test would be ideal for full style verification.
        composeTestRule.onNodeWithText("PLAYING SOUND").assertExists()
    }
}
