package com.Xehnopo2.Ponzuw.domain.model

data class StageResult(
    val stageIndex: Int,
    val outcome: StageOutcome,
    val score: Int,
    val chambersCharged: Int,
    val blessings: Int,
    val sealsLeft: Int,
    val stars: Int,
    val coins: Int,
    val relicId: Int
) {
    val won: Boolean get() = outcome == StageOutcome.GATE_OPENED
    val relicRecovered: Boolean get() = relicId >= 0
}
