package com.Xehnopo2.Ponzuw.domain.usecase

import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.domain.model.StageOutcome
import com.Xehnopo2.Ponzuw.domain.model.StageResult

class ScoreStageUseCase {

    operator fun invoke(
        stageIndex: Int,
        outcome: StageOutcome,
        chambersCharged: Int,
        blessingBonus: Int,
        blessings: Int,
        sealsLeft: Int,
        sealsTotal: Int,
        relicId: Int
    ): StageResult {
        val won = outcome == StageOutcome.GATE_OPENED
        var score = chambersCharged * GameConfig.POINTS_PER_CHAMBER + blessingBonus
        if (relicId >= 0) score += GameConfig.POINTS_RELIC
        if (won) score += sealsLeft * GameConfig.POINTS_PER_UNUSED_SEAL
        val ratio = if (sealsTotal <= 0) 0f else sealsLeft.toFloat() / sealsTotal
        val stars = when {
            !won -> 0
            ratio >= GameConfig.STARS_THREE_RATIO -> 3
            ratio >= GameConfig.STARS_TWO_RATIO -> 2
            else -> 1
        }
        val coins = if (won) score / 100 else 0
        return StageResult(
            stageIndex = stageIndex,
            outcome = outcome,
            score = score,
            chambersCharged = chambersCharged,
            blessings = blessings,
            sealsLeft = sealsLeft,
            stars = stars,
            coins = coins,
            relicId = relicId
        )
    }
}
