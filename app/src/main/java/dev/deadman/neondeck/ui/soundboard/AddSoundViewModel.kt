package dev.deadman.neondeck.ui.soundboard

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioTrimmer
import dev.deadman.neondeck.domain.usecase.AddSoundUseCase
import dev.deadman.neondeck.domain.usecase.TrimAudioUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class AddSoundViewModel(
    private val addSoundUseCase: AddSoundUseCase,
    private val trimAudioUseCase: TrimAudioUseCase,
    private val audioTrimmer: AudioTrimmer,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow<AddSoundState>(AddSoundState.Idle)
    val state: StateFlow<AddSoundState> = _state

    fun reset() {
        _state.value = AddSoundState.Idle
    }

    fun loadAudio(context: Context, uri: Uri) {
        viewModelScope.launch {
            _state.value = AddSoundState.ProcessingWaveform
            try {
                val resolvedAudio = resolveAudioUri(context, uri)
                if (resolvedAudio != null) {
                    val amplitudes = audioTrimmer.getWaveformAmplitudes(resolvedAudio.tempFile.absolutePath)
                    _state.value = AddSoundState.AudioLoaded(
                        title = resolvedAudio.fileName.substringBeforeLast("."),
                        format = resolvedAudio.format,
                        duration = resolvedAudio.durationMs / 1000f,
                        tempFilePath = resolvedAudio.tempFile.absolutePath,
                        amplitudes = amplitudes,
                        trimStart = 0f,
                        trimEnd = resolvedAudio.durationMs / 1000f
                    )
                } else {
                    _state.value = AddSoundState.Error("Could not read audio file metadata")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _state.value = AddSoundState.Error(e.localizedMessage ?: "Failed to load audio file")
            }
        }
    }

    fun updateTrim(start: Float, end: Float) {
        val currentState = _state.value
        if (currentState is AddSoundState.AudioLoaded) {
            _state.value = currentState.copy(trimStart = start, trimEnd = end)
        }
    }

    fun updateTitle(title: String) {
        val currentState = _state.value
        if (currentState is AddSoundState.AudioLoaded) {
            _state.value = currentState.copy(title = title)
        }
    }

    fun saveSound(context: Context, imageUri: Uri?, onComplete: () -> Unit) {
        val currentState = _state.value as? AddSoundState.AudioLoaded ?: return
        viewModelScope.launch {
            _state.value = AddSoundState.Saving
            try {
                withContext(ioDispatcher) {
                    val finalFileName = "trimmed_${UUID.randomUUID()}.wav"
                    val finalFile = File(context.filesDir, finalFileName)

                    val startMs = (currentState.trimStart * 1000).toLong()
                    val endMs = (currentState.trimEnd * 1000).toLong()

                    trimAudioUseCase(
                        inputPath = currentState.tempFilePath,
                        outputPath = finalFile.absolutePath,
                        startMs = startMs,
                        endMs = endMs
                    )

                    val imagesDir = File(context.filesDir, "images")
                    if (!imagesDir.exists()) {
                        imagesDir.mkdirs()
                    }
                    val imagePath = imageUri?.let { uri ->
                        val targetFile = File(imagesDir, "thumb_${UUID.randomUUID()}.jpg")
                        context.contentResolver.openInputStream(uri)?.use { inputStream ->
                            FileOutputStream(targetFile).use { outputStream ->
                                inputStream.copyTo(outputStream)
                            }
                        }
                        targetFile.absolutePath
                    }

                    val finalDuration = (endMs - startMs) / 1000f
                    val newSound = Sound(
                        title = currentState.title.ifBlank { "Untitled Sound" },
                        duration = finalDuration,
                        fileFormat = "WAV",
                        filePath = finalFile.absolutePath,
                        trimStart = 0f,
                        trimEnd = finalDuration,
                        imagePath = imagePath
                    )
                    addSoundUseCase(newSound)

                    try {
                        File(currentState.tempFilePath).delete()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                _state.value = AddSoundState.Success
                onComplete()
            } catch (e: Exception) {
                e.printStackTrace()
                _state.value = AddSoundState.Error(e.localizedMessage ?: "Failed to save trimmed audio")
            }
        }
    }

    private suspend fun resolveAudioUri(context: Context, uri: Uri): ResolvedAudio? = withContext(ioDispatcher) {
        var fileName = "imported_audio.wav"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1 && cursor.moveToFirst()) {
                fileName = cursor.getString(nameIndex)
            }
        }

        val tempFile = File.createTempFile("temp_import", ".wav", context.cacheDir)
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(tempFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        } ?: return@withContext null

        val retriever = MediaMetadataRetriever()
        var durationMs = 0L
        try {
            retriever.setDataSource(tempFile.absolutePath)
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            retriever.release()
        }

        if (durationMs <= 0L) {
            return@withContext null
        }

        val format = fileName.substringAfterLast(".", "wav").uppercase()

        ResolvedAudio(
            tempFile = tempFile,
            fileName = fileName,
            durationMs = durationMs,
            format = format
        )
    }

    private data class ResolvedAudio(
        val tempFile: File,
        val fileName: String,
        val durationMs: Long,
        val format: String
    )
}

sealed interface AddSoundState {
    object Idle : AddSoundState
    object ProcessingWaveform : AddSoundState
    data class AudioLoaded(
        val title: String,
        val format: String,
        val duration: Float,
        val tempFilePath: String,
        val amplitudes: List<Float>,
        val trimStart: Float,
        val trimEnd: Float
    ) : AddSoundState
    object Saving : AddSoundState
    object Success : AddSoundState
    data class Error(val message: String) : AddSoundState
}
