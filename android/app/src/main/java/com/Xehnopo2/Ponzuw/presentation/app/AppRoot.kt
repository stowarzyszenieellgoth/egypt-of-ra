package com.Xehnopo2.Ponzuw.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Xehnopo2.Ponzuw.core.di.ServiceLocator
import com.Xehnopo2.Ponzuw.core.navigation.Screen
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.presentation.collection.CollectionPanel
import com.Xehnopo2.Ponzuw.presentation.game.GameScreen
import com.Xehnopo2.Ponzuw.presentation.gameover.GameOverScreen
import com.Xehnopo2.Ponzuw.presentation.levelmap.LevelMapPanel
import com.Xehnopo2.Ponzuw.presentation.menu.MenuScreen
import com.Xehnopo2.Ponzuw.presentation.missions.MissionsPanel
import com.Xehnopo2.Ponzuw.presentation.settings.SettingsPanel
import com.Xehnopo2.Ponzuw.presentation.splash.SplashScreen
import com.Xehnopo2.Ponzuw.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val canGoBack by appViewModel.canGoBack.collectAsStateWithLifecycle()
    val epoch by appViewModel.gameEpoch.collectAsStateWithLifecycle()

    BackHandler(enabled = canGoBack) {
        appViewModel.back()
    }

    Box(modifier = Modifier.fillMaxSize().background(Obsidian)) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (targetState is Screen.Game) {
                    (slideInVertically(tween(280)) { height -> height / 6 } + fadeIn(tween(280)))
                        .togetherWith(fadeOut(tween(200)))
                } else {
                    fadeIn(tween(320)) togetherWith fadeOut(tween(220))
                }
            },
            label = "screenHost",
            modifier = Modifier.fillMaxSize()
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashScreen(onFinished = appViewModel::leaveSplash)
                is Screen.Menu -> MenuScreen(
                    onPlay = { appViewModel.navigate(Screen.Game) },
                    onTutorial = { appViewModel.navigate(Screen.Tutorial) },
                    onLevels = { appViewModel.navigate(Screen.LevelMap) },
                    onCollection = { appViewModel.navigate(Screen.Collection) },
                    onMissions = { appViewModel.navigate(Screen.Missions) },
                    onSettings = { appViewModel.navigate(Screen.Settings) }
                )
                is Screen.Tutorial -> TutorialPanel(onDone = appViewModel::toMenu)
                is Screen.LevelMap -> LevelMapPanel(
                    onStage = { appViewModel.navigate(Screen.Game) },
                    onMenu = appViewModel::toMenu
                )
                is Screen.Collection -> CollectionPanel(onMenu = appViewModel::toMenu)
                is Screen.Missions -> MissionsPanel(onMenu = appViewModel::toMenu)
                is Screen.Settings -> SettingsPanel(onMenu = appViewModel::toMenu)
                is Screen.Game -> GameScreen(
                    epoch = epoch,
                    onFinished = { result -> appViewModel.showResult(Screen.GameOver(result)) },
                    onMenu = appViewModel::toMenu
                )
                is Screen.GameOver -> GameOverScreen(
                    result = current.result,
                    onPlayAgain = appViewModel::replayStage,
                    onLevels = { appViewModel.navigate(Screen.LevelMap) },
                    onMenu = appViewModel::toMenu
                )
            }
        }
    }
}
