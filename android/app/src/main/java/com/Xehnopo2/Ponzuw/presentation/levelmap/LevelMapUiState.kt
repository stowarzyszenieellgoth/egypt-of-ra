package com.Xehnopo2.Ponzuw.presentation.levelmap

data class LevelMapUiState(
    val stars: List<Int> = emptyList(),
    val unlocked: Int = 1,
    val coins: Int = 0,
    val attuneCharges: Int = 0,
    val attuneCap: Int = 0,
    val price: Int = 0
) {
    val canBuy: Boolean get() = coins >= price && attuneCharges < attuneCap
}
