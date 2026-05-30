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

class SoundboardViewModel(
    private val getSoundsUseCase: GetSoundsUseCase,
    private val toggleSoundPlayUseCase: ToggleSoundPlayUseCase,
    private val deleteSoundUseCase: DeleteSoundUseCase
) : ViewModel() {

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
}

sealed interface SoundboardState {
    object Loading : SoundboardState
    data class Success(val sounds: List<Sound>) : SoundboardState
}
