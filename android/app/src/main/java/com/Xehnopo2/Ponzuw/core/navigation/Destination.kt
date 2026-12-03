package com.Xehnopo2.Ponzuw.core.navigation

import com.Xehnopo2.Ponzuw.domain.model.StageResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data object Tutorial : Screen
    data object LevelMap : Screen
    data object Game : Screen
    data object Collection : Screen
    data object Missions : Screen
    data object Settings : Screen
    data class GameOver(val result: StageResult) : Screen
}
