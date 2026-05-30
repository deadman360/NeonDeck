package dev.deadman.neondeck.domain.usecase

import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioPlayer
import dev.deadman.neondeck.domain.repository.SoundRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetSoundsUseCase(
    private val repository: SoundRepository,
    private val audioPlayer: AudioPlayer
) {
    operator fun invoke(): Flow<List<Sound>> {
        return repository.getSounds().combine(audioPlayer.playingSoundId) { sounds, playingId ->
            sounds.map { it.copy(isPlaying = it.id == playingId) }
        }
    }
}
