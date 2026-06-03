package dev.deadman.neondeck.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import dev.deadman.neondeck.domain.model.Sound
import dev.deadman.neondeck.domain.repository.AudioPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class AudioPlayerImpl(
    private val context: Context
) : AudioPlayer {

    private val _playingSoundId = MutableStateFlow<Int?>(null)
    override val playingSoundId: StateFlow<Int?> = _playingSoundId.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private val soundPool: SoundPool by lazy {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(audioAttributes)
            .build()
    }

    private val loadedSounds = mutableMapOf<String, Int>()
    private var soundPoolPlayJob: Job? = null
    private var mediaPlayerJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())

    private var activeStreamId: Int? = null

    override suspend fun play(sound: Sound) {
        stop()

        _playingSoundId.value = sound.id
        val file = File(sound.filePath)
        if (!file.exists()) {
            _playingSoundId.value = null
            return
        }

        val trimEnd = sound.trimEnd
        val hasLogicalTrim = sound.trimStart > 0f || (trimEnd != null && trimEnd < sound.duration)
        val isLongTrack = sound.duration > 5.0f
        val isLoop = sound.title.contains("Loop", ignoreCase = true)

        if (isLongTrack || hasLogicalTrim) {
            playMediaPlayer(sound, isLoop)
        } else {
            playSoundPool(sound)
        }
    }

    private fun playMediaPlayer(sound: Sound, isLoop: Boolean) {
        try {
            val player = MediaPlayer().apply {
                setDataSource(sound.filePath)
                prepare()
            }
            mediaPlayer = player
            val startMs = (sound.trimStart * 1000).toInt()
            player.seekTo(startMs)
            player.start()

            player.setOnCompletionListener {
                _playingSoundId.value = null
                coroutineScope.launch { stop() }
            }

            mediaPlayerJob?.cancel()
            mediaPlayerJob = coroutineScope.launch {
                val delayMs = (sound.displayDuration * 1000).toLong()
                if (isLoop) {
                    while (true) {
                        delay(delayMs)
                        player.seekTo(startMs)
                        if (!player.isPlaying) {
                            player.start()
                        }
                    }
                } else {
                    delay(delayMs)
                    _playingSoundId.value = null
                    stop()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _playingSoundId.value = null
        }
    }

    private fun playSoundPool(sound: Sound) {
        val sampleId = loadedSounds[sound.filePath]
        if (sampleId != null) {
            playSoundPoolSample(sampleId, sound)
        } else {
            val loadedId = soundPool.load(sound.filePath, 1)
            loadedSounds[sound.filePath] = loadedId
            soundPool.setOnLoadCompleteListener { _, sample, status ->
                if (sample == loadedId && status == 0) {
                    playSoundPoolSample(loadedId, sound)
                }
            }
        }
    }

    private fun playSoundPoolSample(sampleId: Int, sound: Sound) {
        val streamId = soundPool.play(sampleId, 1.0f, 1.0f, 1, 0, 1.0f)
        activeStreamId = streamId
        
        soundPoolPlayJob?.cancel()
        soundPoolPlayJob = coroutineScope.launch {
            val playDurationMs = (sound.displayDuration * 1000).toLong()
            delay(playDurationMs)
            if (_playingSoundId.value == sound.id) {
                _playingSoundId.value = null
                soundPool.stop(streamId)
                if (activeStreamId == streamId) {
                    activeStreamId = null
                }
            }
        }
    }

    override suspend fun playPreview(filePath: String, trimStart: Float, trimEnd: Float) {
        stop()

        val file = File(filePath)
        if (!file.exists()) return

        val player = MediaPlayer().apply {
            setDataSource(filePath)
            prepare()
            val startMs = (trimStart * 1000).toInt()
            seekTo(startMs)
            start()
        }
        mediaPlayer = player

        try {
            val durationMs = ((trimEnd - trimStart) * 1000).toLong()
            if (durationMs > 0) {
                delay(durationMs)
            }
        } finally {
            if (mediaPlayer === player) {
                stop()
            } else {
                try {
                    if (player.isPlaying) {
                        player.stop()
                    }
                } catch (e: Exception) {}
                player.release()
            }
        }
    }

    override suspend fun stop() {
        soundPoolPlayJob?.cancel()
        soundPoolPlayJob = null

        mediaPlayerJob?.cancel()
        mediaPlayerJob = null

        activeStreamId?.let {
            soundPool.stop(it)
            activeStreamId = null
        }

        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
            } catch (e: Exception) {
                // Ignore if state was already stopped
            }
            it.release()
        }
        mediaPlayer = null
        _playingSoundId.value = null
    }

    override fun release() {
        soundPoolPlayJob?.cancel()
        mediaPlayerJob?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
        soundPool.release()
    }
}
