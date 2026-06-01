package dev.deadman.neondeck.ui.soundboard

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioTrimmer
import dev.deadman.neondeck.domain.repository.SoundRepository
import dev.deadman.neondeck.domain.usecase.AddSoundUseCase
import dev.deadman.neondeck.domain.usecase.TrimAudioUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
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
class AddSoundViewModelTest {

    private lateinit var context: Context
    private lateinit var fakeSoundRepository: FakeSoundRepository
    private lateinit var addSoundUseCase: AddSoundUseCase
    private lateinit var trimAudioUseCase: TrimAudioUseCase
    private lateinit var fakeAudioTrimmer: FakeAudioTrimmer
    private lateinit var viewModel: AddSoundViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        fakeSoundRepository = FakeSoundRepository()
        addSoundUseCase = AddSoundUseCase(fakeSoundRepository)
        fakeAudioTrimmer = FakeAudioTrimmer()
        trimAudioUseCase = TrimAudioUseCase(fakeAudioTrimmer)

        viewModel = AddSoundViewModel(
            addSoundUseCase = addSoundUseCase,
            trimAudioUseCase = trimAudioUseCase,
            audioTrimmer = fakeAudioTrimmer,
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        // Clean up test images and audio files in context.filesDir
        context.filesDir.deleteRecursively()
        org.koin.core.context.stopKoin()
    }

    @Test
    fun saveSound_withNullImageUri_savesSoundWithoutImagePath() = runTest {
        // Setup state to AudioLoaded using reflection
        val stateField = AddSoundViewModel::class.java.getDeclaredField("_state")
        stateField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val stateFlow = stateField.get(viewModel) as MutableStateFlow<AddSoundState>
        
        val tempAudioFile = File(context.cacheDir, "temp_test.wav")
        tempAudioFile.writeText("audio bytes")
        
        stateFlow.value = AddSoundState.AudioLoaded(
            title = "Laser Blast",
            format = "WAV",
            duration = 5.0f,
            tempFilePath = tempAudioFile.absolutePath,
            amplitudes = listOf(0.1f, 0.2f),
            trimStart = 0f,
            trimEnd = 5.0f
        )

        var completed = false
        viewModel.saveSound(context, null) {
            completed = true
        }

        advanceUntilIdle()

        assertTrue(completed)
        assertEquals(AddSoundState.Success, viewModel.state.value)
        assertEquals(1, fakeSoundRepository.soundsList.size)
        
        val savedSound = fakeSoundRepository.soundsList.first()
        assertEquals("Laser Blast", savedSound.title)
        assertNull(savedSound.imagePath)
    }

    @Test
    fun saveSound_withNonNullImageUri_copiesImageAndSavesSoundWithImagePath() = runTest {
        // Setup state to AudioLoaded using reflection
        val stateField = AddSoundViewModel::class.java.getDeclaredField("_state")
        stateField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val stateFlow = stateField.get(viewModel) as MutableStateFlow<AddSoundState>
        
        val tempAudioFile = File(context.cacheDir, "temp_test_2.wav")
        tempAudioFile.writeText("audio bytes")
        
        stateFlow.value = AddSoundState.AudioLoaded(
            title = "Synth Blast",
            format = "WAV",
            duration = 3.5f,
            tempFilePath = tempAudioFile.absolutePath,
            amplitudes = listOf(0.3f, 0.4f),
            trimStart = 0.5f,
            trimEnd = 3.0f
        )

        // Create a dummy image file and its URI
        val dummyImageFile = File(context.cacheDir, "dummy_pic.jpg")
        dummyImageFile.writeText("fake image contents")
        val imageUri = Uri.fromFile(dummyImageFile)

        var completed = false
        viewModel.saveSound(context, imageUri) {
            completed = true
        }

        advanceUntilIdle()

        assertTrue(completed)
        assertEquals(AddSoundState.Success, viewModel.state.value)
        assertEquals(1, fakeSoundRepository.soundsList.size)

        val savedSound = fakeSoundRepository.soundsList.first()
        assertEquals("Synth Blast", savedSound.title)
        
        val savedImagePath = savedSound.imagePath
        assertNotNull(savedImagePath)
        
        val copiedImageFile = File(savedImagePath!!)
        assertTrue(copiedImageFile.exists())
        assertEquals("fake image contents", copiedImageFile.readText())
    }
}

class FakeAudioTrimmer : AudioTrimmer {
    override suspend fun getWaveformAmplitudes(filePath: String): List<Float> {
        return listOf(0.1f, 0.2f, 0.3f)
    }

    override suspend fun trimAudio(inputPath: String, outputPath: String, startMs: Long, endMs: Long) {
        // Write mock trimmed file
        val file = File(outputPath)
        file.parentFile?.mkdirs()
        file.writeText("trimmed audio bytes")
    }
}

class FakeSoundRepository : SoundRepository {
    val soundsList = mutableListOf<Sound>()

    override fun getSounds(): Flow<List<Sound>> = flowOf(soundsList)

    override suspend fun getSoundById(id: Int): Sound? = soundsList.find { it.id == id }

    override suspend fun insertSound(sound: Sound): Long {
        soundsList.add(sound)
        return soundsList.size.toLong()
    }

    override suspend fun updateSound(sound: Sound) {
        val idx = soundsList.indexOfFirst { it.id == sound.id }
        if (idx >= 0) soundsList[idx] = sound
    }

    override suspend fun deleteSound(sound: Sound) {
        soundsList.remove(sound)
    }
}
