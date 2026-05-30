package dev.deadman.neondeck.data.repository

import android.content.SharedPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SettingsRepositoryTest {

    private lateinit var fakeSharedPreferences: FakeSharedPreferences
    private lateinit var settingsRepository: SettingsRepositoryImpl

    @Before
    fun setUp() {
        fakeSharedPreferences = FakeSharedPreferences()
        settingsRepository = SettingsRepositoryImpl(fakeSharedPreferences)
    }

    @Test
    fun getThemeMode_defaultIsDark() = runBlocking {
        val mode = settingsRepository.getThemeMode().first()
        assertEquals(1, mode)
    }

    @Test
    fun setThemeMode_updatesValue() = runBlocking {
        settingsRepository.setThemeMode(0)
        val mode = settingsRepository.getThemeMode().first()
        assertEquals(0, mode)
        assertEquals(0, fakeSharedPreferences.getInt("pref_theme", 1))
    }

    @Test
    fun getAudioQuality_defaultIsStandard() = runBlocking {
        val quality = settingsRepository.getAudioQuality().first()
        assertEquals("Standard", quality)
    }

    @Test
    fun setAudioQuality_updatesValue() = runBlocking {
        settingsRepository.setAudioQuality("Lossless")
        val quality = settingsRepository.getAudioQuality().first()
        assertEquals("Lossless", quality)
        assertEquals("Lossless", fakeSharedPreferences.getString("pref_audio_quality", "Standard"))
    }
}

class FakeSharedPreferences : SharedPreferences {
    val map = mutableMapOf<String, Any>()

    override fun getAll(): Map<String, *> = map
    override fun getString(key: String, defValue: String?): String? = map[key] as? String ?: defValue
    override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? = map[key] as? Set<String> ?: defValues
    override fun getInt(key: String, defValue: Int): Int = map[key] as? Int ?: defValue
    override fun getLong(key: String, defValue: Long): Long = map[key] as? Long ?: defValue
    override fun getFloat(key: String, defValue: Float): Float = map[key] as? Float ?: defValue
    override fun getBoolean(key: String, defValue: Boolean): Boolean = map[key] as? Boolean ?: defValue
    override fun contains(key: String): Boolean = map.containsKey(key)
    override fun edit(): SharedPreferences.Editor = FakeEditor(this)

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    class FakeEditor(private val prefs: FakeSharedPreferences) : SharedPreferences.Editor {
        private val tempMap = mutableMapOf<String, Any>()

        override fun putString(key: String, value: String?): SharedPreferences.Editor {
            if (value != null) tempMap[key] = value else tempMap.remove(key)
            return this
        }
        override fun putStringSet(key: String, values: Set<String>?): SharedPreferences.Editor {
            if (values != null) tempMap[key] = values else tempMap.remove(key)
            return this
        }
        override fun putInt(key: String, value: Int): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }
        override fun putLong(key: String, value: Long): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }
        override fun putFloat(key: String, value: Float): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }
        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }
        override fun remove(key: String): SharedPreferences.Editor {
            tempMap.remove(key)
            return this
        }
        override fun clear(): SharedPreferences.Editor {
            tempMap.clear()
            return this
        }
        override fun commit(): Boolean {
            prefs.map.putAll(tempMap)
            return true
        }
        override fun apply() {
            prefs.map.putAll(tempMap)
        }
    }
}
