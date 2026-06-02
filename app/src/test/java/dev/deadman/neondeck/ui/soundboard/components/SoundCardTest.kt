package dev.deadman.neondeck.ui.soundboard.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.ui.theme.NeonDeckTheme
import org.junit.Rule
import org.junit.Test
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.koin.core.context.stopKoin

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], instrumentedPackages = ["androidx.loader.content"])
class SoundCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @After
    fun tearDown() {
        stopKoin()
    }

    // --- Card Options Menu Tests ---

    @Test
    fun soundCard_displaysMoreOptionsAndTriggersDelete() {
        var deleteClicked = false
        val dummySound = Sound(
            id = 1,
            title = "Test Sound",
            duration = 10.5f,
            fileFormat = "mp3",
            filePath = "/path/to/dummy.mp3",
            isPlaying = false
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                SoundCard(
                    sound = dummySound,
                    onPlayToggle = {},
                    onDelete = { deleteClicked = true },
                    onTrim = {}
                )
            }
        }

        // Click the More Options icon
        composeTestRule.onNodeWithContentDescription("More Options").performClick()

        // Verify the dropdown menu items are displayed
        composeTestRule.onNodeWithText("Trim").assertIsDisplayed()
        composeTestRule.onNodeWithText("Delete").assertIsDisplayed()

        // Click Delete
        composeTestRule.onNodeWithText("Delete").performClick()

        // Verify callback was triggered
        assertTrue(deleteClicked)
    }

    // --- Player Visuals Tests ---

    @Test
    fun soundCard_showsTitleAndDuration() {
        val sound = Sound(
            id = 1,
            title = "Laser Blast",
            duration = 65f,
            fileFormat = "WAV",
            filePath = "/path",
            isPlaying = false
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                SoundCard(
                    sound = sound,
                    onPlayToggle = {},
                    onDelete = {},
                    onTrim = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Laser Blast").assertExists()
        composeTestRule.onNodeWithText("1:05 • wav").assertExists()
        composeTestRule.onNodeWithContentDescription("Play").assertDoesNotExist()
    }

    @Test
    fun soundCard_clickCard_callsPlayToggleCallback() {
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
            NeonDeckTheme {
                SoundCard(
                    sound = sound,
                    onPlayToggle = { toggleCalled = true },
                    onDelete = {},
                    onTrim = {}
                )
            }
        }

        // Click the card (via its text node)
        composeTestRule.onNodeWithText("Laser Blast").performClick()
        assertTrue(toggleCalled)
    }

    @Test
    fun soundCard_isPlayingTrue_showsPlayingState() {
        val sound = Sound(
            id = 1,
            title = "Laser Blast",
            duration = 65f,
            fileFormat = "WAV",
            filePath = "/path",
            isPlaying = true
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                SoundCard(
                    sound = sound,
                    onPlayToggle = {},
                    onDelete = {},
                    onTrim = {}
                )
            }
        }

        // Play icon should not exist
        composeTestRule.onNodeWithContentDescription("Play").assertDoesNotExist()

        // When playing, it should show "Playing..." text and the playing indicator
        composeTestRule.onNodeWithText("Playing...").assertExists()
        composeTestRule.onNodeWithContentDescription("Playing Indicator").assertExists()

        // It shouldn't show duration metadata text anymore when playing
        composeTestRule.onNodeWithText("1:05 • wav").assertDoesNotExist()
    }

    @Test
    fun soundCard_withImagePath_loadsAndRendersImage() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val dummyImageFile = java.io.File(context.cacheDir, "test_thumb.jpg")
        dummyImageFile.createNewFile()
        
        val bitmap = android.graphics.Bitmap.createBitmap(10, 10, android.graphics.Bitmap.Config.ARGB_8888)
        java.io.FileOutputStream(dummyImageFile).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, out)
        }

        val sound = Sound(
            id = 1,
            title = "Test Sound Image",
            duration = 10.5f,
            fileFormat = "mp3",
            filePath = "/path/to/dummy.mp3",
            isPlaying = false,
            imagePath = dummyImageFile.absolutePath
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                SoundCard(
                    sound = sound,
                    onPlayToggle = {},
                    onDelete = {},
                    onTrim = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Sound Thumbnail").assertExists()
        composeTestRule.onNodeWithContentDescription("Sound Thumbnail Placeholder").assertDoesNotExist()

        dummyImageFile.delete()
    }
    @Test
    fun soundCard_displaysMoreOptionsAndTriggersTrim() {
        var trimClicked = false
        val dummySound = Sound(
            id = 1,
            title = "Test Sound",
            duration = 10.5f,
            fileFormat = "mp3",
            filePath = "/path/to/dummy.mp3",
            isPlaying = false
        )

        composeTestRule.setContent {
            NeonDeckTheme {
                SoundCard(
                    sound = dummySound,
                    onPlayToggle = {},
                    onDelete = {},
                    onTrim = { trimClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("More Options").performClick()
        composeTestRule.onNodeWithText("Trim").performClick()
        assertTrue(trimClicked)
    }

}
