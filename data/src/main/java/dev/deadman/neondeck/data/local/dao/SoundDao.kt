package dev.deadman.neondeck.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import dev.deadman.neondeck.data.local.entity.SoundRoomEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SoundDao {
    @Query("SELECT * FROM sounds")
    fun getSounds(): Flow<List<SoundRoomEntity>>

    @Query("SELECT * FROM sounds WHERE id = :id")
    suspend fun getSoundById(id: Int): SoundRoomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSound(sound: SoundRoomEntity): Long

    @Update
    suspend fun updateSound(sound: SoundRoomEntity)

    @Delete
    suspend fun deleteSound(sound: SoundRoomEntity)
}
