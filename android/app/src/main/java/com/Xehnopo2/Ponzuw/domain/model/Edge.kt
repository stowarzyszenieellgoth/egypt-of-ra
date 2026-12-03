package com.Xehnopo2.Ponzuw.domain.model

enum class Edge(val rowStep: Int, val colStep: Int) {
    UP(-1, 0),
    RIGHT(0, 1),
    DOWN(1, 0),
    LEFT(0, -1);

    fun opposite(): Edge = when (this) {
        UP -> DOWN
        RIGHT -> LEFT
        DOWN -> UP
        LEFT -> RIGHT
    }

    fun rotated(quarters: Int): Edge {
        val values = entries
        val index = ((ordinal + quarters) % values.size + values.size) % values.size
        return values[index]
    }
}
