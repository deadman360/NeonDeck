package dev.deadman.neondeck.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.deadman.neondeck.domain.model.Sound

@Entity(tableName = "sounds")
data class SoundRoomEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val duration: Float,
    val fileFormat: String,
    val filePath: String,
    val trimStart: Float = 0f,
    val trimEnd: Float? = null,
    val imagePath: String? = null
) {
    fun toDomain(): Sound {
        return Sound(
            id = id,
            title = title,
            duration = duration,
            fileFormat = fileFormat,
            filePath = filePath,
            isPlaying = false,
            trimStart = trimStart,
            trimEnd = trimEnd,
            imagePath = imagePath
        )
    }

    companion object {
        fun fromDomain(sound: Sound): SoundRoomEntity {
            return SoundRoomEntity(
                id = sound.id,
                title = sound.title,
                duration = sound.duration,
                fileFormat = sound.fileFormat,
                filePath = sound.filePath,
                trimStart = sound.trimStart,
                trimEnd = sound.trimEnd,
                imagePath = sound.imagePath
            )
        }
    }
}
