package com.Xehnopo2.Ponzuw.presentation.tutorial

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

const val TUTORIAL_STEPS = 4

class TutorialViewModel : ViewModel() {

    private val _step = MutableStateFlow(0)
    val step: StateFlow<Int> = _step.asStateFlow()

    fun next() {
        if (_step.value < TUTORIAL_STEPS - 1) _step.value = _step.value + 1
    }

    fun previous() {
        if (_step.value > 0) _step.value = _step.value - 1
    }

    fun reset() {
        _step.value = 0
    }
}
