package com.Xehnopo2.Ponzuw.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.domain.model.BoardState
import com.Xehnopo2.Ponzuw.domain.model.ChannelKind
import com.Xehnopo2.Ponzuw.domain.model.Seal
import com.Xehnopo2.Ponzuw.domain.model.StageOutcome
import com.Xehnopo2.Ponzuw.domain.model.StageResult
import com.Xehnopo2.Ponzuw.domain.repository.ProgressRepository
import com.Xehnopo2.Ponzuw.domain.repository.SettingsRepository
import com.Xehnopo2.Ponzuw.domain.usecase.ApplyShiftUseCase
import com.Xehnopo2.Ponzuw.domain.usecase.ComputeChargeUseCase
import com.Xehnopo2.Ponzuw.domain.usecase.GenerateStageUseCase
import com.Xehnopo2.Ponzuw.domain.usecase.ScoreStageUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val generateStage: GenerateStageUseCase,
    private val computeCharge: ComputeChargeUseCase,
    private val applyShift: ApplyShiftUseCase,
    private val scoreStage: ScoreStageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val finishedChannel = Channel<StageResult>(Channel.BUFFERED)
    val finished: Flow<StageResult> = finishedChannel.receiveAsFlow()

    private var sandJob: Job? = null
    private var bannerJob: Job? = null
    private var closingJob: Job? = null
    private var startBoard: BoardState? = null
    private var shiftRandom: Random = Random(1)
    private var blessingBonus = 0
    private var relicId = -1
    private var startedEpoch = -1

    fun beginStage(epoch: Int) {
        if (epoch == startedEpoch) return
        startedEpoch = epoch
        sandJob?.cancel()
        bannerJob?.cancel()
        closingJob?.cancel()
        val saved = progress.progress()
        val option = settings.load()
        val stageIndex = saved.currentStage
        val attempt = progress.nextAttempt(stageIndex)
        val board = generateStage(stageIndex, attempt)
        val charge = computeCharge(board)
        startBoard = board
        shiftRandom = Random(board.seed + attempt)
        blessingBonus = 0
        relicId = -1
        _state.value = GameUiState(
            stageIndex = stageIndex,
            board = board,
            charged = charge.charged,
            blocked = charge.blocked,
            movesLeft = GameConfig.moveSealsForStage(stageIndex),
            movesTotal = GameConfig.moveSealsForStage(stageIndex),
            cracks = 0,
            attuneLeft = GameConfig.ATTUNE_CHARGES_BASE + saved.extraAttune,
            sandLeftMs = GameConfig.SAND_TIMER_MS,
            movesToShift = GameConfig.SHIFT_INTERVAL_MOVES,
            phase = GamePhase.IDLE,
            score = charge.charged.size * GameConfig.POINTS_PER_CHAMBER,
            settings = option
        )
        startSandTimer()
    }

    fun pause() {
        sandJob?.cancel()
        sandJob = null
    }

    fun resumeTimer() {
        if (sandJob == null && _state.value.phase != GamePhase.ENDING) startSandTimer()
    }

    fun togglePause(paused: Boolean) {
        _state.update { it.copy(paused = paused) }
    }

    fun requestReset() {
        if (_state.value.settings.confirmActions) {
            _state.update { it.copy(confirmReset = true) }
        } else {
            resetStage()
        }
    }

    fun dismissReset() {
        _state.update { it.copy(confirmReset = false) }
    }

    fun resetStage() {
        val base = startBoard ?: return
        val charge = computeCharge(base)
        _state.update {
            it.copy(
                board = base,
                charged = charge.charged,
                blocked = charge.blocked,
                movesLeft = (it.movesLeft - 3).coerceAtLeast(0),
                selected = -1,
                confirmReset = false,
                phase = GamePhase.PLAYING,
                score = charge.charged.size * GameConfig.POINTS_PER_CHAMBER + blessingBonus
            )
        }
        if (_state.value.movesLeft <= 0) finish(StageOutcome.SAND_TOOK)
    }

    fun restartStage() {
        val epoch = startedEpoch
        startedEpoch = Int.MIN_VALUE
        beginStage(epoch)
    }

    fun onChamberTap(row: Int, col: Int) {
        val current = _state.value
        val board = current.board ?: return
        if (!current.interactive) return
        val index = row * board.cols + col
        val chamber = board.at(row, col)

        if (chamber.kind == ChannelKind.OBSIDIAN) {
            val cracks = current.cracks + 1
            _state.update {
                it.copy(cracks = cracks, shaken = index, phase = GamePhase.PLAYING, selected = index)
            }
            clearShake()
            if (cracks >= GameConfig.MAX_CRACKS) finish(StageOutcome.COLLAPSED)
            return
        }

        if (!chamber.rotatable) {
            _state.update { it.copy(selected = index, phase = GamePhase.PLAYING) }
            return
        }

        val step = if (current.settings.clockwise) 1 else 3
        var board2 = board.replace(chamber.copy(rotation = (chamber.rotation + step) % 4))
        val movesLeft = current.movesLeft - 1
        var movesToShift = current.movesToShift - 1
        var banner = BannerKind.NONE
        var bannerValue = 0

        if (movesToShift <= 0) {
            board2 = applyShift(board2, shiftRandom).board
            movesToShift = GameConfig.SHIFT_INTERVAL_MOVES
            banner = BannerKind.SHIFT
        }

        val charge = computeCharge(board2)
        val gained = charge.charged.size - current.charged.size
        if (gained >= GameConfig.BLESSING_MIN_CHAIN) {
            blessingBonus += GameConfig.POINTS_PER_BLESSING_STEP * (gained - 2)
            banner = BannerKind.BLESSING
            bannerValue = gained - 2
        }
        val relicIndex = board2.chambers.indexOfFirst { it.isRelic }
        val relicNow = relicIndex >= 0 && charge.charged.contains(relicIndex)
        if (relicNow) relicId = current.stageIndex

        _state.update {
            it.copy(
                board = board2,
                charged = charge.charged,
                blocked = charge.blocked,
                movesLeft = movesLeft,
                movesToShift = movesToShift,
                selected = index,
                phase = GamePhase.PLAYING,
                banner = banner,
                bannerValue = bannerValue,
                blessings = if (banner == BannerKind.BLESSING) it.blessings + 1 else it.blessings,
                relicCharged = it.relicCharged || relicNow,
                score = charge.charged.size * GameConfig.POINTS_PER_CHAMBER + blessingBonus
            )
        }
        if (banner != BannerKind.NONE) clearBanner()

        if (charge.gateOpen) {
            openGate()
        } else if (movesLeft <= 0) {
            finish(StageOutcome.SAND_TOOK)
        }
    }

    fun attune() {
        val current = _state.value
        val board = current.board ?: return
        if (!current.interactive || current.attuneLeft <= 0) return
        val index = current.selected
        if (index < 0 || index >= board.chambers.size) return
        val chamber = board.chambers[index]
        if (!chamber.rotatable || chamber.seal == Seal.EYE) return
        val updated = board.replace(chamber.copy(seal = Seal.EYE))
        val charge = computeCharge(updated)
        _state.update {
            it.copy(
                board = updated,
                charged = charge.charged,
                blocked = charge.blocked,
                attuneLeft = it.attuneLeft - 1,
                phase = GamePhase.PLAYING,
                score = charge.charged.size * GameConfig.POINTS_PER_CHAMBER + blessingBonus
            )
        }
        if (charge.gateOpen) openGate()
    }

    fun enterGate() {
        if (_state.value.phase != GamePhase.GATE_OPEN) return
        closingJob?.cancel()
        deliver(StageOutcome.GATE_OPENED)
    }

    private fun openGate() {
        sandJob?.cancel()
        sandJob = null
        _state.update { it.copy(phase = GamePhase.GATE_OPEN, banner = BannerKind.GATE) }
        closingJob?.cancel()
        closingJob = viewModelScope.launch {
            delay(GameConfig.GATE_AUTO_ADVANCE_MS)
            deliver(StageOutcome.GATE_OPENED)
        }
    }

    private fun finish(outcome: StageOutcome) {
        if (_state.value.phase == GamePhase.ENDING) return
        sandJob?.cancel()
        sandJob = null
        _state.update { it.copy(phase = GamePhase.ENDING) }
        closingJob?.cancel()
        closingJob = viewModelScope.launch {
            delay(GameConfig.FAIL_ADVANCE_MS)
            deliver(outcome)
        }
    }

    private fun deliver(outcome: StageOutcome) {
        val current = _state.value
        _state.update { it.copy(phase = GamePhase.ENDING) }
        val result = scoreStage(
            stageIndex = current.stageIndex,
            outcome = outcome,
            chambersCharged = current.charged.size,
            blessingBonus = blessingBonus,
            blessings = current.blessings,
            sealsLeft = current.movesLeft.coerceAtLeast(0),
            sealsTotal = current.movesTotal,
            relicId = if (current.relicCharged) relicId else -1
        )
        progress.commitResult(result)
        viewModelScope.launch { finishedChannel.send(result) }
    }

    private fun startSandTimer() {
        sandJob?.cancel()
        sandJob = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TICK_MS)
                val current = _state.value
                if (current.paused) continue
                if (current.phase == GamePhase.ENDING || current.phase == GamePhase.GATE_OPEN) continue
                val left = current.sandLeftMs - GameConfig.TICK_MS
                if (left <= 0L) {
                    _state.update { it.copy(sandLeftMs = 0L) }
                    finish(StageOutcome.SAND_TOOK)
                    return@launch
                }
                _state.update { it.copy(sandLeftMs = left) }
            }
        }
    }

    private fun clearBanner() {
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(GameConfig.BANNER_MS)
            _state.update { it.copy(banner = BannerKind.NONE, bannerValue = 0) }
        }
    }

    private fun clearShake() {
        viewModelScope.launch {
            delay(GameConfig.CRACK_SHAKE_MS)
            _state.update { it.copy(shaken = -1) }
        }
    }

    override fun onCleared() {
        sandJob?.cancel()
        bannerJob?.cancel()
        closingJob?.cancel()
        super.onCleared()
    }
}
