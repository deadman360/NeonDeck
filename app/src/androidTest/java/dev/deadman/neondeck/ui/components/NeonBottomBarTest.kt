package dev.deadman.neondeck.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NeonBottomBarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun neonBottomBar_restingState_displaysIconsButNotLabels() {
        composeTestRule.setContent {
            NeonBottomBar(
                activeTab = 0,
                onTabSelected = {},
                isExpanded = false,
                onExpandedChange = {}
            )
        }

        // Icons should be displayed via content description
        composeTestRule.onNodeWithContentDescription("Library").assertExists()
        composeTestRule.onNodeWithContentDescription("Record").assertExists()
        composeTestRule.onNodeWithContentDescription("Settings").assertExists()

        // Labels should not exist in tree when collapsed
        composeTestRule.onNodeWithText("Library").assertDoesNotExist()
        composeTestRule.onNodeWithText("Record").assertDoesNotExist()
        composeTestRule.onNodeWithText("Settings").assertDoesNotExist()
    }

    @Test
    fun neonBottomBar_clickTab_triggersOnTabSelected() {
        var selectedTab = -1
        composeTestRule.setContent {
            NeonBottomBar(
                activeTab = 0,
                onTabSelected = { selectedTab = it },
                isExpanded = false,
                onExpandedChange = {}
            )
        }

        // Click on Record tab (index 1)
        composeTestRule.onNodeWithContentDescription("Record").performClick()
        assertEquals(1, selectedTab)

        // Click on Settings tab (index 2)
        composeTestRule.onNodeWithContentDescription("Settings").performClick()
        assertEquals(2, selectedTab)
    }

    @Test
    fun neonBottomBar_holdGesture_showsLabelsAndLocksOpen() {
        composeTestRule.setContent {
            var isExpanded by remember { mutableStateOf(false) }
            NeonBottomBar(
                activeTab = 0,
                onTabSelected = {},
                isExpanded = isExpanded,
                onExpandedChange = { isExpanded = it }
            )
        }

        // Initially labels don't exist
        composeTestRule.onNodeWithText("Library").assertDoesNotExist()

        // We use autoAdvance = false to inspect the state during the hold before it collapses back on release.
        composeTestRule.mainClock.autoAdvance = false

        // Start touch down on the dock (using test tag of the entire bar so it exists after expansion too)
        composeTestRule.onNodeWithTag("NeonBottomBar").performTouchInput {
            down(center)
        }

        // Advance clock by 500ms to trigger the long-press timeout (400ms)
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()

        // Verify that the menu transforms and shows the vertical content
        composeTestRule.onNodeWithText("Library").assertExists()
        composeTestRule.onNodeWithText("Record").assertExists()
        composeTestRule.onNodeWithText("Settings").assertExists()

        // Release touch
        composeTestRule.onNodeWithTag("NeonBottomBar").performTouchInput {
            up()
        }

        // Advance clock
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()

        // Verify that the menu is still expanded (locked open) after releasing the long press
        composeTestRule.onNodeWithText("Library").assertExists()
    }
}
