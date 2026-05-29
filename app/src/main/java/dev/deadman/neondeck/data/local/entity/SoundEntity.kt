package dev.deadman.neondeck.data.local.entity

import kotlin.time.Duration

data class SoundEntity(
    val id: Int = 0,
    val title: String,
    val duration: Float,
    val fileFormat: String,
    val filePath: String,
    val isPlaying: Boolean = false
)
