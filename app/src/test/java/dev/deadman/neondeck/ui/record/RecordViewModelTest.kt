package dev.deadman.neondeck.ui.record

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioRecorder
import dev.deadman.neondeck.domain.repository.AudioTrimmer
import dev.deadman.neondeck.domain.repository.SoundRepository
import dev.deadman.neondeck.domain.repository.AudioPlayer
import dev.deadman.neondeck.domain.usecase.AddSoundUseCase
import dev.deadman.neondeck.domain.usecase.TrimAudioUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.delay
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class RecordViewModelTest {

    private lateinit var fakeAudioRecorder: FakeAudioRecorder
    private lateinit var fakeSoundRepository: FakeSoundRepository
    private lateinit var addSoundUseCase: AddSoundUseCase
    private lateinit var fakeAudioTrimmer: FakeAudioTrimmer
    private lateinit var trimAudioUseCase: TrimAudioUseCase
    private lateinit var viewModel: RecordViewModel
    private lateinit var fakeAudioPlayer: AudioPlayer

    private lateinit var testCacheDir: File
    private lateinit var testFilesDir: File

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        testCacheDir = File("build/tmp/testCacheDir")
        testFilesDir = File("build/tmp/testFilesDir")
        testCacheDir.mkdirs()
        testFilesDir.mkdirs()

        fakeAudioRecorder = FakeAudioRecorder()
        fakeSoundRepository = FakeSoundRepository()
        addSoundUseCase = AddSoundUseCase(fakeSoundRepository)
        fakeAudioTrimmer = FakeAudioTrimmer()
        trimAudioUseCase = TrimAudioUseCase(fakeAudioTrimmer)
        fakeAudioPlayer = mockk<AudioPlayer>(relaxed = true)

        viewModel = RecordViewModel(
            audioRecorder = fakeAudioRecorder,
            addSoundUseCase = addSoundUseCase,
            audioTrimmer = fakeAudioTrimmer,
            trimAudioUseCase = trimAudioUseCase,
            audioPlayer = fakeAudioPlayer,
            cacheDir = testCacheDir,
            filesDir = testFilesDir,
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        testCacheDir.deleteRecursively()
        testFilesDir.deleteRecursively()
    }

    @Test
    fun initialState_isCorrect() {
        val state = viewModel.state.value
        assertEquals(RecordingState.IDLE, state.recordingState)
        assertEquals("", state.soundName)
        assertEquals(0, state.durationSeconds)
        assertEquals(28, state.amplitudes.size)
        assertTrue(state.amplitudes.all { it == 0.1f })
        assertFalse(state.hasPermission)
        assertNull(state.errorMessage)
        assertEquals(0f, state.trimStart)
        assertEquals(0f, state.trimEnd)
        assertFalse(state.isProcessingWaveform)
        assertEquals(emptyList<Float>(), state.decodedAmplitudes)
        assertNull(state.imageUri)
    }

    @Test
    fun setPermissionState_updatesState() {
        viewModel.setPermissionState(true)
        assertTrue(viewModel.state.value.hasPermission)

        viewModel.setPermissionState(false)
        assertFalse(viewModel.state.value.hasPermission)
    }

    @Test
    fun startRecording_withoutPermission_setsErrorMessage() {
        viewModel.startRecording()
        val state = viewModel.state.value
        assertEquals(RecordingState.IDLE, state.recordingState)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun startRecording_withPermission_updatesStateAndStartsRecorder() = runTest {
        viewModel.setPermissionState(true)
        viewModel.startRecording()
        runCurrent()

        val state = viewModel.state.value
        assertEquals(RecordingState.RECORDING, state.recordingState)
        assertNull(state.errorMessage)
        assertTrue(fakeAudioRecorder.isRecording)
        assertNotNull(fakeAudioRecorder.targetFile)
        
        viewModel.stopRecording()
    }

    @Test
    fun recordingTimer_incrementsSeconds() = runTest {
        viewModel.setPermissionState(true)
        viewModel.startRecording()
        runCurrent()

        assertEquals(0, viewModel.state.value.durationSeconds)

        // Advance 3 seconds
        advanceTimeBy(3000L)
        runCurrent()
        assertEquals(3, viewModel.state.value.durationSeconds)
        
        viewModel.stopRecording()
    }

    @Test
    fun recordingAmplitudes_shiftsWindowAndUpdatesState() = runTest {
        viewModel.setPermissionState(true)
        viewModel.startRecording()
        runCurrent()

        // Emitting an amplitude should shift the list
        fakeAudioRecorder.emitAmplitude(0.5f)
        runCurrent()

        val state = viewModel.state.value
        assertEquals(0.5f, state.amplitudes.last())
        assertEquals(0.1f, state.amplitudes.first())
        assertEquals(28, state.amplitudes.size)
        
        viewModel.stopRecording()
    }

    @Test
    fun stopRecording_transitionsStateToFinishedAndStopsRecorder() = runTest {
        viewModel.setPermissionState(true)
        viewModel.startRecording()
        runCurrent()

        viewModel.stopRecording()
        runCurrent()

        val state = viewModel.state.value
        assertEquals(RecordingState.FINISHED, state.recordingState)
        assertFalse(fakeAudioRecorder.isRecording)
    }

    @Test
    fun discardRecording_deletesFileAndResetsState() = runTest {
        viewModel.setPermissionState(true)
        viewModel.startRecording()
        runCurrent()

        // Simulate file creation by recorder
        val tempFile = fakeAudioRecorder.targetFile
        assertNotNull(tempFile)
        tempFile!!.createNewFile()
        assertTrue(tempFile.exists())

        viewModel.stopRecording()
        advanceUntilIdle()

        viewModel.discardRecording()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(RecordingState.IDLE, state.recordingState)
        assertEquals("", state.soundName)
        assertEquals(0, state.durationSeconds)
        assertFalse(tempFile.exists())
        assertEquals(0f, state.trimStart)
        assertEquals(0f, state.trimEnd)
        assertEquals(emptyList<Float>(), state.decodedAmplitudes)
        assertNull(state.imageUri)
    }

    @Test
    fun saveRecording_copiesFileToPermanentDirAndSavesSound() = runTest {
        viewModel.setPermissionState(true)
        viewModel.updateSoundName("My Voice Note")
        viewModel.startRecording()
        runCurrent()

        // Simulate file creation
        val tempFile = fakeAudioRecorder.targetFile
        assertNotNull(tempFile)
        tempFile!!.writeText("audio data stub")

        // Progress time
        advanceTimeBy(5000L)
        runCurrent()
        viewModel.stopRecording()
        advanceUntilIdle()

        val context = mockk<Context>(relaxed = true)
        viewModel.saveRecording(context)
        advanceUntilIdle()

        // Verify temp file is deleted
        assertFalse(tempFile.exists())

        // Verify sound is inserted in repo
        assertEquals(1, fakeSoundRepository.soundsList.size)
        val sound = fakeSoundRepository.soundsList.first()
        assertEquals("My Voice Note", sound.title)
        assertEquals(5f, sound.duration)
        assertEquals("M4A", sound.fileFormat)
        assertEquals(0f, sound.trimStart)
        assertEquals(5f, sound.trimEnd)
        assertTrue(sound.filePath.contains("recorded_"))
        assertTrue(File(sound.filePath).exists())
    }

    @Test
    fun updateTrim_updatesState() {
        viewModel.updateTrim(2.5f, 7.5f)
        val state = viewModel.state.value
        assertEquals(2.5f, state.trimStart)
        assertEquals(7.5f, state.trimEnd)
    }

    @Test
    fun updateImageUri_updatesState() {
        val mockUri = mockk<Uri>()
        viewModel.updateImageUri(mockUri)
        val state = viewModel.state.value
        assertEquals(mockUri, state.imageUri)
    }

    @Test
    fun stopRecording_decodesAmplitudesSuccessfully() = runTest {
        viewModel.setPermissionState(true)
        viewModel.startRecording()
        runCurrent()

        advanceTimeBy(4000L)
        runCurrent()

        fakeAudioTrimmer.amplitudesToReturn = listOf(0.5f, 0.6f, 0.7f)

        viewModel.stopRecording()
        assertTrue(viewModel.state.value.isProcessingWaveform)

        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isProcessingWaveform)
        assertEquals(listOf(0.5f, 0.6f, 0.7f), state.decodedAmplitudes)
        assertEquals(0f, state.trimStart)
        assertEquals(4f, state.trimEnd)
    }

    @Test
    fun stopRecording_decodingFailure_handlesException() = runTest {
        viewModel.setPermissionState(true)
        viewModel.startRecording()
        runCurrent()

        fakeAudioTrimmer.throwException = true

        viewModel.stopRecording()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isProcessingWaveform)
        assertEquals(emptyList<Float>(), state.decodedAmplitudes)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("Decoding failed"))
    }

    @Test
    fun saveRecording_withImageUri_copiesImageSuccessfully() = runTest {
        viewModel.setPermissionState(true)
        viewModel.startRecording()
        runCurrent()

        val tempFile = fakeAudioRecorder.targetFile
        assertNotNull(tempFile)
        tempFile!!.writeText("dummy audio")

        advanceTimeBy(3000L)
        runCurrent()
        viewModel.stopRecording()
        advanceUntilIdle()

        viewModel.updateTrim(1.0f, 2.5f)
        val mockUri = mockk<Uri>()
        viewModel.updateImageUri(mockUri)

        val context = mockk<Context>(relaxed = true)
        val contentResolver = mockk<ContentResolver>(relaxed = true)
        every { context.contentResolver } returns contentResolver
        
        val dummyImageBytes = "dummy image data".toByteArray()
        every { contentResolver.openInputStream(mockUri) } returns ByteArrayInputStream(dummyImageBytes)

        viewModel.saveRecording(context)
        advanceUntilIdle()

        assertNull(fakeAudioTrimmer.trimAudioCalledWith)

        assertEquals(1, fakeSoundRepository.soundsList.size)
        val sound = fakeSoundRepository.soundsList.first()
        assertEquals(3.0f, sound.duration)
        assertEquals(1.0f, sound.trimStart)
        assertEquals(2.5f, sound.trimEnd)
        assertEquals("M4A", sound.fileFormat)
        assertNotNull(sound.imagePath)
        assertTrue(File(sound.imagePath!!).exists())
        assertEquals("dummy image data", File(sound.imagePath!!).readText())
    }

    @Test
    fun saveRecording_copyFailure_handlesExceptionAndRestoresState() = runTest {
        val nonWritableFilesDir = File(testFilesDir, "some_file")
        nonWritableFilesDir.createNewFile()
        
        val viewModelWithFailure = RecordViewModel(
            audioRecorder = fakeAudioRecorder,
            addSoundUseCase = addSoundUseCase,
            audioTrimmer = fakeAudioTrimmer,
            trimAudioUseCase = trimAudioUseCase,
            audioPlayer = fakeAudioPlayer,
            cacheDir = testCacheDir,
            filesDir = nonWritableFilesDir,
            ioDispatcher = testDispatcher
        )

        viewModelWithFailure.setPermissionState(true)
        viewModelWithFailure.startRecording()
        runCurrent()

        val tempFile = fakeAudioRecorder.targetFile
        assertNotNull(tempFile)
        tempFile!!.writeText("dummy audio")

        viewModelWithFailure.stopRecording()
        advanceUntilIdle()

        val context = mockk<Context>(relaxed = true)
        viewModelWithFailure.saveRecording(context)
        advanceUntilIdle()

        val state = viewModelWithFailure.state.value
        assertEquals(RecordingState.FINISHED, state.recordingState)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("Failed to save recording"))
    }

    @Test
    fun togglePreview_whenNotPlaying_startsPlayPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        assertFalse(viewModel.state.value.isPreviewPlaying)
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.state.value.isPreviewPlaying)
        
        io.mockk.coVerify(exactly = 1) {
            fakeAudioPlayer.playPreview(
                filePath = any(),
                trimStart = any(),
                trimEnd = any()
            )
        }
    }

    @Test
    fun togglePreview_whenPlaying_stopsPlayPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.state.value.isPreviewPlaying)
        
        viewModel.togglePreview()
        runCurrent()
        assertFalse(viewModel.state.value.isPreviewPlaying)
        io.mockk.coVerify(exactly = 1) { fakeAudioPlayer.stop() }
    }

    @Test
    fun updateTrim_whenPlaying_restartsPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.state.value.isPreviewPlaying)
        
        io.mockk.clearMocks(fakeAudioPlayer, answers = false)
        viewModel.updateTrim(1.0f, 4.0f)
        runCurrent()
        
        io.mockk.coVerify(exactly = 1) {
            fakeAudioPlayer.playPreview(
                filePath = any(),
                trimStart = 1.0f,
                trimEnd = 4.0f
            )
        }
    }

    @Test
    fun discardRecording_stopsPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.state.value.isPreviewPlaying)
        
        viewModel.discardRecording()
        runCurrent()
        assertFalse(viewModel.state.value.isPreviewPlaying)
        io.mockk.coVerify(exactly = 1) { fakeAudioPlayer.stop() }
    }

    @Test
    fun saveRecording_stopsPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        
        viewModel.setPermissionState(true)
        viewModel.startRecording()
        runCurrent()
        
        val tempFile = fakeAudioRecorder.targetFile
        assertNotNull(tempFile)
        tempFile!!.writeText("audio data stub")
        
        viewModel.stopRecording()
        advanceUntilIdle()
        
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.state.value.isPreviewPlaying)
        
        val context = mockk<Context>(relaxed = true)
        viewModel.saveRecording(context)
        advanceUntilIdle()
        
        assertFalse(viewModel.state.value.isPreviewPlaying)
        io.mockk.coVerify(exactly = 1) { fakeAudioPlayer.stop() }
    }

    @Test
    fun onCleared_stopsPreview() = runTest {
        io.mockk.coEvery { fakeAudioPlayer.playPreview(any(), any(), any()) } coAnswers {
            delay(10000L)
        }
        viewModel.togglePreview()
        runCurrent()
        assertTrue(viewModel.state.value.isPreviewPlaying)
        
        val onClearedMethod = viewModel::class.java.getDeclaredMethod("onCleared")
        onClearedMethod.isAccessible = true
        onClearedMethod.invoke(viewModel)
        runCurrent()
        
        assertFalse(viewModel.state.value.isPreviewPlaying)
        io.mockk.coVerify(exactly = 1) { fakeAudioPlayer.stop() }
    }
}

class FakeAudioRecorder : AudioRecorder {
    var isRecording = false
    var targetFile: File? = null
    private val mutableAmplitudeFlow = MutableSharedFlow<Float>()
    override val amplitudeFlow: Flow<Float> = mutableAmplitudeFlow

    override fun start(outputFile: File) {
        isRecording = true
        targetFile = outputFile
    }

    override fun stop() {
        isRecording = false
    }

    suspend fun emitAmplitude(value: Float) {
        mutableAmplitudeFlow.emit(value)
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

class FakeAudioTrimmer : AudioTrimmer {
    var amplitudesToReturn = listOf(0.1f, 0.2f, 0.3f)
    var getWaveformAmplitudesCalledWith: String? = null
    var trimAudioCalledWith: TrimAudioCall? = null
    var throwException = false

    data class TrimAudioCall(
        val inputPath: String,
        val outputPath: String,
        val startMs: Long,
        val endMs: Long
    )

    override suspend fun getWaveformAmplitudes(filePath: String): List<Float> {
        if (throwException) {
            throw Exception("Decoding failed")
        }
        getWaveformAmplitudesCalledWith = filePath
        return amplitudesToReturn
    }

    override suspend fun trimAudio(inputPath: String, outputPath: String, startMs: Long, endMs: Long) {
        if (throwException) {
            throw Exception("Trimming failed")
        }
        trimAudioCalledWith = TrimAudioCall(inputPath, outputPath, startMs, endMs)
        File(outputPath).writeText("trimmed audio data")
    }
}