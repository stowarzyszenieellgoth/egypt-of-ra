package com.Xehnopo2.Ponzuw.data.sample

import com.Xehnopo2.Ponzuw.domain.model.Mission
import com.Xehnopo2.Ponzuw.domain.model.MissionKind
import com.Xehnopo2.Ponzuw.domain.model.Seal

object SampleData {

    val relicSeals = listOf(
        Seal.SCARAB,
        Seal.FEATHER,
        Seal.EYE,
        Seal.SUN,
        Seal.ANKH,
        Seal.SCARAB,
        Seal.EYE,
        Seal.FEATHER,
        Seal.SUN,
        Seal.ANKH,
        Seal.EYE,
        Seal.SUN
    )

    val missionPool = listOf(
        Mission(MissionKind.CHARGE_CHAMBERS, 40, 0, 200, false),
        Mission(MissionKind.FLAWLESS_STAGE, 1, 0, 300, false),
        Mission(MissionKind.RECOVER_RELICS, 3, 0, 400, false),
        Mission(MissionKind.OPEN_GATES, 5, 0, 250, false),
        Mission(MissionKind.CHAIN_BLESSINGS, 6, 0, 350, false),
        Mission(MissionKind.SPARE_SEALS, 30, 0, 300, false),
        Mission(MissionKind.DEEP_STAGE, 6, 0, 450, false)
    )

    const val ACTIVE_MISSIONS = 3
}
