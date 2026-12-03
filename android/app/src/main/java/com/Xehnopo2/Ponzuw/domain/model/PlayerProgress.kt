package com.Xehnopo2.Ponzuw.domain.model

data class PlayerProgress(
    val coins: Int,
    val bestScore: Int,
    val stars: List<Int>,
    val unlockedStages: Int,
    val relics: Set<Int>,
    val extraAttune: Int,
    val currentStage: Int,
    val chambersCharged: Int,
    val gatesOpened: Int,
    val flawlessStages: Int,
    val blessingChains: Int,
    val spareSeals: Int,
    val deepestStage: Int
) {
    val clearedStages: Int get() = stars.count { it > 0 }
}
