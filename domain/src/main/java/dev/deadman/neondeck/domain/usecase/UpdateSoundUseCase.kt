package dev.deadman.neondeck.domain.usecase

import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.SoundRepository

class UpdateSoundUseCase(
    private val repository: SoundRepository
) {
    suspend operator fun invoke(sound: Sound) {
        repository.updateSound(sound)
    }
}
