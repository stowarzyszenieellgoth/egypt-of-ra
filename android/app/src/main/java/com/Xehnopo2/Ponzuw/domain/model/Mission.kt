package com.Xehnopo2.Ponzuw.domain.model

enum class MissionKind {
    CHARGE_CHAMBERS,
    FLAWLESS_STAGE,
    RECOVER_RELICS,
    OPEN_GATES,
    CHAIN_BLESSINGS,
    SPARE_SEALS,
    DEEP_STAGE
}

data class Mission(
    val kind: MissionKind,
    val target: Int,
    val progress: Int,
    val reward: Int,
    val claimed: Boolean
) {
    val complete: Boolean get() = progress >= target
    val fraction: Float get() = if (target <= 0) 0f else (progress.toFloat() / target).coerceIn(0f, 1f)
}
