package com.Xehnopo2.Ponzuw.presentation.collection

import com.Xehnopo2.Ponzuw.domain.model.Relic

data class CollectionUiState(
    val relics: List<Relic> = emptyList(),
    val unlockedCount: Int = 0,
    val total: Int = 0
)
