package dev.deadman.neondeck.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@RunWith(AndroidJUnit4::class)
class NeonBottomBarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun neonBottomBar_restingState_displaysIconsButNotLabels() {
        composeTestRule.setContent {
            NeonBottomBar(
                activeTab = 0,
                onTabSelected = {}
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
                onTabSelected = { selectedTab = it }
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
    fun neonBottomBar_holdGesture_showsLabels() {
        composeTestRule.setContent {
            NeonBottomBar(
                activeTab = 0,
                onTabSelected = {}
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

        // Advance clock to let it collapse back
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()

        // Verify that the menu has collapsed and labels are gone
        composeTestRule.onNodeWithText("Library").assertDoesNotExist()
    }

    @Test
    fun neonBottomBar_dragGesture_selectsCorrectTabs() {
        val selectedTabs = mutableListOf<Int>()
        composeTestRule.setContent {
            NeonBottomBar(
                activeTab = 0,
                onTabSelected = { selectedTabs.add(it) }
            )
        }

        composeTestRule.onNodeWithTag("NeonBottomBar").performTouchInput {
            down(center)
            advanceEventTime(500)
            
            // Settings target: y = 138.dp from top
            moveTo(androidx.compose.ui.geometry.Offset(centerX, 138.dp.toPx()))
            advanceEventTime(100)
            
            // Record target: y = 90.dp from top
            moveTo(androidx.compose.ui.geometry.Offset(centerX, 90.dp.toPx()))
            advanceEventTime(100)

            // Library target: y = 42.dp from top
            moveTo(androidx.compose.ui.geometry.Offset(centerX, 42.dp.toPx()))
            advanceEventTime(100)

            up()
        }

        composeTestRule.waitForIdle()
        assertEquals(listOf(0), selectedTabs)
    }

    @Test
    fun neonBottomBar_dragGesture_collapsesAfterSelection() {
        var activeTab by mutableStateOf(0)
        composeTestRule.setContent {
            NeonBottomBar(
                activeTab = activeTab,
                onTabSelected = { activeTab = it }
            )
        }

        // Initially resting state (not expanded), labels don't exist
        composeTestRule.onNodeWithText("Library").assertDoesNotExist()

        // Use manual clock control to inspect expanded state before release
        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.onNodeWithTag("NeonBottomBar").performTouchInput {
            down(center)
        }
        
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()

        // Verify it expanded and vertical labels exist
        composeTestRule.onNodeWithText("Library").assertExists()

        // Drag finger downwards to Settings (dist to bottom = 42.dp, meaning y is around 138.dp from top)
        composeTestRule.onNodeWithTag("NeonBottomBar").performTouchInput {
            moveTo(androidx.compose.ui.geometry.Offset(centerX, 138.dp.toPx()))
        }
        composeTestRule.waitForIdle()
        
        // Assert that the active tab has NOT updated yet because finger is still down
        assertEquals(0, activeTab)

        // Release finger
        composeTestRule.onNodeWithTag("NeonBottomBar").performTouchInput {
            up()
        }

        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()

        // Assert that the active tab updates to 2 after release
        assertEquals(2, activeTab)

        // Assert it collapsed back to resting state and labels are gone
        composeTestRule.onNodeWithText("Library").assertDoesNotExist()
    }
}
