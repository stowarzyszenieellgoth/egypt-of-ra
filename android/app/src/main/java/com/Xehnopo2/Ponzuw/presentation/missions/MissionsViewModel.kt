package com.Xehnopo2.Ponzuw.presentation.missions

import androidx.lifecycle.ViewModel
import com.Xehnopo2.Ponzuw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MissionsViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(MissionsUiState())
    val state: StateFlow<MissionsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update {
            it.copy(missions = progress.missions(), coins = progress.progress().coins)
        }
    }

    fun claim(index: Int) {
        progress.claimMission(index)
        refresh()
    }
}
