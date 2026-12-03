package com.Xehnopo2.Ponzuw.domain.model

enum class Seal(val spriteIndex: Int) {
    ANKH(1),
    SCARAB(2),
    EYE(3),
    FEATHER(4),
    SUN(5);

    fun matches(other: Seal): Boolean = this == other || this == EYE || other == EYE

    companion object {
        val CARVED = listOf(ANKH, SCARAB, FEATHER, SUN)
    }
}
