package com.Zawsuvo2.Lantol.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawsuvo2.Lantol.domain.model.Profile
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class GameOverViewModel(profiles: ProfileRepository) : ViewModel() {

    val state: StateFlow<GameOverUiState> = profiles.profile
        .map { profile -> profile.toGameOverState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = profiles.profile.value.toGameOverState()
        )
}

private fun Profile.toGameOverState(): GameOverUiState {
    val result = lastResult ?: return GameOverUiState(coins = coins)
    return GameOverUiState(
        hasResult = true,
        stageIndex = result.stageIndex,
        outcome = result.outcome,
        stars = result.stars,
        score = result.score,
        bestCombo = result.bestCombo,
        cardsFilled = result.cardsFilled,
        cardsTotal = result.cardsTotal,
        sortedToday = result.sortedToday,
        coinsEarned = result.coinsEarned,
        seed = result.seed,
        unlockedGoods = result.unlockedGoods,
        unlockedTier = result.unlockedTier,
        coins = coins,
        sortedByGoods = result.sortedByGoods
    )
}
