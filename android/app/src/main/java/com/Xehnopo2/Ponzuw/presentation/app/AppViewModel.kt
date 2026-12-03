package com.Xehnopo2.Ponzuw.presentation.app

import androidx.lifecycle.ViewModel
import com.Xehnopo2.Ponzuw.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val backStack = ArrayDeque<Screen>()

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    private val _gameEpoch = MutableStateFlow(0)
    val gameEpoch: StateFlow<Int> = _gameEpoch.asStateFlow()

    fun leaveSplash() {
        backStack.clear()
        _screen.value = Screen.Menu
        _canGoBack.value = false
    }

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current !is Screen.Splash) backStack.addLast(current)
        if (target is Screen.Game) _gameEpoch.value = _gameEpoch.value + 1
        _screen.value = target
        _canGoBack.value = backStack.isNotEmpty()
    }

    fun showResult(screen: Screen.GameOver) {
        _screen.value = screen
        _canGoBack.value = backStack.isNotEmpty()
    }

    fun replayStage() {
        _gameEpoch.value = _gameEpoch.value + 1
        _screen.value = Screen.Game
        _canGoBack.value = backStack.isNotEmpty()
    }

    fun back() {
        val previous = backStack.removeLastOrNull() ?: return
        _screen.value = previous
        _canGoBack.value = backStack.isNotEmpty()
    }

    fun toMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
        _canGoBack.value = false
    }
}
