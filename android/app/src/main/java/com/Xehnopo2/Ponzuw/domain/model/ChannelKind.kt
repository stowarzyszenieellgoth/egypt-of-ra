package com.Xehnopo2.Ponzuw.domain.model

enum class ChannelKind(val baseOpenings: Set<Edge>, val rotatable: Boolean) {
    STRAIGHT(setOf(Edge.UP, Edge.DOWN), true),
    ELBOW(setOf(Edge.UP, Edge.RIGHT), true),
    TEE(setOf(Edge.LEFT, Edge.UP, Edge.RIGHT), true),
    CAP(setOf(Edge.UP), true),
    OBSIDIAN(emptySet(), false),
    ENTRY(setOf(Edge.UP), false),
    GATE(setOf(Edge.DOWN), false);

    fun openingsAt(rotation: Int): Set<Edge> =
        if (!rotatable) baseOpenings else baseOpenings.map { it.rotated(rotation) }.toSet()

    fun rotationFor(target: Set<Edge>): Int {
        if (!rotatable) return 0
        for (quarter in 0..3) {
            if (openingsAt(quarter) == target) return quarter
        }
        return 0
    }

    companion object {
        fun forOpenings(openings: Set<Edge>): ChannelKind = when (openings.size) {
            1 -> CAP
            3 -> TEE
            2 -> if (openings.first().opposite() == openings.last()) STRAIGHT else ELBOW
            else -> CAP
        }

        val FILLERS = listOf(STRAIGHT, ELBOW, TEE, CAP)
    }
}
