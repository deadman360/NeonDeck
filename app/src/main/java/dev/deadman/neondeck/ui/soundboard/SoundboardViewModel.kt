package dev.deadman.neondeck.ui.soundboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.usecase.DeleteSoundUseCase
import dev.deadman.neondeck.domain.usecase.GetSoundsUseCase
import dev.deadman.neondeck.domain.usecase.ToggleSoundPlayUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import android.content.Context
import dev.deadman.neondeck.domain.repository.AudioTrimmer
import dev.deadman.neondeck.domain.repository.AudioPlayer
import kotlinx.coroutines.Job
import dev.deadman.neondeck.domain.usecase.TrimAudioUseCase
import dev.deadman.neondeck.domain.usecase.UpdateSoundUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class SoundboardViewModel(
    private val getSoundsUseCase: GetSoundsUseCase,
    private val toggleSoundPlayUseCase: ToggleSoundPlayUseCase,
    private val deleteSoundUseCase: DeleteSoundUseCase,
    private val updateSoundUseCase: UpdateSoundUseCase,
    private val trimAudioUseCase: TrimAudioUseCase,
    private val audioTrimmer: AudioTrimmer,
    private val audioPlayer: AudioPlayer,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _soundBeingTrimmed = MutableStateFlow<Sound?>(null)
    val soundBeingTrimmed: StateFlow<Sound?> = _soundBeingTrimmed

    private val _isPreviewPlaying = MutableStateFlow(false)
    val isPreviewPlaying: StateFlow<Boolean> = _isPreviewPlaying

    private var previewJob: Job? = null

    private val _isDecodingWaveform = MutableStateFlow(false)
    val isDecodingWaveform: StateFlow<Boolean> = _isDecodingWaveform

    private val _trimAmplitudes = MutableStateFlow<List<Float>>(emptyList())
    val trimAmplitudes: StateFlow<List<Float>> = _trimAmplitudes

    private val _trimStart = MutableStateFlow(0f)
    val trimStart: StateFlow<Float> = _trimStart

    private val _trimEnd = MutableStateFlow(0f)
    val trimEnd: StateFlow<Float> = _trimEnd

    fun startTrimming(sound: Sound) {
        _soundBeingTrimmed.value = sound
        _trimStart.value = sound.trimStart
        _trimEnd.value = sound.trimEnd ?: sound.duration
        _isDecodingWaveform.value = true
        _trimAmplitudes.value = emptyList()

        viewModelScope.launch {
            try {
                val amplitudes = audioTrimmer.getWaveformAmplitudes(sound.filePath)
                _trimAmplitudes.value = amplitudes
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isDecodingWaveform.value = false
            }
        }
    }

    fun updateTrim(start: Float, end: Float) {
        _trimStart.value = start
        _trimEnd.value = end
        if (_isPreviewPlaying.value) {
            startPreview()
        }
    }

    fun cancelTrimming() {
        stopPreview()
        _soundBeingTrimmed.value = null
        _isDecodingWaveform.value = false
        _trimAmplitudes.value = emptyList()
        _trimStart.value = 0f
        _trimEnd.value = 0f
    }

    fun saveTrim(context: Context) {
        val sound = _soundBeingTrimmed.value ?: return
        stopPreview()
        val currentStart = _trimStart.value
        val currentEnd = _trimEnd.value

        viewModelScope.launch {
            try {
                withContext(ioDispatcher) {
                    val finalFileName = "trimmed_${UUID.randomUUID()}.wav"
                    val finalFile = File(context.filesDir, finalFileName)

                    val startMs = (currentStart * 1000).toLong()
                    val endMs = (currentEnd * 1000).toLong()

                    trimAudioUseCase(
                        inputPath = sound.filePath,
                        outputPath = finalFile.absolutePath,
                        startMs = startMs,
                        endMs = endMs
                    )

                    val oldFile = File(sound.filePath)
                    if (oldFile.exists()) {
                        oldFile.delete()
                    }

                    val finalDuration = (endMs - startMs) / 1000f
                    val updatedSound = sound.copy(
                        filePath = finalFile.absolutePath,
                        duration = finalDuration,
                        trimStart = 0f,
                        trimEnd = finalDuration
                    )
                    updateSoundUseCase(updatedSound)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                cancelTrimming()
            }
        }
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val state: StateFlow<SoundboardState> = combine(
        getSoundsUseCase(),
        _searchQuery
    ) { sounds, query ->
        val filteredSounds = if (query.isBlank()) {
            sounds
        } else {
            sounds.filter { it.title.contains(query, ignoreCase = true) }
        }
        SoundboardState.Success(filteredSounds)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SoundboardState.Loading
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun togglePlay(sound: Sound) {
        viewModelScope.launch {
            toggleSoundPlayUseCase(sound)
        }
    }

    fun deleteSound(sound: Sound) {
        viewModelScope.launch {
            deleteSoundUseCase(sound)
        }
    }

    fun togglePreview() {
        if (_isPreviewPlaying.value) {
            stopPreview()
        } else {
            startPreview()
        }
    }

    private fun startPreview() {
        val sound = _soundBeingTrimmed.value ?: return
        previewJob?.cancel()
        _isPreviewPlaying.value = true
        previewJob = viewModelScope.launch {
            try {
                audioPlayer.playPreview(
                    filePath = sound.filePath,
                    trimStart = _trimStart.value,
                    trimEnd = _trimEnd.value
                )
            } finally {
                _isPreviewPlaying.value = false
            }
        }
    }

    private fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
        viewModelScope.launch {
            audioPlayer.stop()
        }
        _isPreviewPlaying.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stopPreview()
    }
}

sealed interface SoundboardState {
    object Loading : SoundboardState
    data class Success(val sounds: List<Sound>) : SoundboardState
}
