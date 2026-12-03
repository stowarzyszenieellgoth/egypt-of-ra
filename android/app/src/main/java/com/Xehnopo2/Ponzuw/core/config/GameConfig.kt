package com.Xehnopo2.Ponzuw.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L

    const val COLS = 5
    const val ROWS = 6

    const val STAGE_COUNT = 12
    const val RELIC_COUNT = 12

    const val SAND_TIMER_MS = 90_000L
    const val TICK_MS = 100L

    const val MAX_CRACKS = 3
    const val SHIFT_INTERVAL_MOVES = 6

    const val ATTUNE_CHARGES_BASE = 2
    const val ATTUNE_CHARGES_CAP = 5
    const val ATTUNE_PRICE = 150

    const val POINTS_PER_CHAMBER = 100
    const val POINTS_PER_BLESSING_STEP = 150
    const val POINTS_RELIC = 250
    const val POINTS_PER_UNUSED_SEAL = 40

    const val BLESSING_MIN_CHAIN = 3
    const val GATE_AUTO_ADVANCE_MS = 1800L
    const val FAIL_ADVANCE_MS = 900L
    const val CRACK_SHAKE_MS = 420L
    const val BANNER_MS = 900L

    const val STARS_THREE_RATIO = 0.6f
    const val STARS_TWO_RATIO = 0.3f

    const val MAX_GENERATION_ATTEMPTS = 20
    const val SEED_PRIME_STAGE = 7919L
    const val SEED_PRIME_ATTEMPT = 104_729L

    fun moveSealsForStage(stage: Int): Int = when {
        stage < 4 -> 24
        stage < 8 -> 21
        else -> 18
    }

    fun obsidianForStage(stage: Int): Int = when {
        stage < 4 -> 2
        stage < 8 -> 4
        else -> 6
    }
}
