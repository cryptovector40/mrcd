package com.Zawsuvo2.Lantol.presentation.missions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawsuvo2.Lantol.domain.model.Mission
import com.Zawsuvo2.Lantol.domain.model.Profile
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MissionsUiState(
    val missions: List<Mission> = emptyList(),
    val coins: Int = 0
) {
    val activeCount: Int get() = missions.count { !it.claimed }
    val allClaimed: Boolean get() = missions.isNotEmpty() && missions.all { it.claimed }
}

class MissionsViewModel(
    private val profiles: ProfileRepository
) : ViewModel() {

    val state: StateFlow<MissionsUiState> = profiles.profile
        .map { profile -> profile.toMissionsState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = profiles.profile.value.toMissionsState()
        )

    fun claim(index: Int) {
        profiles.claimMission(index)
    }
}

private fun Profile.toMissionsState(): MissionsUiState =
    MissionsUiState(missions = missions, coins = coins)
