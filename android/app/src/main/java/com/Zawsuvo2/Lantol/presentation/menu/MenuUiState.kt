package com.Zawsuvo2.Lantol.presentation.menu

import com.Zawsuvo2.Lantol.core.config.GameConfig

data class MenuUiState(
    val coins: Int = GameConfig.STARTING_COINS,
    val stageIndex: Int = 1,
    val stallsOpen: Int = 3,
    val stallsTotal: Int = 5,
    val collected: Int = 0,
    val collectedTotal: Int = 15,
    val activeMissions: Int = 0,
    val bestScore: Int = 0,
    val totalStars: Int = 0,
    val tutorialSeen: Boolean = false
)
