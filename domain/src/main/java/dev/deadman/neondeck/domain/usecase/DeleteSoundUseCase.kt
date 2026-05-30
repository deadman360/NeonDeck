package dev.deadman.neondeck.domain.usecase

import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.SoundRepository

class DeleteSoundUseCase(
    private val repository: SoundRepository
) {
    suspend operator fun invoke(sound: Sound) {
        repository.deleteSound(sound)
    }
}
