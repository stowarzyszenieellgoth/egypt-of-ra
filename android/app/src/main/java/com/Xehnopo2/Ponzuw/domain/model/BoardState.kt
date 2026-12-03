package com.Xehnopo2.Ponzuw.domain.model

data class BoardState(
    val rows: Int,
    val cols: Int,
    val chambers: List<Chamber>,
    val entryCol: Int,
    val gateCol: Int,
    val seed: Long,
    val solutionTaps: Int
) {
    fun at(row: Int, col: Int): Chamber = chambers[row * cols + col]

    fun inside(row: Int, col: Int): Boolean = row in 0 until rows && col in 0 until cols

    fun replace(chamber: Chamber): BoardState {
        val updated = chambers.toMutableList()
        updated[chamber.row * cols + chamber.col] = chamber
        return copy(chambers = updated)
    }

    val entryIndex: Int get() = (rows - 1) * cols + entryCol
    val gateIndex: Int get() = gateCol
}
