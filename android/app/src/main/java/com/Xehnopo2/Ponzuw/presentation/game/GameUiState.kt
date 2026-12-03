package com.Xehnopo2.Ponzuw.presentation.game

import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.domain.model.AppSettings
import com.Xehnopo2.Ponzuw.domain.model.BoardState
import com.Xehnopo2.Ponzuw.domain.usecase.BlockedJunction

enum class GamePhase {
    IDLE,
    PLAYING,
    GATE_OPEN,
    ENDING
}

enum class BannerKind {
    NONE,
    BLESSING,
    SHIFT,
    GATE
}

data class GameUiState(
    val stageIndex: Int = 0,
    val board: BoardState? = null,
    val charged: Set<Int> = emptySet(),
    val blocked: Set<BlockedJunction> = emptySet(),
    val movesLeft: Int = 0,
    val movesTotal: Int = 0,
    val cracks: Int = 0,
    val attuneLeft: Int = 0,
    val sandLeftMs: Long = GameConfig.SAND_TIMER_MS,
    val movesToShift: Int = GameConfig.SHIFT_INTERVAL_MOVES,
    val selected: Int = -1,
    val shaken: Int = -1,
    val phase: GamePhase = GamePhase.IDLE,
    val banner: BannerKind = BannerKind.NONE,
    val bannerValue: Int = 0,
    val score: Int = 0,
    val blessings: Int = 0,
    val relicCharged: Boolean = false,
    val paused: Boolean = false,
    val confirmReset: Boolean = false,
    val settings: AppSettings = AppSettings()
) {
    val sandFraction: Float
        get() = (sandLeftMs.toFloat() / GameConfig.SAND_TIMER_MS).coerceIn(0f, 1f)

    val gateOpen: Boolean
        get() = phase == GamePhase.GATE_OPEN

    val interactive: Boolean
        get() = (phase == GamePhase.IDLE || phase == GamePhase.PLAYING) && !paused
}
