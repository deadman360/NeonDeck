package dev.deadman.neondeck.ui.record

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioRecorder
import dev.deadman.neondeck.domain.usecase.AddSoundUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class RecordUiState(
    val recordingState: RecordingState = RecordingState.IDLE,
    val soundName: String = "",
    val durationSeconds: Int = 0,
    val amplitudes: List<Float> = List(28) { 0.1f },
    val hasPermission: Boolean = false,
    val errorMessage: String? = null
)

class RecordViewModel(
    private val audioRecorder: AudioRecorder,
    private val addSoundUseCase: AddSoundUseCase,
    private val cacheDir: File,
    private val filesDir: File,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow(RecordUiState())
    val state: StateFlow<RecordUiState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var amplitudeJob: Job? = null
    private val tempFile: File by lazy { File(cacheDir, "temp_recording.m4a") }

    fun setPermissionState(granted: Boolean) {
        _state.update { it.copy(hasPermission = granted) }
    }

    fun updateSoundName(name: String) {
        _state.update { it.copy(soundName = name) }
    }

    fun startRecording() {
        if (!_state.value.hasPermission) {
            _state.update { it.copy(errorMessage = "Permission to record audio is not granted") }
            return
        }

        try {
            if (tempFile.exists()) {
                tempFile.delete()
            }
            audioRecorder.start(tempFile)
            _state.update {
                it.copy(
                    recordingState = RecordingState.RECORDING,
                    durationSeconds = 0,
                    amplitudes = List(28) { 0.1f },
                    errorMessage = null
                )
            }
            startTimer()
            observeAmplitudes()
        } catch (e: Exception) {
            _state.update { it.copy(errorMessage = "Failed to start recording: ${e.localizedMessage}") }
        }
    }

    fun stopRecording() {
        if (_state.value.recordingState != RecordingState.RECORDING) return

        audioRecorder.stop()
        stopTimer()
        stopObservingAmplitudes()

        _state.update {
            it.copy(
                recordingState = RecordingState.FINISHED
            )
        }
    }

    fun discardRecording() {
        viewModelScope.launch {
            withContext(ioDispatcher) {
                if (tempFile.exists()) {
                    tempFile.delete()
                }
            }
            _state.update {
                RecordUiState(
                    hasPermission = it.hasPermission
                )
            }
        }
    }

    fun saveRecording() {
        val currentState = _state.value
        if (currentState.recordingState != RecordingState.FINISHED) return

        viewModelScope.launch {
            _state.update { it.copy(recordingState = RecordingState.IDLE) }
            try {
                withContext(ioDispatcher) {
                    if (tempFile.exists()) {
                        val permanentFileName = "recorded_${UUID.randomUUID()}.m4a"
                        val permanentFile = File(filesDir, permanentFileName)
                        tempFile.copyTo(permanentFile, overwrite = true)
                        tempFile.delete()

                        val finalName = currentState.soundName.ifBlank { "Recorded Sound" }
                        val newSound = Sound(
                            title = finalName,
                            duration = currentState.durationSeconds.toFloat(),
                            fileFormat = "M4A",
                            filePath = permanentFile.absolutePath,
                            trimStart = 0f,
                            trimEnd = currentState.durationSeconds.toFloat()
                        )
                        addSoundUseCase(newSound)
                    }
                }
                _state.update {
                    RecordUiState(
                        hasPermission = it.hasPermission,
                        soundName = ""
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        recordingState = RecordingState.FINISHED,
                        errorMessage = "Failed to save recording: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _state.update { it.copy(durationSeconds = it.durationSeconds + 1) }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun observeAmplitudes() {
        amplitudeJob?.cancel()
        amplitudeJob = viewModelScope.launch {
            audioRecorder.amplitudeFlow.collectLatest { amplitude ->
                _state.update { state ->
                    val value = amplitude.coerceAtLeast(0.1f)
                    val newAmplitudes = state.amplitudes.drop(1) + value
                    state.copy(amplitudes = newAmplitudes)
                }
            }
        }
    }

    private fun stopObservingAmplitudes() {
        amplitudeJob?.cancel()
        amplitudeJob = null
    }

    override fun onCleared() {
        super.onCleared()
        audioRecorder.stop()
        stopTimer()
        stopObservingAmplitudes()
    }
}
