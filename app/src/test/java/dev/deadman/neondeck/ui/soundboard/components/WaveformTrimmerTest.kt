package dev.deadman.neondeck.ui.soundboard.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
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
@Config(sdk = [33])
class WaveformTrimmerTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun waveformTrimmer_dragStartHandle_triggersOnTrimChanged() {
        var startValue = 0f
        var endValue = 0f
        var callbackCalled = false

        composeTestRule.setContent {
            NeonDeckTheme {
                WaveformTrimmer(
                    amplitudes = listOf(0.5f, 0.6f, 0.7f),
                    duration = 10f,
                    trimStart = 1.0f,
                    trimEnd = 9.0f,
                    onTrimChanged = { start, end ->
                        startValue = start
                        endValue = end
                        callbackCalled = true
                    },
                    modifier = Modifier.fillMaxWidth().testTag("trimmer")
                )
            }
        }

        // We swipe on the trimmer node
        composeTestRule.onNodeWithTag("trimmer").performTouchInput {
            // Drag from near the left handle (startX is 10% of width)
            val handleX = width * 0.1f
            down(position = androidx.compose.ui.geometry.Offset(handleX, height / 2f))
            moveTo(position = androidx.compose.ui.geometry.Offset(handleX + width * 0.1f, height / 2f))
            moveTo(position = androidx.compose.ui.geometry.Offset(handleX + width * 0.2f, height / 2f))
            up()
        }

        assertTrue(callbackCalled)
        assertTrue(startValue > 1.0f)
        assertTrue(endValue == 9.0f)
    }

    @Test
    fun waveformTrimmer_dragEndHandle_triggersOnTrimChanged() {
        var startValue = 0f
        var endValue = 0f
        var callbackCalled = false

        composeTestRule.setContent {
            NeonDeckTheme {
                WaveformTrimmer(
                    amplitudes = listOf(0.5f, 0.6f, 0.7f),
                    duration = 10f,
                    trimStart = 1.0f,
                    trimEnd = 9.0f,
                    onTrimChanged = { start, end ->
                        startValue = start
                        endValue = end
                        callbackCalled = true
                    },
                    modifier = Modifier.fillMaxWidth().testTag("trimmer")
                )
            }
        }

        // We swipe on the trimmer node
        composeTestRule.onNodeWithTag("trimmer").performTouchInput {
            // Drag from near the right handle (endX is 90% of width)
            val handleX = width * 0.9f
            down(position = androidx.compose.ui.geometry.Offset(handleX, height / 2f))
            moveTo(position = androidx.compose.ui.geometry.Offset(handleX - width * 0.1f, height / 2f))
            moveTo(position = androidx.compose.ui.geometry.Offset(handleX - width * 0.2f, height / 2f))
            up()
        }

        assertTrue(callbackCalled)
        assertTrue(startValue == 1.0f)
        assertTrue(endValue < 9.0f)
    }
}
