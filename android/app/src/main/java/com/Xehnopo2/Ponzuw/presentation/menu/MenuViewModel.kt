package com.Xehnopo2.Ponzuw.presentation.menu

import androidx.lifecycle.ViewModel
import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val data = progress.progress()
        _state.update {
            it.copy(
                coins = data.coins,
                bestScore = data.bestScore,
                clearedStages = data.clearedStages,
                totalStages = GameConfig.STAGE_COUNT,
                relics = data.relics.size,
                started = data.bestScore > 0 || data.clearedStages > 0 || data.coins > 0
            )
        }
    }

    fun prepareCurrentStage() {
        val data = progress.progress()
        val target = if (data.currentStage < data.unlockedStages) data.currentStage else data.unlockedStages - 1
        progress.selectStage(target.coerceAtLeast(0))
    }
}
