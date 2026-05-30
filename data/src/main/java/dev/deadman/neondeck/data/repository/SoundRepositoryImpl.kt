package dev.deadman.neondeck.data.repository

import dev.deadman.neondeck.data.local.dao.SoundDao
import dev.deadman.neondeck.data.local.entity.SoundRoomEntity
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.SoundRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class SoundRepositoryImpl(
    private val soundDao: SoundDao
) : SoundRepository {

    override fun getSounds(): Flow<List<Sound>> {
        return soundDao.getSounds().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getSoundById(id: Int): Sound? {
        return soundDao.getSoundById(id)?.toDomain()
    }

    override suspend fun insertSound(sound: Sound): Long {
        return soundDao.insertSound(SoundRoomEntity.fromDomain(sound))
    }

    override suspend fun updateSound(sound: Sound) {
        soundDao.updateSound(SoundRoomEntity.fromDomain(sound))
    }

    override suspend fun deleteSound(sound: Sound) {
        try {
            val file = File(sound.filePath)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        soundDao.deleteSound(SoundRoomEntity.fromDomain(sound))
    }
}
