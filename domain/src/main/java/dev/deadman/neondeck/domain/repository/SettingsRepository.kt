package dev.deadman.neondeck.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getThemeMode(): Flow<Int>
    suspend fun setThemeMode(mode: Int)
    fun getAudioQuality(): Flow<String>
    suspend fun setAudioQuality(quality: String)
}
