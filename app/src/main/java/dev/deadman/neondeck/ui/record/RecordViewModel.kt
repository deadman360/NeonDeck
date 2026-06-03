package dev.deadman.neondeck.ui.record

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioRecorder
import android.content.Context
import android.net.Uri
import dev.deadman.neondeck.domain.repository.AudioTrimmer
import dev.deadman.neondeck.domain.repository.AudioPlayer
import dev.deadman.neondeck.domain.usecase.AddSoundUseCase
import dev.deadman.neondeck.domain.usecase.TrimAudioUseCase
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
    val errorMessage: String? = null,
    val trimStart: Float = 0f,
    val trimEnd: Float = 0f,
    val isProcessingWaveform: Boolean = false,
    val decodedAmplitudes: List<Float> = emptyList(),
    val imageUri: Uri? = null,
    val isPreviewPlaying: Boolean = false
)

class RecordViewModel(
    private val audioRecorder: AudioRecorder,
    private val addSoundUseCase: AddSoundUseCase,
    private val audioTrimmer: AudioTrimmer,
    private val trimAudioUseCase: TrimAudioUseCase,
    private val audioPlayer: AudioPlayer,
    private val cacheDir: File,
    private val filesDir: File,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow(RecordUiState())
    val state: StateFlow<RecordUiState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var amplitudeJob: Job? = null
    private var previewJob: Job? = null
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
                recordingState = RecordingState.FINISHED,
                isProcessingWaveform = true
            )
        }

        viewModelScope.launch {
            try {
                val amplitudes = audioTrimmer.getWaveformAmplitudes(tempFile.absolutePath)
                _state.update {
                    it.copy(
                        decodedAmplitudes = amplitudes,
                        trimStart = 0f,
                        trimEnd = it.durationSeconds.toFloat(),
                        isProcessingWaveform = false
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        decodedAmplitudes = emptyList(),
                        trimStart = 0f,
                        trimEnd = it.durationSeconds.toFloat(),
                        isProcessingWaveform = false,
                        errorMessage = "Failed to process waveform: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun updateTrim(start: Float, end: Float) {
        _state.update { it.copy(trimStart = start, trimEnd = end) }
        if (_state.value.isPreviewPlaying) {
            startPreview()
        }
    }

    fun updateImageUri(uri: Uri?) {
        _state.update { it.copy(imageUri = uri) }
    }

    fun discardRecording() {
        stopPreview()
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

    fun saveRecording(context: Context) {
        val currentState = _state.value
        if (currentState.recordingState != RecordingState.FINISHED) return
        stopPreview()

        viewModelScope.launch {
            _state.update { it.copy(recordingState = RecordingState.IDLE) }
            try {
                withContext(ioDispatcher) {
                    if (tempFile.exists()) {
                        val permanentFileName = "recorded_${UUID.randomUUID()}.wav"
                        val permanentFile = File(filesDir, permanentFileName)

                        val startMs = (currentState.trimStart * 1000).toLong()
                        val endMs = (currentState.trimEnd * 1000).toLong()

                        trimAudioUseCase(
                            inputPath = tempFile.absolutePath,
                            outputPath = permanentFile.absolutePath,
                            startMs = startMs,
                            endMs = endMs
                        )

                        val imagesDir = File(filesDir, "images")
                        if (!imagesDir.exists()) {
                            imagesDir.mkdirs()
                        }
                        val imagePath = currentState.imageUri?.let { uri ->
                            val targetFile = File(imagesDir, "thumb_${UUID.randomUUID()}.jpg")
                            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                                java.io.FileOutputStream(targetFile).use { outputStream ->
                                    inputStream.copyTo(outputStream)
                                }
                            }
                            targetFile.absolutePath
                        }

                        tempFile.delete()

                        val finalName = currentState.soundName.ifBlank { "Recorded Sound" }
                        val finalDuration = (endMs - startMs) / 1000f
                        val newSound = Sound(
                            title = finalName,
                            duration = finalDuration,
                            fileFormat = "WAV",
                            filePath = permanentFile.absolutePath,
                            trimStart = 0f,
                            trimEnd = finalDuration,
                            imagePath = imagePath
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

    fun togglePreview() {
        if (_state.value.isPreviewPlaying) {
            stopPreview()
        } else {
            startPreview()
        }
    }

    private fun startPreview() {
        previewJob?.cancel()
        _state.update { it.copy(isPreviewPlaying = true) }
        previewJob = viewModelScope.launch {
            try {
                audioPlayer.playPreview(
                    filePath = tempFile.absolutePath,
                    trimStart = _state.value.trimStart,
                    trimEnd = _state.value.trimEnd
                )
            } finally {
                _state.update { it.copy(isPreviewPlaying = false) }
            }
        }
    }

    private fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
        viewModelScope.launch {
            audioPlayer.stop()
        }
        _state.update { it.copy(isPreviewPlaying = false) }
    }

    override fun onCleared() {
        super.onCleared()
        audioRecorder.stop()
        stopPreview()
        stopTimer()
        stopObservingAmplitudes()
    }
}
