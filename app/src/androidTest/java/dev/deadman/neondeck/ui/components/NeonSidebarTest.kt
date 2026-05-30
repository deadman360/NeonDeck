package dev.deadman.neondeck.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NeonSidebarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun neonSidebar_collapsed_displaysIconsButNotLabels() {
        composeTestRule.setContent {
            NeonSidebar(
                activeTab = 0,
                isExpanded = false,
                onTabSelected = {}
            )
        }

        // Icons should be displayed via content description
        composeTestRule.onNodeWithContentDescription("Library").assertExists()
        composeTestRule.onNodeWithContentDescription("Explore").assertExists()
        composeTestRule.onNodeWithContentDescription("Record").assertExists()
        composeTestRule.onNodeWithContentDescription("Settings").assertExists()

        // Labels should not exist in tree
        composeTestRule.onNodeWithText("Library").assertDoesNotExist()
        composeTestRule.onNodeWithText("Explore").assertDoesNotExist()
    }

    @Test
    fun neonSidebar_expanded_displaysIconsAndLabels() {
        composeTestRule.setContent {
            NeonSidebar(
                activeTab = 0,
                isExpanded = true,
                onTabSelected = {}
            )
        }

        // Title/logo area
        composeTestRule.onNodeWithText("NEONDECK").assertExists()

        // Both icons and labels should be visible
        composeTestRule.onNodeWithContentDescription("Library").assertExists()
        composeTestRule.onNodeWithText("Library").assertExists()
        composeTestRule.onNodeWithText("Explore").assertExists()
    }

    @Test
    fun neonSidebar_clickTab_triggersOnTabSelected() {
        var selectedTab = -1
        composeTestRule.setContent {
            NeonSidebar(
                activeTab = 0,
                isExpanded = true,
                onTabSelected = { selectedTab = it }
            )
        }

        // Click on Explore tab
        composeTestRule.onNodeWithText("Explore").performClick()
        assertEquals(1, selectedTab)
    }
}
