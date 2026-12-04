package com.Zawsuvo2.Lantol.presentation.app

import androidx.lifecycle.ViewModel
import com.Zawsuvo2.Lantol.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NavState(
    val current: Screen = Screen.Splash,
    val canGoBack: Boolean = false
)

class AppViewModel : ViewModel() {

    private val backStack = ArrayDeque<Screen>()

    private val _state = MutableStateFlow(NavState())
    val state: StateFlow<NavState> = _state.asStateFlow()

    fun openMenu() {
        if (_state.value.current !is Screen.Splash) return
        backStack.clear()
        publish(Screen.Menu)
    }

    fun open(target: Screen) {
        if (_state.value.current == target) return
        backStack.addLast(_state.value.current)
        publish(target)
    }

    fun openGame(stageIndex: Int) {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        publish(Screen.Game(stageIndex))
    }

    fun openResult() {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        publish(Screen.GameOver)
    }

    fun toMenu() {
        backStack.clear()
        publish(Screen.Menu)
    }

    fun back() {
        val previous = backStack.removeLastOrNull() ?: return
        publish(previous)
    }

    private fun publish(target: Screen) {
        _state.value = NavState(current = target, canGoBack = backStack.isNotEmpty())
    }
}
