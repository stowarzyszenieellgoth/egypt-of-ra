package com.Xehnopo2.Ponzuw.presentation.levelmap

import androidx.lifecycle.ViewModel
import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LevelMapViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(LevelMapUiState())
    val state: StateFlow<LevelMapUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val data = progress.progress()
        _state.update {
            it.copy(
                stars = data.stars,
                unlocked = data.unlockedStages,
                coins = data.coins,
                attuneCharges = GameConfig.ATTUNE_CHARGES_BASE + data.extraAttune,
                attuneCap = GameConfig.ATTUNE_CHARGES_CAP,
                price = GameConfig.ATTUNE_PRICE
            )
        }
    }

    fun selectStage(index: Int) {
        progress.selectStage(index)
    }

    fun buyAttune() {
        progress.buyAttuneCharge()
        refresh()
    }
}
