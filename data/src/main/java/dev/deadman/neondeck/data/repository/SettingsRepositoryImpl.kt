package dev.deadman.neondeck.data.repository

import android.content.SharedPreferences
import dev.deadman.neondeck.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(
    private val sharedPreferences: SharedPreferences
) : SettingsRepository {

    private val themeFlow = MutableStateFlow(getPersistedTheme())
    private val audioQualityFlow = MutableStateFlow(getPersistedAudioQuality())

    companion object {
        private const val KEY_THEME = "pref_theme"
        private const val KEY_AUDIO_QUALITY = "pref_audio_quality"
    }

    override fun getThemeMode(): Flow<Int> = themeFlow.asStateFlow()

    override suspend fun setThemeMode(mode: Int) {
        sharedPreferences.edit().putInt(KEY_THEME, mode).apply()
        themeFlow.value = mode
    }

    override fun getAudioQuality(): Flow<String> = audioQualityFlow.asStateFlow()

    override suspend fun setAudioQuality(quality: String) {
        sharedPreferences.edit().putString(KEY_AUDIO_QUALITY, quality).apply()
        audioQualityFlow.value = quality
    }

    private fun getPersistedTheme(): Int {
        // Default to Dark theme (1)
        return sharedPreferences.getInt(KEY_THEME, 1)
    }

    private fun getPersistedAudioQuality(): String {
        return sharedPreferences.getString(KEY_AUDIO_QUALITY, "Standard") ?: "Standard"
    }
}
