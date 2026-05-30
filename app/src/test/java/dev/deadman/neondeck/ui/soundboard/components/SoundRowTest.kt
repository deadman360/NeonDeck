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
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], instrumentedPackages = ["androidx.loader.content"])
class SoundRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun soundRow_displaysMoreOptionsAndTriggersDelete() {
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
                SoundRow(
                    sound = dummySound,
                    onPlayToggle = {},
                    onDelete = { deleteClicked = true }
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
}
