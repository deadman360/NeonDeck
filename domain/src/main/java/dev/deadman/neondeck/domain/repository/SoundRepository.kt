package dev.deadman.neondeck.domain.repository

import dev.deadman.neondeck.domain.model.Sound
import kotlinx.coroutines.flow.Flow

interface SoundRepository {
    fun getSounds(): Flow<List<Sound>>
    suspend fun getSoundById(id: Int): Sound?
    suspend fun insertSound(sound: Sound): Long
    suspend fun updateSound(sound: Sound)
    suspend fun deleteSound(sound: Sound)
}
