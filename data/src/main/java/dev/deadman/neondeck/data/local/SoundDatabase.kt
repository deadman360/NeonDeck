package dev.deadman.neondeck.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.deadman.neondeck.data.local.dao.SoundDao
import dev.deadman.neondeck.data.local.entity.SoundRoomEntity

@Database(entities = [SoundRoomEntity::class], version = 1, exportSchema = false)
abstract class SoundDatabase : RoomDatabase() {
    abstract val soundDao: SoundDao
}
