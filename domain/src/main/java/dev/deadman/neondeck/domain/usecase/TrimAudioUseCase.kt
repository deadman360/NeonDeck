package dev.deadman.neondeck.domain.usecase

import dev.deadman.neondeck.domain.repository.AudioTrimmer

class TrimAudioUseCase(
    private val audioTrimmer: AudioTrimmer
) {
    suspend operator fun invoke(inputPath: String, outputPath: String, startMs: Long, endMs: Long) {
        audioTrimmer.trimAudio(inputPath, outputPath, startMs, endMs)
    }
}
