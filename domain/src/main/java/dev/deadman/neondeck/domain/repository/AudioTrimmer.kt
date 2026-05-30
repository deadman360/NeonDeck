package dev.deadman.neondeck.domain.repository

interface AudioTrimmer {
    suspend fun getWaveformAmplitudes(filePath: String): List<Float>
    suspend fun trimAudio(inputPath: String, outputPath: String, startMs: Long, endMs: Long)
}
