package com.Xehnopo2.Ponzuw.domain.model

data class Chamber(
    val row: Int,
    val col: Int,
    val kind: ChannelKind,
    val seal: Seal,
    val rotation: Int,
    val isRelic: Boolean = false,
    val cracks: Int = 0
) {
    val openings: Set<Edge> get() = kind.openingsAt(rotation)
    val rotatable: Boolean get() = kind.rotatable
}
