package dev.deadman.neondeck.domain.usecase

import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioPlayer
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ToggleSoundPlayUseCaseTest {

    private val audioPlayer: AudioPlayer = mockk(relaxed = true)
    private val useCase = ToggleSoundPlayUseCase(audioPlayer)

    @Test
    fun `invoke should play sound unconditionally when sound is not playing`() = runTest {
        val sound = Sound(
            id = 1,
            title = "Test Sound",
            duration = 5.0f,
            fileFormat = "mp3",
            filePath = "/path/to/sound.mp3",
            isPlaying = false
        )

        useCase(sound)

        coVerify(exactly = 1) { audioPlayer.play(sound) }
        coVerify(exactly = 0) { audioPlayer.stop() }
    }

    @Test
    fun `invoke should play sound unconditionally even if it is already playing`() = runTest {
        val sound = Sound(
            id = 1,
            title = "Test Sound",
            duration = 5.0f,
            fileFormat = "mp3",
            filePath = "/path/to/sound.mp3",
            isPlaying = true
        )

        useCase(sound)

        coVerify(exactly = 1) { audioPlayer.play(sound) }
        coVerify(exactly = 0) { audioPlayer.stop() }
    }
}
