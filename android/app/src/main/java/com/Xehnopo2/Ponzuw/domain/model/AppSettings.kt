package com.Xehnopo2.Ponzuw.domain.model

data class AppSettings(
    val clockwise: Boolean = true,
    val hintMarkers: Boolean = true,
    val reducedMotion: Boolean = false,
    val confirmActions: Boolean = false
)
