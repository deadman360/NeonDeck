package dev.deadman.neondeck.ui.soundboard

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioTrimmer
import dev.deadman.neondeck.domain.usecase.DeleteSoundUseCase
import dev.deadman.neondeck.domain.usecase.GetSoundsUseCase
import dev.deadman.neondeck.domain.usecase.ToggleSoundPlayUseCase
import dev.deadman.neondeck.domain.usecase.TrimAudioUseCase
import dev.deadman.neondeck.domain.usecase.UpdateSoundUseCase
import dev.deadman.neondeck.domain.repository.AudioPlayer
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SoundboardViewModelTest {

    private lateinit var context: Context
    private lateinit var fakeSoundRepository: FakeSoundRepository
    private lateinit var getSoundsUseCase: GetSoundsUseCase
    private lateinit var toggleSoundPlayUseCase: ToggleSoundPlayUseCase
    private lateinit var deleteSoundUseCase: DeleteSoundUseCase
    private lateinit var updateSoundUseCase: UpdateSoundUseCase
    private lateinit var trimAudioUseCase: TrimAudioUseCase
    private lateinit var fakeAudioTrimmer: FakeAudioTrimmer
    private lateinit var viewModel: SoundboardViewModel
    private lateinit var fakeAudioPlayer: AudioPlayer

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        fakeSoundRepository = FakeSoundRepository()
        getSoundsUseCase = GetSoundsUseCase(fakeSoundRepository, mockk(relaxed = true))
        toggleSoundPlayUseCase = mockk(relaxed = true)
        deleteSoundUseCase = mockk(relaxed = true)
        updateSoundUseCase = mockk(relaxed = true)
        fakeAudioTrimmer = FakeAudioTrimmer()
        trimAudioUseCase = TrimAudioUseCase(fakeAudioTrimmer)
        fakeAudioPlayer = mockk<AudioPlayer>(relaxed = true)

        viewModel = SoundboardViewModel(
            getSoundsUseCase = getSoundsUseCase,
            toggleSoundPlayUseCase = toggleSoundPlayUseCase,
            deleteSoundUseCase = deleteSoundUseCase,
            updateSoundUseCase = updateSoundUseCase,
            trimAudioUseCase = trimAudioUseCase,
            audioTrimmer = fakeAudioTrimmer,
            audioPlayer = fakeAudioPlayer,
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        context.filesDir.deleteRecursively()
        org.koin.core.context.stopKoin()
    }

    @Test
    fun togglePlay_callsToggleSoundPlayUseCase() = runTest {
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = "path")
        viewModel.togglePlay(sound)
        advanceUntilIdle()
        coVerify(exactly = 1) { toggleSoundPlayUseCase(sound) }
    }

    @Test
    fun deleteSound_callsDeleteSoundUseCase() = runTest {
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = "path")
        viewModel.deleteSound(sound)
        advanceUntilIdle()
        coVerify(exactly = 1) { deleteSoundUseCase(sound) }
    }

    @Test
    fun startTrimming_setsPropertiesAndDecodesAmplitudes() = runTest {
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = "path", trimStart = 0.5f, trimEnd = 2.5f)
        
        viewModel.startTrimming(sound)
        
        // Before decoding finishes
        assertEquals(sound, viewModel.soundBeingTrimmed.value)
        assertEquals(0.5f, viewModel.trimStart.value)
        assertEquals(2.5f, viewModel.trimEnd.value)
        assertTrue(viewModel.isDecodingWaveform.value)
        
        advanceUntilIdle()
        
        // After decoding finishes
        assertFalse(viewModel.isDecodingWaveform.value)
        assertEquals(listOf(0.1f, 0.2f, 0.3f), viewModel.trimAmplitudes.value)
    }

    @Test
    fun updateTrim_updatesTrimStartAndTrimEnd() = runTest {
        viewModel.updateTrim(1.0f, 2.0f)
        assertEquals(1.0f, viewModel.trimStart.value)
        assertEquals(2.0f, viewModel.trimEnd.value)
    }

    @Test
    fun cancelTrimming_resetsState() = runTest {
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = "path")
        viewModel.startTrimming(sound)
        advanceUntilIdle()
        
        viewModel.cancelTrimming()
        
        assertNull(viewModel.soundBeingTrimmed.value)
        assertFalse(viewModel.isDecodingWaveform.value)
        assertTrue(viewModel.trimAmplitudes.value.isEmpty())
        assertEquals(0f, viewModel.trimStart.value)
        assertEquals(0f, viewModel.trimEnd.value)
    }

    @Test
    fun saveTrim_trimsAudio_deletesOldFile_updatesSound_andResetsState() = runTest {
        // Setup initial sound file
        val soundFile = File(context.filesDir, "original.wav")
        soundFile.writeText("original content")
        
        val sound = Sound(
            id = 123,
            title = "Laser",
            duration = 3.0f,
            fileFormat = "wav",
            filePath = soundFile.absolutePath,
            trimStart = 0f,
            trimEnd = 3.0f
        )
        
        viewModel.startTrimming(sound)
        advanceUntilIdle()
        
        // Update trim markers
        viewModel.updateTrim(0.5f, 2.5f)
        
        viewModel.saveTrim(context)
        
        advanceUntilIdle()
        
        // Assert old file deleted
        assertFalse(soundFile.exists())
        
        // Assert updateSoundUseCase called with new file path and properties
        coVerify(exactly = 1) { 
            updateSoundUseCase(withArg { updatedSound ->
                assertEquals(123, updatedSound.id)
                assertEquals(2.0f, updatedSound.duration) // 2.5 - 0.5
                assertEquals(0f, updatedSound.trimStart)
                assertEquals(2.0f, updatedSound.trimEnd)
                assertTrue(updatedSound.filePath.contains("trimmed_"))
                assertTrue(File(updatedSound.filePath).exists())
            }) 
        }
        
        // Assert state is reset
        assertNull(viewModel.soundBeingTrimmed.value)
        assertEquals(0f, viewModel.trimStart.value)
        assertEquals(0f, viewModel.trimEnd.value)
    }
    @Test
    fun togglePreview_whenNotPlaying_startsPlayPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = "path")
        viewModel.startTrimming(sound)
        
        assertFalse(viewModel.isPreviewPlaying.value)
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.isPreviewPlaying.value)
        
        io.mockk.coVerify {
            fakeAudioPlayer.playPreview(
                filePath = "path",
                trimStart = 0f,
                trimEnd = 3.0f
            )
        }
    }

    @Test
    fun togglePreview_whenPlaying_stopsPlayPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = "path")
        viewModel.startTrimming(sound)
        
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.isPreviewPlaying.value)
        
        viewModel.togglePreview()
        runCurrent()
        assertFalse(viewModel.isPreviewPlaying.value)
        io.mockk.coVerify { fakeAudioPlayer.stop() }
    }

    @Test
    fun updateTrim_whenPlaying_restartsPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = "path")
        viewModel.startTrimming(sound)
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.isPreviewPlaying.value)
        
        io.mockk.clearMocks(fakeAudioPlayer, answers = false)
        viewModel.updateTrim(1.0f, 2.5f)
        runCurrent()
        
        io.mockk.coVerify {
            fakeAudioPlayer.playPreview(
                filePath = "path",
                trimStart = 1.0f,
                trimEnd = 2.5f
            )
        }
    }

    @Test
    fun cancelTrimming_stopsPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = "path")
        viewModel.startTrimming(sound)
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.isPreviewPlaying.value)
        
        viewModel.cancelTrimming()
        runCurrent()
        assertFalse(viewModel.isPreviewPlaying.value)
        io.mockk.coVerify { fakeAudioPlayer.stop() }
    }

    @Test
    fun saveTrim_stopsPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        val soundFile = File(context.filesDir, "original_sound.wav")
        soundFile.writeText("audio content")
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = soundFile.absolutePath)
        
        viewModel.startTrimming(sound)
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.isPreviewPlaying.value)
        
        viewModel.saveTrim(context)
        advanceUntilIdle()
        
        assertFalse(viewModel.isPreviewPlaying.value)
        io.mockk.coVerify { fakeAudioPlayer.stop() }
    }

    @Test
    fun onCleared_stopsPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        val sound = Sound(id = 1, title = "Laser", duration = 3.0f, fileFormat = "wav", filePath = "path")
        viewModel.startTrimming(sound)
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.isPreviewPlaying.value)
        
        val onClearedReal = viewModel::class.java.getDeclaredMethod("onCleared")
        onClearedReal.isAccessible = true
        onClearedReal.invoke(viewModel)
        runCurrent()
        
        assertFalse(viewModel.isPreviewPlaying.value)
        io.mockk.coVerify { fakeAudioPlayer.stop() }
    }
}