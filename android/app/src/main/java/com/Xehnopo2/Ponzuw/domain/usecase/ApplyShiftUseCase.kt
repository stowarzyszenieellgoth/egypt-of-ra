package com.Xehnopo2.Ponzuw.domain.usecase

import com.Xehnopo2.Ponzuw.domain.model.BoardState
import com.Xehnopo2.Ponzuw.domain.model.Chamber
import kotlin.random.Random

data class ShiftOutcome(val board: BoardState, val horizontal: Boolean, val line: Int)

class ApplyShiftUseCase {

    operator fun invoke(board: BoardState, random: Random): ShiftOutcome {
        val horizontal = random.nextBoolean()
        val cells = board.chambers.toMutableList()
        return if (horizontal) {
            val row = 1 + random.nextInt(board.rows - 2)
            val shifted = (0 until board.cols).map { col ->
                val source = board.at(row, (col - 1 + board.cols) % board.cols)
                source.copy(row = row, col = col)
            }
            shifted.forEach { cells[row * board.cols + it.col] = it }
            ShiftOutcome(board.copy(chambers = cells), true, row)
        } else {
            val col = random.nextInt(board.cols)
            val span = (1 until board.rows - 1).toList()
            val moved = mutableListOf<Chamber>()
            for (position in span.indices) {
                val target = span[position]
                val sourceRow = span[(position - 1 + span.size) % span.size]
                moved.add(board.at(sourceRow, col).copy(row = target, col = col))
            }
            moved.forEach { cells[it.row * board.cols + col] = it }
            ShiftOutcome(board.copy(chambers = cells), false, col)
        }
    }
}
