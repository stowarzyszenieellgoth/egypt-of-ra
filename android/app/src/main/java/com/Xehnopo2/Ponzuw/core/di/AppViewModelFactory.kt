package com.Xehnopo2.Ponzuw.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Xehnopo2.Ponzuw.presentation.app.AppViewModel
import com.Xehnopo2.Ponzuw.presentation.collection.CollectionViewModel
import com.Xehnopo2.Ponzuw.presentation.game.GameViewModel
import com.Xehnopo2.Ponzuw.presentation.gameover.GameOverViewModel
import com.Xehnopo2.Ponzuw.presentation.levelmap.LevelMapViewModel
import com.Xehnopo2.Ponzuw.presentation.menu.MenuViewModel
import com.Xehnopo2.Ponzuw.presentation.missions.MissionsViewModel
import com.Xehnopo2.Ponzuw.presentation.settings.SettingsViewModel
import com.Xehnopo2.Ponzuw.presentation.splash.SplashViewModel
import com.Xehnopo2.Ponzuw.presentation.tutorial.TutorialViewModel

class AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val progress = ServiceLocator.progressRepository()
        val settings = ServiceLocator.settingsRepository()
        return when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(TutorialViewModel::class.java) -> TutorialViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(progress)
            modelClass.isAssignableFrom(LevelMapViewModel::class.java) -> LevelMapViewModel(progress)
            modelClass.isAssignableFrom(CollectionViewModel::class.java) -> CollectionViewModel(progress)
            modelClass.isAssignableFrom(MissionsViewModel::class.java) -> MissionsViewModel(progress)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel(progress)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(settings, progress)
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                progress = progress,
                settings = settings,
                generateStage = ServiceLocator.generateStage,
                computeCharge = ServiceLocator.computeCharge,
                applyShift = ServiceLocator.applyShift,
                scoreStage = ServiceLocator.scoreStage
            )
            else -> throw IllegalArgumentException(modelClass.name)
        } as T
    }
}
