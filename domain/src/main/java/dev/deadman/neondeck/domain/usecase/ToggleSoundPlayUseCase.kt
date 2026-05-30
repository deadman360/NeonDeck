package dev.deadman.neondeck.domain.usecase

import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioPlayer
import kotlinx.coroutines.flow.firstOrNull

class ToggleSoundPlayUseCase(
    private val audioPlayer: AudioPlayer
) {
    suspend operator fun invoke(sound: Sound) {
        val currentPlayingId = audioPlayer.playingSoundId.firstOrNull()
        if (currentPlayingId == sound.id) {
            audioPlayer.stop()
        } else {
            audioPlayer.play(sound)
        }
    }
}
