package com.Xehnopo2.Ponzuw.presentation.settings

import androidx.lifecycle.ViewModel
import com.Xehnopo2.Ponzuw.domain.model.AppSettings
import com.Xehnopo2.Ponzuw.domain.repository.ProgressRepository
import com.Xehnopo2.Ponzuw.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val settings: SettingsRepository,
    private val progress: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(settings = settings.load(), wiped = false) }
    }

    fun setClockwise(value: Boolean) {
        mutate { current -> current.copy(clockwise = value) }
    }

    fun setHintMarkers(value: Boolean) {
        mutate { current -> current.copy(hintMarkers = value) }
    }

    fun setReducedMotion(value: Boolean) {
        mutate { current -> current.copy(reducedMotion = value) }
    }

    fun setConfirmActions(value: Boolean) {
        mutate { current -> current.copy(confirmActions = value) }
    }

    fun requestWipe() {
        if (_state.value.settings.confirmActions) {
            _state.update { it.copy(confirmWipe = true) }
        } else {
            wipe()
        }
    }

    fun dismissWipe() {
        _state.update { it.copy(confirmWipe = false) }
    }

    fun wipe() {
        progress.wipe()
        settings.save(AppSettings())
        _state.update { it.copy(settings = AppSettings(), confirmWipe = false, wiped = true) }
    }

    private fun mutate(change: (AppSettings) -> AppSettings) {
        val updated = change(_state.value.settings)
        settings.save(updated)
        _state.update { it.copy(settings = updated) }
    }
}
