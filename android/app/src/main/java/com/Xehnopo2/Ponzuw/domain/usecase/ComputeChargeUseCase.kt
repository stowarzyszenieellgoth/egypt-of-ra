package com.Xehnopo2.Ponzuw.domain.usecase

import com.Xehnopo2.Ponzuw.domain.model.BoardState
import com.Xehnopo2.Ponzuw.domain.model.Edge

data class BlockedJunction(val row: Int, val col: Int, val edge: Edge)

data class ChargeResult(
    val charged: Set<Int>,
    val blocked: Set<BlockedJunction>,
    val gateOpen: Boolean
)

class ComputeChargeUseCase {

    operator fun invoke(board: BoardState): ChargeResult {
        val charged = linkedSetOf<Int>()
        val blocked = linkedSetOf<BlockedJunction>()
        val queue = ArrayDeque<Int>()
        val start = board.entryIndex
        charged.add(start)
        queue.add(start)
        while (queue.isNotEmpty()) {
            val index = queue.removeFirst()
            val chamber = board.chambers[index]
            for (edge in chamber.openings) {
                val row = chamber.row + edge.rowStep
                val col = chamber.col + edge.colStep
                if (!board.inside(row, col)) continue
                val neighbour = board.at(row, col)
                val neighbourIndex = row * board.cols + col
                if (!neighbour.openings.contains(edge.opposite())) continue
                if (!chamber.seal.matches(neighbour.seal)) {
                    blocked.add(BlockedJunction(chamber.row, chamber.col, edge))
                    continue
                }
                if (charged.add(neighbourIndex)) queue.add(neighbourIndex)
            }
        }
        return ChargeResult(charged, blocked, charged.contains(board.gateIndex))
    }
}
