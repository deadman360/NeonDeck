package dev.deadman.neondeck.data.audio

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import dev.deadman.neondeck.domain.repository.AudioTrimmer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteOrder
import kotlin.math.abs

class AudioTrimmerImpl : AudioTrimmer {

    override suspend fun getWaveformAmplitudes(filePath: String): List<Float> = withContext(Dispatchers.IO) {
        val amplitudes = mutableListOf<Float>()
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(filePath)
            val trackIndex = selectAudioTrack(extractor)
            if (trackIndex < 0) return@withContext generateMockAmplitudes()

            val format = extractor.getTrackFormat(trackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return@withContext generateMockAmplitudes()

            extractor.selectTrack(trackIndex)
            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val info = MediaCodec.BufferInfo()
            var isEOS = false
            val rawAmplitudes = mutableListOf<Float>()

            while (!isEOS) {
                val inputIndex = codec.dequeueInputBuffer(10000)
                if (inputIndex >= 0) {
                    val inputBuffer = codec.getInputBuffer(inputIndex)
                    if (inputBuffer != null) {
                        val sampleSize = extractor.readSampleData(inputBuffer, 0)
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            isEOS = true
                        } else {
                            codec.queueInputBuffer(inputIndex, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                val outputIndex = codec.dequeueOutputBuffer(info, 10000)
                if (outputIndex >= 0) {
                    val outputBuffer = codec.getOutputBuffer(outputIndex)
                    if (outputBuffer != null) {
                        val shortBuffer = outputBuffer.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                        while (shortBuffer.hasRemaining()) {
                            val sample = shortBuffer.get().toFloat() / Short.MAX_VALUE
                            rawAmplitudes.add(abs(sample))
                        }
                    }
                    codec.releaseOutputBuffer(outputIndex, false)
                }
            }

            if (rawAmplitudes.isNotEmpty()) {
                val bucketSize = rawAmplitudes.size / 100
                if (bucketSize > 0) {
                    for (i in 0 until 100) {
                        val start = i * bucketSize
                        val end = (i + 1) * bucketSize
                        var sum = 0f
                        for (j in start until end) {
                            sum += rawAmplitudes[j]
                        }
                        amplitudes.add(sum / bucketSize)
                    }
                } else {
                    amplitudes.addAll(rawAmplitudes)
                    while (amplitudes.size < 100) amplitudes.add(0f)
                }
            } else {
                return@withContext generateMockAmplitudes()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext generateMockAmplitudes()
        } finally {
            try {
                codec?.stop()
                codec?.release()
                extractor.release()
            } catch (e: Exception) {
                // Ignore
            }
        }
        
        val maxVal = amplitudes.maxOrNull() ?: 1f
        if (maxVal > 0f) {
            amplitudes.map { it / maxVal }
        } else {
            amplitudes
        }
    }

    override suspend fun trimAudio(
        inputPath: String,
        outputPath: String,
        startMs: Long,
        endMs: Long
    ): Unit = withContext(Dispatchers.IO) {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        var outputStream: FileOutputStream? = null
        try {
            extractor.setDataSource(inputPath)
            val trackIndex = selectAudioTrack(extractor)
            if (trackIndex < 0) throw Exception("No audio track found")

            val format = extractor.getTrackFormat(trackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: throw Exception("Invalid format")
            val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            val channelCount = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

            extractor.selectTrack(trackIndex)
            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val tempPcmFile = File.createTempFile("temp_trim", ".pcm")
            outputStream = FileOutputStream(tempPcmFile)

            val info = MediaCodec.BufferInfo()
            var inputEOS = false
            var outputEOS = false
            val startUs = startMs * 1000
            val endUs = endMs * 1000

            extractor.seekTo(startUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)

            while (!outputEOS) {
                if (!inputEOS) {
                    val inputIndex = codec.dequeueInputBuffer(10000)
                    if (inputIndex >= 0) {
                        val inputBuffer = codec.getInputBuffer(inputIndex)
                        if (inputBuffer != null) {
                            val sampleSize = extractor.readSampleData(inputBuffer, 0)
                            val sampleTime = extractor.sampleTime
                            if (sampleSize < 0 || sampleTime > endUs) {
                                codec.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputEOS = true
                            } else {
                                codec.queueInputBuffer(inputIndex, 0, sampleSize, sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outputIndex = codec.dequeueOutputBuffer(info, 10000)
                if (outputIndex >= 0) {
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputEOS = true
                    }
                    if (info.presentationTimeUs >= startUs && info.presentationTimeUs <= endUs && info.size > 0) {
                        val outputBuffer = codec.getOutputBuffer(outputIndex)
                        if (outputBuffer != null) {
                            val chunk = ByteArray(info.size)
                            outputBuffer.get(chunk)
                            outputStream.write(chunk)
                        }
                    }
                    codec.releaseOutputBuffer(outputIndex, false)
                }
            }

            outputStream.flush()
            outputStream.close()
            outputStream = null

            writeWavFile(tempPcmFile, File(outputPath), sampleRate, channelCount)
            tempPcmFile.delete()

        } catch (e: Exception) {
            e.printStackTrace()
            try {
                File(inputPath).copyTo(File(outputPath), overwrite = true)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        } finally {
            try {
                codec?.stop()
                codec?.release()
                extractor.release()
                outputStream?.close()
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun selectAudioTrack(extractor: MediaExtractor): Int {
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: ""
            if (mime.startsWith("audio/")) {
                return i
            }
        }
        return -1
    }

    private fun generateMockAmplitudes(): List<Float> {
        val list = mutableListOf<Float>()
        for (i in 0 until 100) {
            val wave = abs(Math.sin(i * 0.1) * Math.cos(i * 0.05)).toFloat()
            list.add(wave)
        }
        return list
    }

    private fun writeWavFile(pcmFile: File, wavFile: File, sampleRate: Int, channels: Int) {
        val pcmLength = pcmFile.length()
        val header = ByteArray(44)
        val totalDataLen = pcmLength + 36
        val byteRate = sampleRate * channels * 2

        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1
        header[21] = 0
        header[22] = channels.toByte()
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = (channels * 2).toByte()
        header[33] = 0
        header[34] = 16
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (pcmLength and 0xff).toByte()
        header[41] = ((pcmLength shr 8) and 0xff).toByte()
        header[42] = ((pcmLength shr 16) and 0xff).toByte()
        header[43] = ((pcmLength shr 24) and 0xff).toByte()

        val wavStream = FileOutputStream(wavFile)
        wavStream.write(header)
        val pcmInput = FileInputStream(pcmFile)
        val buffer = ByteArray(1024)
        var bytesRead = pcmInput.read(buffer)
        while (bytesRead != -1) {
            wavStream.write(buffer, 0, bytesRead)
            bytesRead = pcmInput.read(buffer)
        }
        pcmInput.close()
        wavStream.close()
    }
}
