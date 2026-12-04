package com.Zawsuvo2.Lantol.core.navigation

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val stageIndex: Int) : Screen
    data object GameOver : Screen
    data object Tutorial : Screen
    data object LevelMap : Screen
    data object Collection : Screen
    data object Missions : Screen
    data object Settings : Screen
}
