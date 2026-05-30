package dev.deadman.neondeck.ui.record

import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioRecorder
import dev.deadman.neondeck.domain.repository.SoundRepository
import dev.deadman.neondeck.domain.usecase.AddSoundUseCase
import dev.deadman.neondeck.ui.record.RecordingState
import dev.deadman.neondeck.ui.record.RecordUiState
import dev.deadman.neondeck.ui.record.RecordViewModel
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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class RecordViewModelTest {

    private lateinit var fakeAudioRecorder: FakeAudioRecorder
    private lateinit var fakeSoundRepository: FakeSoundRepository
    private lateinit var addSoundUseCase: AddSoundUseCase
    private lateinit var viewModel: RecordViewModel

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

        viewModel = RecordViewModel(
            audioRecorder = fakeAudioRecorder,
            addSoundUseCase = addSoundUseCase,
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
        if (tempFile == null) {
            println("ERROR IN DISCARD TEST: ${viewModel.state.value.errorMessage}")
        }
        assertNotNull(tempFile)
        tempFile!!.createNewFile()
        assertTrue(tempFile.exists())

        viewModel.stopRecording()
        runCurrent()

        viewModel.discardRecording()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(RecordingState.IDLE, state.recordingState)
        assertEquals("", state.soundName)
        assertEquals(0, state.durationSeconds)
        assertFalse(tempFile.exists())
    }

    @Test
    fun saveRecording_copiesFileToPermanentDirAndSavesSound() = runTest {
        viewModel.setPermissionState(true)
        viewModel.updateSoundName("My Voice Note")
        viewModel.startRecording()
        runCurrent()

        // Simulate file creation
        val tempFile = fakeAudioRecorder.targetFile
        if (tempFile == null) {
            println("ERROR IN SAVE TEST: ${viewModel.state.value.errorMessage}")
        }
        assertNotNull(tempFile)
        tempFile!!.writeText("audio data stub")

        // Progress time
        advanceTimeBy(5000L)
        runCurrent()
        viewModel.stopRecording()
        runCurrent()

        viewModel.saveRecording()
        advanceUntilIdle()

        // Verify temp file is deleted
        assertFalse(tempFile.exists())

        // Verify sound is inserted in repo
        assertEquals(1, fakeSoundRepository.soundsList.size)
        val sound = fakeSoundRepository.soundsList.first()
        assertEquals("My Voice Note", sound.title)
        assertEquals(5f, sound.duration)
        assertEquals("M4A", sound.fileFormat)
        assertTrue(sound.filePath.contains("recorded_"))
        assertTrue(File(sound.filePath).exists())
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
