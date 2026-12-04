package com.Zawsuvo2.Lantol.presentation.levelmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawsuvo2.Lantol.core.config.GameConfig
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.model.Profile
import com.Zawsuvo2.Lantol.domain.model.Stages
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class StageNode(
    val index: Int,
    val stars: Int,
    val unlocked: Boolean,
    val current: Boolean,
    val goods: List<Goods>
)

data class LevelMapUiState(
    val stages: List<StageNode> = emptyList(),
    val totalStars: Int = 0,
    val maxStars: Int = GameConfig.TOTAL_STAGES * 3
)

class LevelMapViewModel(profiles: ProfileRepository) : ViewModel() {

    val state: StateFlow<LevelMapUiState> = profiles.profile
        .map { profile -> profile.toLevelMapState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = profiles.profile.value.toLevelMapState()
        )
}

private fun Profile.toLevelMapState(): LevelMapUiState {
    val current = highestUnlockedStage
    val nodes = (1..GameConfig.TOTAL_STAGES).map { index ->
        StageNode(
            index = index,
            stars = stars[index] ?: 0,
            unlocked = isStageUnlocked(index),
            current = index == current,
            goods = Goods.entries.take(Stages.of(index).categories)
        )
    }
    return LevelMapUiState(stages = nodes, totalStars = totalStars)
}
