package com.Xehnopo2.Ponzuw.presentation.collection

import androidx.lifecycle.ViewModel
import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.data.sample.SampleData
import com.Xehnopo2.Ponzuw.domain.model.Relic
import com.Xehnopo2.Ponzuw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CollectionViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(CollectionUiState())
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val owned = progress.progress().relics
        val relics = List(GameConfig.RELIC_COUNT) { index ->
            Relic(
                id = index,
                stageIndex = index,
                seal = SampleData.relicSeals[index % SampleData.relicSeals.size],
                unlocked = owned.contains(index)
            )
        }
        _state.update {
            it.copy(
                relics = relics,
                unlockedCount = relics.count { relic -> relic.unlocked },
                total = GameConfig.RELIC_COUNT
            )
        }
    }
}
