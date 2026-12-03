package com.Xehnopo2.Ponzuw.presentation.gameover

import androidx.lifecycle.ViewModel
import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameOverViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val data = progress.progress()
        val missions = progress.missions()
        _state.update {
            it.copy(
                bestScore = data.bestScore,
                coins = data.coins,
                relics = data.relics.size,
                totalRelics = GameConfig.RELIC_COUNT,
                tracked = missions.firstOrNull { mission -> !mission.claimed } ?: missions.firstOrNull()
            )
        }
    }

    fun replaySameStage(stageIndex: Int) {
        progress.selectStage(stageIndex)
    }
}
