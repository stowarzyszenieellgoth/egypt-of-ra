package com.Xehnopo2.Ponzuw.presentation.gameover

import com.Xehnopo2.Ponzuw.domain.model.Mission

data class GameOverUiState(
    val bestScore: Int = 0,
    val coins: Int = 0,
    val relics: Int = 0,
    val totalRelics: Int = 0,
    val tracked: Mission? = null
)
