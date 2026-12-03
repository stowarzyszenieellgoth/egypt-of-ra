package com.Xehnopo2.Ponzuw.presentation.menu

data class MenuUiState(
    val coins: Int = 0,
    val bestScore: Int = 0,
    val clearedStages: Int = 0,
    val totalStages: Int = 0,
    val relics: Int = 0,
    val started: Boolean = false
)
