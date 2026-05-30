package dev.deadman.neondeck.ui.settings

import dev.deadman.neondeck.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private lateinit var fakeRepository: FakeSettingsRepository
    private lateinit var viewModel: SettingsViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeSettingsRepository()
        viewModel = SettingsViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun themeMode_exposesRepositoryValue() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.themeMode.value)
    }

    @Test
    fun setThemeMode_updatesRepository() = runTest {
        viewModel.setThemeMode(0)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, fakeRepository.themeModeFlow.value)
    }

    @Test
    fun audioQuality_exposesRepositoryValue() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("Standard", viewModel.audioQuality.value)
    }

    @Test
    fun setAudioQuality_updatesRepository() = runTest {
        viewModel.setAudioQuality("Lossless")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("Lossless", fakeRepository.audioQualityFlow.value)
    }
}

class FakeSettingsRepository : SettingsRepository {
    val themeModeFlow = MutableStateFlow(1)
    val audioQualityFlow = MutableStateFlow("Standard")

    override fun getThemeMode(): Flow<Int> = themeModeFlow

    override suspend fun setThemeMode(mode: Int) {
        themeModeFlow.value = mode
    }

    override fun getAudioQuality(): Flow<String> = audioQualityFlow

    override suspend fun setAudioQuality(quality: String) {
        audioQualityFlow.value = quality
    }
}
