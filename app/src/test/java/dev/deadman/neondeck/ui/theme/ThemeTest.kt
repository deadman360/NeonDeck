package dev.deadman.neondeck.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], instrumentedPackages = ["androidx.loader.content"])
class ThemeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun neonDeckTheme_lightMode_mapsColorsCorrectly() {
        var primary: Color? = null
        var primaryContainer: Color? = null
        var background: Color? = null
        var surface: Color? = null
        var surfaceVariant: Color? = null
        var onSurfaceVariant: Color? = null
        var outline: Color? = null
        var outlineVariant: Color? = null

        composeTestRule.setContent {
            NeonDeckTheme(themeMode = 0) {
                primary = MaterialTheme.colorScheme.primary
                primaryContainer = MaterialTheme.colorScheme.primaryContainer
                background = MaterialTheme.colorScheme.background
                surface = MaterialTheme.colorScheme.surface
                surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
                onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
                outline = MaterialTheme.colorScheme.outline
                outlineVariant = MaterialTheme.colorScheme.outlineVariant
            }
        }

        assertEquals(Color(0xFF5E00F5), primary)
        assertEquals(Color(0xFF00B3B3), primaryContainer)
        assertEquals(Color(0xFFF6F5F9), background)
        assertEquals(Color(0xFFFFFFFF), surface)
        assertEquals(Color(0xFFEEEAF4), surfaceVariant)
        assertEquals(Color(0xFF5D5768), onSurfaceVariant)
        assertEquals(Color(0xFFB0A8BE), outline)
        assertEquals(Color(0xFFE5DEEE), outlineVariant)
    }

    @Test
    fun neonDeckTheme_darkMode_mapsColorsCorrectly() {
        var primary: Color? = null

        composeTestRule.setContent {
            NeonDeckTheme(themeMode = 1) {
                primary = MaterialTheme.colorScheme.primary
            }
        }

        // NeonNoirColorScheme uses NeonPrimary
        assertEquals(NeonPrimary, primary)
    }
}
