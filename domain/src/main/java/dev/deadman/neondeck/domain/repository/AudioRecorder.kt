package dev.deadman.neondeck.domain.repository

import kotlinx.coroutines.flow.Flow
import java.io.File

interface AudioRecorder {
    fun start(outputFile: File)
    fun stop()
    val amplitudeFlow: Flow<Float>
}
