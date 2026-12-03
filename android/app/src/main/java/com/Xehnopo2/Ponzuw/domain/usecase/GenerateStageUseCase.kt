package com.Xehnopo2.Ponzuw.domain.usecase

import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.domain.model.BoardState
import com.Xehnopo2.Ponzuw.domain.model.Chamber
import com.Xehnopo2.Ponzuw.domain.model.ChannelKind
import com.Xehnopo2.Ponzuw.domain.model.Edge
import com.Xehnopo2.Ponzuw.domain.model.Seal
import kotlin.random.Random

class GenerateStageUseCase(private val charge: ComputeChargeUseCase) {

    operator fun invoke(stageIndex: Int, attempt: Int): BoardState {
        val seed = stageIndex * GameConfig.SEED_PRIME_STAGE xor (attempt * GameConfig.SEED_PRIME_ATTEMPT)
        val random = Random(seed)
        var built: BoardState? = null
        var tries = 0
        while (built == null && tries < GameConfig.MAX_GENERATION_ATTEMPTS) {
            tries++
            built = attemptBuild(stageIndex, seed, random)
        }
        return built ?: fallback(seed)
    }

    private fun attemptBuild(stageIndex: Int, seed: Long, random: Random): BoardState? {
        val rows = GameConfig.ROWS
        val cols = GameConfig.COLS
        val entryCol = random.nextInt(cols)
        val gateCol = random.nextInt(cols)
        val interior = carve(rows, cols, entryCol, gateCol, random) ?: return null
        val path = ArrayList<Pair<Int, Int>>(interior.size + 2)
        path.add((rows - 1) to entryCol)
        path.addAll(interior)
        path.add(0 to gateCol)
        val onPath = path.toSet()
        val sealsOnPath = sealRun(path.size, random)
        val relicPosition = (1 + (path.size - 2) * (55 + random.nextInt(21)) / 100)
            .coerceIn(1, path.lastIndex - 1)
        val cells = ArrayList<Chamber>(rows * cols)
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                cells.add(
                    Chamber(
                        row = row,
                        col = col,
                        kind = ChannelKind.FILLERS[random.nextInt(ChannelKind.FILLERS.size)],
                        seal = Seal.entries[random.nextInt(Seal.entries.size)],
                        rotation = random.nextInt(4)
                    )
                )
            }
        }
        val solved = IntArray(rows * cols) { -1 }
        for (index in path.indices) {
            val row = path[index].first
            val col = path[index].second
            val required = requiredOpenings(path, index)
            val kind = when (index) {
                0 -> ChannelKind.ENTRY
                path.lastIndex -> ChannelKind.GATE
                else -> ChannelKind.forOpenings(required)
            }
            val rotation = kind.rotationFor(required)
            solved[row * cols + col] = rotation
            cells[row * cols + col] = Chamber(
                row = row,
                col = col,
                kind = kind,
                seal = sealsOnPath[index],
                rotation = rotation,
                isRelic = index == relicPosition
            )
        }
        val obsidianSlots = (0 until rows * cols)
            .filter { ((it / cols) to (it % cols)) !in onPath }
            .shuffled(random)
            .take(GameConfig.obsidianForStage(stageIndex))
        for (slot in obsidianSlots) {
            cells[slot] = cells[slot].copy(kind = ChannelKind.OBSIDIAN, rotation = 0)
        }

        var budget = GameConfig.moveSealsForStage(stageIndex) - 4
        var scrambled = 0
        var taps = 0
        val middle = (1 until path.lastIndex).shuffled(random)
        for (index in middle) {
            val row = path[index].first
            val col = path[index].second
            val slot = row * cols + col
            val target = solved[slot]
            if (budget >= 3) {
                val rotation = (target + 1 + random.nextInt(3)) % 4
                cells[slot] = cells[slot].copy(rotation = rotation)
                val cost = worstCost(rotation, target)
                budget -= cost
                taps += cost
                scrambled++
            } else {
                cells[slot] = cells[slot].copy(rotation = target)
            }
        }
        if (scrambled < 2) return null

        var board = BoardState(rows, cols, cells, entryCol, gateCol, seed, taps)
        if (charge(board).gateOpen) {
            val row = path[path.lastIndex - 1].first
            val col = path[path.lastIndex - 1].second
            board = board.replace(closeUpward(board.at(row, col)))
            if (charge(board).gateOpen) return null
            board = board.copy(solutionTaps = taps + 1)
        }
        return board
    }

    private fun closeUpward(chamber: Chamber): Chamber {
        for (quarter in 1..3) {
            val rotation = (chamber.rotation + quarter) % 4
            if (!chamber.kind.openingsAt(rotation).contains(Edge.UP)) {
                return chamber.copy(rotation = rotation)
            }
        }
        return chamber
    }

    private fun worstCost(rotation: Int, target: Int): Int {
        val delta = ((target - rotation) % 4 + 4) % 4
        return if (delta == 0) 0 else maxOf(delta, 4 - delta)
    }

    private fun requiredOpenings(path: List<Pair<Int, Int>>, index: Int): Set<Edge> {
        val openings = linkedSetOf<Edge>()
        if (index > 0) openings.add(direction(path[index], path[index - 1]))
        if (index < path.lastIndex) openings.add(direction(path[index], path[index + 1]))
        return openings
    }

    private fun direction(from: Pair<Int, Int>, to: Pair<Int, Int>): Edge {
        val rowStep = to.first - from.first
        val colStep = to.second - from.second
        return Edge.entries.first { it.rowStep == rowStep && it.colStep == colStep }
    }

    private fun sealRun(length: Int, random: Random): List<Seal> {
        val seals = ArrayList<Seal>(length + 4)
        seals.add(Seal.EYE)
        while (seals.size < length) {
            val chosen = Seal.CARVED[random.nextInt(Seal.CARVED.size)]
            val run = 2 + random.nextInt(3)
            var step = 0
            while (step < run && seals.size < length) {
                seals.add(chosen)
                step++
            }
            if (seals.size < length) seals.add(Seal.EYE)
        }
        val trimmed = seals.take(length).toMutableList()
        trimmed[length - 1] = Seal.EYE
        return trimmed
    }

    private fun carve(
        rows: Int,
        cols: Int,
        entryCol: Int,
        gateCol: Int,
        random: Random
    ): List<Pair<Int, Int>>? {
        val visited = HashSet<Pair<Int, Int>>()
        val trail = ArrayList<Pair<Int, Int>>()
        val reached = walk((rows - 2) to entryCol, 1 to gateCol, rows, cols, visited, trail, random)
        return if (reached && trail.size >= 3) trail else null
    }

    private fun walk(
        cell: Pair<Int, Int>,
        goal: Pair<Int, Int>,
        rows: Int,
        cols: Int,
        visited: MutableSet<Pair<Int, Int>>,
        trail: MutableList<Pair<Int, Int>>,
        random: Random
    ): Boolean {
        visited.add(cell)
        trail.add(cell)
        if (cell == goal) return true
        for (edge in Edge.entries.shuffled(random)) {
            val next = (cell.first + edge.rowStep) to (cell.second + edge.colStep)
            if (next.first < 1 || next.first > rows - 2) continue
            if (next.second < 0 || next.second >= cols) continue
            if (next in visited) continue
            if (walk(next, goal, rows, cols, visited, trail, random)) return true
        }
        trail.removeAt(trail.lastIndex)
        return false
    }

    private fun fallback(seed: Long): BoardState {
        val rows = GameConfig.ROWS
        val cols = GameConfig.COLS
        val column = cols / 2
        val cells = ArrayList<Chamber>(rows * cols)
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val kind = when {
                    row == rows - 1 && col == column -> ChannelKind.ENTRY
                    row == 0 && col == column -> ChannelKind.GATE
                    col == column -> ChannelKind.STRAIGHT
                    else -> ChannelKind.CAP
                }
                val rotation = when {
                    col != column -> 2
                    row == 2 || row == 3 -> 1
                    else -> 0
                }
                cells.add(
                    Chamber(
                        row = row,
                        col = col,
                        kind = kind,
                        seal = Seal.EYE,
                        rotation = rotation,
                        isRelic = col == column && row == 3
                    )
                )
            }
        }
        return BoardState(rows, cols, cells, column, column, seed, 4)
    }
}
