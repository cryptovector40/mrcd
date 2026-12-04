package com.Zawsuvo2.Lantol.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.model.Profile
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(profiles: ProfileRepository) : ViewModel() {

    val state: StateFlow<MenuUiState> = profiles.profile
        .map { profile -> profile.toMenuState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = profiles.profile.value.toMenuState()
        )
}

private fun Profile.toMenuState(): MenuUiState = MenuUiState(
    coins = coins,
    stageIndex = highestUnlockedStage,
    stallsOpen = unlockedStalls,
    stallsTotal = Goods.entries.size,
    collected = ownedCollectibles,
    collectedTotal = collectibles.size,
    activeMissions = missions.count { !it.claimed },
    bestScore = bestScore,
    totalStars = totalStars,
    tutorialSeen = tutorialSeen
)
