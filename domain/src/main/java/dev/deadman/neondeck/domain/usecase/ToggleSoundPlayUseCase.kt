package dev.deadman.neondeck.domain.usecase

import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioPlayer

class ToggleSoundPlayUseCase(
    private val audioPlayer: AudioPlayer
) {
    suspend operator fun invoke(sound: Sound) {
        audioPlayer.play(sound)
    }
}
