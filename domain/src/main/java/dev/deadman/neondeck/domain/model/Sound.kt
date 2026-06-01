package dev.deadman.neondeck.domain.model

data class Sound(
    val id: Int = 0,
    val title: String,
    val duration: Float,
    val fileFormat: String,
    val filePath: String,
    val isPlaying: Boolean = false,
    val trimStart: Float = 0f,
    val trimEnd: Float? = null,
    val imagePath: String? = null
) {
    val displayDuration: Float
        get() = (trimEnd ?: duration) - trimStart
}
