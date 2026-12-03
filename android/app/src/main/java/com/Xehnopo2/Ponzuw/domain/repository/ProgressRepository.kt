package com.Xehnopo2.Ponzuw.domain.repository

import com.Xehnopo2.Ponzuw.domain.model.Mission
import com.Xehnopo2.Ponzuw.domain.model.PlayerProgress
import com.Xehnopo2.Ponzuw.domain.model.StageResult

interface ProgressRepository {
    fun progress(): PlayerProgress
    fun missions(): List<Mission>
    fun lastResult(): StageResult?
    fun selectStage(stageIndex: Int)
    fun nextAttempt(stageIndex: Int): Int
    fun commitResult(result: StageResult)
    fun claimMission(index: Int): Boolean
    fun buyAttuneCharge(): Boolean
    fun wipe()
}
