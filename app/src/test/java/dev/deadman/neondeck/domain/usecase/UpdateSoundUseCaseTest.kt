package dev.deadman.neondeck.domain.usecase

import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.SoundRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class UpdateSoundUseCaseTest {

    private val repository: SoundRepository = mockk(relaxed = true)
    private val useCase = UpdateSoundUseCase(repository)

    @Test
    fun `invoke should call updateSound on repository`() = runTest {
        val sound = Sound(
            id = 1,
            title = "Test Sound",
            duration = 5.0f,
            fileFormat = "wav",
            filePath = "/path/to/sound.wav"
        )

        useCase(sound)

        coVerify(exactly = 1) { repository.updateSound(sound) }
    }
}
