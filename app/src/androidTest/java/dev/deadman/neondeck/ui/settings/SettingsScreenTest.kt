package dev.deadman.neondeck.ui.settings

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.deadman.neondeck.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun settingsScreen_rendersBrandingAndLocalItems() {
        val fakeRepository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(fakeRepository)

        composeTestRule.setContent {
            SettingsScreen(viewModel = viewModel)
        }

        // Verify branding title and open source label
        composeTestRule.onNodeWithText("NeonDeck").assertExists()
        composeTestRule.onNodeWithText("LOCAL & OPEN SOURCE").assertExists()

        // Verify settings options exist
        composeTestRule.onNodeWithText("Theme Mode").assertExists()
        composeTestRule.onNodeWithText("Audio Quality").assertExists()
        composeTestRule.onNodeWithText("Backup Library").assertExists()
        composeTestRule.onNodeWithText("Restore Library").assertExists()
        composeTestRule.onNodeWithText("GitHub Repository").assertExists()

        // Verify no profile/cloud verification badges/sign-out buttons exist
        composeTestRule.onNodeWithText("Sign Out").assertDoesNotExist()
        composeTestRule.onNodeWithText("PRO CREATOR").assertDoesNotExist()
    }

    @Test
    fun settingsScreen_changeTheme_updatesState() {
        val fakeRepository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(fakeRepository)

        composeTestRule.setContent {
            SettingsScreen(viewModel = viewModel)
        }

        // Verify Light theme button click sets themeMode to 0 in repository
        composeTestRule.onNodeWithText("Light").performClick()
        assertEquals(0, fakeRepository.themeModeFlow.value)

        // Verify Dark theme button click sets themeMode to 1
        composeTestRule.onNodeWithText("Dark").performClick()
        assertEquals(1, fakeRepository.themeModeFlow.value)
    }
}

class FakeSettingsRepository : SettingsRepository {
    val themeModeFlow = MutableStateFlow(1)
    val audioQualityFlow = MutableStateFlow("Standard")

    override fun getThemeMode(): Flow<Int> = themeModeFlow

    override suspend fun setThemeMode(mode: Int) {
        themeModeFlow.value = mode
    }

    override fun getAudioQuality(): Flow<String> = audioQualityFlow

    override suspend fun setAudioQuality(quality: String) {
        audioQualityFlow.value = quality
    }
}
