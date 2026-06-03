package dev.deadman.neondeck.domain.repository

import dev.deadman.neondeck.domain.model.Sound
import kotlinx.coroutines.flow.Flow

interface AudioPlayer {
    val playingSoundId: Flow<Int?>
    suspend fun play(sound: Sound)
    suspend fun playPreview(filePath: String, trimStart: Float, trimEnd: Float)
    suspend fun stop()
    fun release()
}
