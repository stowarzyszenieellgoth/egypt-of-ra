package com.Xehnopo2.Ponzuw.presentation.missions

import com.Xehnopo2.Ponzuw.domain.model.Mission

data class MissionsUiState(
    val missions: List<Mission> = emptyList(),
    val coins: Int = 0
)
