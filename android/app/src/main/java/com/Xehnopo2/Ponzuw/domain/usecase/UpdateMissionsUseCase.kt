package com.Xehnopo2.Ponzuw.domain.usecase

import com.Xehnopo2.Ponzuw.domain.model.Mission
import com.Xehnopo2.Ponzuw.domain.model.MissionKind
import com.Xehnopo2.Ponzuw.domain.model.StageResult

class UpdateMissionsUseCase {

    operator fun invoke(missions: List<Mission>, result: StageResult): List<Mission> =
        missions.map { mission ->
            if (mission.claimed) return@map mission
            val gain = when (mission.kind) {
                MissionKind.CHARGE_CHAMBERS -> result.chambersCharged
                MissionKind.FLAWLESS_STAGE -> if (result.won && result.stars == 3) 1 else 0
                MissionKind.RECOVER_RELICS -> if (result.relicRecovered) 1 else 0
                MissionKind.OPEN_GATES -> if (result.won) 1 else 0
                MissionKind.CHAIN_BLESSINGS -> result.blessings
                MissionKind.SPARE_SEALS -> if (result.won) result.sealsLeft else 0
                MissionKind.DEEP_STAGE -> if (result.won) result.stageIndex + 1 else 0
            }
            if (gain <= 0) {
                mission
            } else if (mission.kind == MissionKind.DEEP_STAGE) {
                mission.copy(progress = maxOf(mission.progress, gain).coerceAtMost(mission.target))
            } else {
                mission.copy(progress = (mission.progress + gain).coerceAtMost(mission.target))
            }
        }
}
