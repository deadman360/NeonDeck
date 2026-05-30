package dev.deadman.neondeck.data.audio

import android.content.Context
import android.media.MediaRecorder
import dev.deadman.neondeck.domain.repository.AudioRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import java.io.File

class AudioRecorderImpl(
    private val context: Context
) : AudioRecorder {

    private var mediaRecorder: MediaRecorder? = null
    private var pollingJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + Job())

    private val _amplitudeFlow = MutableSharedFlow<Float>()
    override val amplitudeFlow: Flow<Float> = _amplitudeFlow

    override fun start(outputFile: File) {
        stop()

        try {
            val recorder = MediaRecorder(context).apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outputFile.absolutePath)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(128000)
                prepare()
                start()
            }
            mediaRecorder = recorder
            startPollingAmplitude()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun stop() {
        pollingJob?.cancel()
        pollingJob = null

        mediaRecorder?.let {
            try {
                it.stop()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                try {
                    it.release()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        mediaRecorder = null
    }

    private fun startPollingAmplitude() {
        pollingJob = coroutineScope.launch {
            while (mediaRecorder != null) {
                try {
                    val maxAmp = mediaRecorder?.maxAmplitude ?: 0
                    // maxAmplitude returns values between 0 and 32767
                    // Normalize to 0.0f - 1.0f range
                    val normalized = (maxAmp.toFloat() / 32767f).coerceIn(0f, 1f)
                    _amplitudeFlow.emit(normalized)
                } catch (e: Exception) {
                    // Ignore or log. If mediaRecorder is released/null, this might throw
                }
                delay(100L)
            }
        }
    }
}
