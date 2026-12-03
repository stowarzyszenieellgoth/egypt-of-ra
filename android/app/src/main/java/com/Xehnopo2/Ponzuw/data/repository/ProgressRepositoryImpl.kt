package com.Xehnopo2.Ponzuw.data.repository

import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.data.local.PreferencesStore
import com.Xehnopo2.Ponzuw.data.sample.SampleData
import com.Xehnopo2.Ponzuw.domain.model.Mission
import com.Xehnopo2.Ponzuw.domain.model.MissionKind
import com.Xehnopo2.Ponzuw.domain.model.PlayerProgress
import com.Xehnopo2.Ponzuw.domain.model.StageOutcome
import com.Xehnopo2.Ponzuw.domain.model.StageResult
import com.Xehnopo2.Ponzuw.domain.repository.ProgressRepository
import com.Xehnopo2.Ponzuw.domain.usecase.UpdateMissionsUseCase

private const val KEY_COINS = "coins"
private const val KEY_BEST = "best_score"
private const val KEY_STARS = "stars"
private const val KEY_UNLOCKED = "unlocked"
private const val KEY_RELICS = "relics"
private const val KEY_EXTRA_ATTUNE = "extra_attune"
private const val KEY_CURRENT = "current_stage"
private const val KEY_ATTEMPT = "attempt_"
private const val KEY_CHARGED = "total_charged"
private const val KEY_GATES = "total_gates"
private const val KEY_FLAWLESS = "total_flawless"
private const val KEY_BLESSINGS = "total_blessings"
private const val KEY_SPARE = "total_spare"
private const val KEY_DEEPEST = "deepest_stage"
private const val KEY_MISSIONS = "missions"
private const val KEY_LAST_RESULT = "last_result"

class ProgressRepositoryImpl(
    private val store: PreferencesStore,
    private val updateMissions: UpdateMissionsUseCase
) : ProgressRepository {

    override fun progress(): PlayerProgress = PlayerProgress(
        coins = store.int(KEY_COINS, 0),
        bestScore = store.int(KEY_BEST, 0),
        stars = decodeStars(),
        unlockedStages = store.int(KEY_UNLOCKED, 1).coerceIn(1, GameConfig.STAGE_COUNT),
        relics = decodeRelics(),
        extraAttune = store.int(KEY_EXTRA_ATTUNE, 0),
        currentStage = store.int(KEY_CURRENT, 0).coerceIn(0, GameConfig.STAGE_COUNT - 1),
        chambersCharged = store.int(KEY_CHARGED, 0),
        gatesOpened = store.int(KEY_GATES, 0),
        flawlessStages = store.int(KEY_FLAWLESS, 0),
        blessingChains = store.int(KEY_BLESSINGS, 0),
        spareSeals = store.int(KEY_SPARE, 0),
        deepestStage = store.int(KEY_DEEPEST, 0)
    )

    override fun missions(): List<Mission> {
        val raw = store.text(KEY_MISSIONS, "")
        if (raw.isBlank()) {
            val fresh = SampleData.missionPool.take(SampleData.ACTIVE_MISSIONS)
            store.putText(KEY_MISSIONS, encodeMissions(fresh))
            return fresh
        }
        return decodeMissions(raw)
    }

    override fun lastResult(): StageResult? {
        val raw = store.text(KEY_LAST_RESULT, "")
        if (raw.isBlank()) return null
        val parts = raw.split('|')
        if (parts.size < 9) return null
        return StageResult(
            stageIndex = parts[0].toIntOrNull() ?: 0,
            outcome = StageOutcome.entries.getOrElse(parts[1].toIntOrNull() ?: 0) { StageOutcome.SAND_TOOK },
            score = parts[2].toIntOrNull() ?: 0,
            chambersCharged = parts[3].toIntOrNull() ?: 0,
            blessings = parts[4].toIntOrNull() ?: 0,
            sealsLeft = parts[5].toIntOrNull() ?: 0,
            stars = parts[6].toIntOrNull() ?: 0,
            coins = parts[7].toIntOrNull() ?: 0,
            relicId = parts[8].toIntOrNull() ?: -1
        )
    }

    override fun selectStage(stageIndex: Int) {
        store.putInt(KEY_CURRENT, stageIndex.coerceIn(0, GameConfig.STAGE_COUNT - 1))
    }

    override fun nextAttempt(stageIndex: Int): Int {
        val key = KEY_ATTEMPT + stageIndex
        val next = store.int(key, 0) + 1
        store.putInt(key, next)
        return next
    }

    override fun commitResult(result: StageResult) {
        store.putText(KEY_LAST_RESULT, encodeResult(result))
        store.putInt(KEY_CHARGED, store.int(KEY_CHARGED, 0) + result.chambersCharged)
        store.putInt(KEY_BLESSINGS, store.int(KEY_BLESSINGS, 0) + result.blessings)
        if (result.score > store.int(KEY_BEST, 0)) store.putInt(KEY_BEST, result.score)
        if (result.relicId >= 0) {
            val relics = decodeRelics().toMutableSet()
            relics.add(result.relicId)
            store.putText(KEY_RELICS, relics.sorted().joinToString(","))
        }
        if (result.won) {
            store.putInt(KEY_COINS, store.int(KEY_COINS, 0) + result.coins)
            store.putInt(KEY_GATES, store.int(KEY_GATES, 0) + 1)
            store.putInt(KEY_SPARE, store.int(KEY_SPARE, 0) + result.sealsLeft)
            if (result.stars == 3) store.putInt(KEY_FLAWLESS, store.int(KEY_FLAWLESS, 0) + 1)
            if (result.stageIndex + 1 > store.int(KEY_DEEPEST, 0)) {
                store.putInt(KEY_DEEPEST, result.stageIndex + 1)
            }
            val stars = decodeStars().toMutableList()
            if (result.stars > stars[result.stageIndex]) stars[result.stageIndex] = result.stars
            store.putText(KEY_STARS, stars.joinToString(","))
            val unlocked = store.int(KEY_UNLOCKED, 1)
            if (result.stageIndex + 2 > unlocked) {
                store.putInt(KEY_UNLOCKED, (result.stageIndex + 2).coerceAtMost(GameConfig.STAGE_COUNT))
            }
        }
        store.putText(KEY_MISSIONS, encodeMissions(updateMissions(missions(), result)))
    }

    override fun claimMission(index: Int): Boolean {
        val current = missions().toMutableList()
        val mission = current.getOrNull(index) ?: return false
        if (!mission.complete || mission.claimed) return false
        current[index] = mission.copy(claimed = true)
        store.putInt(KEY_COINS, store.int(KEY_COINS, 0) + mission.reward)
        val refreshed = if (current.all { it.claimed }) drawFreshMissions(current) else current
        store.putText(KEY_MISSIONS, encodeMissions(refreshed))
        return true
    }

    override fun buyAttuneCharge(): Boolean {
        val extra = store.int(KEY_EXTRA_ATTUNE, 0)
        if (GameConfig.ATTUNE_CHARGES_BASE + extra >= GameConfig.ATTUNE_CHARGES_CAP) return false
        val coins = store.int(KEY_COINS, 0)
        if (coins < GameConfig.ATTUNE_PRICE) return false
        store.putInt(KEY_COINS, coins - GameConfig.ATTUNE_PRICE)
        store.putInt(KEY_EXTRA_ATTUNE, extra + 1)
        return true
    }

    override fun wipe() {
        store.clearAll()
    }

    private fun drawFreshMissions(claimed: List<Mission>): List<Mission> {
        val used = claimed.map { it.kind }.toSet()
        val next = SampleData.missionPool.filter { it.kind !in used }
        val filled = if (next.size >= SampleData.ACTIVE_MISSIONS) next else SampleData.missionPool
        return filled.shuffled().take(SampleData.ACTIVE_MISSIONS)
    }

    private fun decodeStars(): List<Int> {
        val raw = store.text(KEY_STARS, "")
        val parsed = raw.split(',').mapNotNull { it.trim().toIntOrNull() }
        return List(GameConfig.STAGE_COUNT) { parsed.getOrElse(it) { 0 } }
    }

    private fun decodeRelics(): Set<Int> =
        store.text(KEY_RELICS, "").split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()

    private fun encodeResult(result: StageResult): String = listOf(
        result.stageIndex,
        result.outcome.ordinal,
        result.score,
        result.chambersCharged,
        result.blessings,
        result.sealsLeft,
        result.stars,
        result.coins,
        result.relicId
    ).joinToString("|")

    private fun encodeMissions(missions: List<Mission>): String = missions.joinToString(";") {
        listOf(it.kind.ordinal, it.target, it.progress, it.reward, if (it.claimed) 1 else 0)
            .joinToString(":")
    }

    private fun decodeMissions(raw: String): List<Mission> = raw.split(';')
        .mapNotNull { chunk ->
            val parts = chunk.split(':')
            if (parts.size < 5) return@mapNotNull null
            val kind = MissionKind.entries.getOrNull(parts[0].toIntOrNull() ?: -1) ?: return@mapNotNull null
            Mission(
                kind = kind,
                target = parts[1].toIntOrNull() ?: 1,
                progress = parts[2].toIntOrNull() ?: 0,
                reward = parts[3].toIntOrNull() ?: 0,
                claimed = parts[4] == "1"
            )
        }
        .ifEmpty { SampleData.missionPool.take(SampleData.ACTIVE_MISSIONS) }
}
