package com.Zawsuvo2.Lantol.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawsuvo2.Lantol.domain.model.CollectibleTier
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.model.Profile
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CollectionCell(
    val goods: Goods,
    val tier: CollectibleTier,
    val owned: Boolean,
    val remaining: Int
)

data class CollectionUiState(
    val cells: List<CollectionCell> = emptyList(),
    val owned: Int = 0,
    val total: Int = 0,
    val coins: Int = 0,
    val nextGoods: Goods? = null,
    val nextPrice: Int? = null,
    val affordable: Boolean = false
) {
    val nothingOwned: Boolean get() = owned == 0
}

class CollectionViewModel(
    private val profiles: ProfileRepository
) : ViewModel() {

    val state: StateFlow<CollectionUiState> = profiles.profile
        .map { profile -> profile.toCollectionState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = profiles.profile.value.toCollectionState()
        )

    fun buyStall() {
        profiles.buyNextStall()
    }
}

private fun Profile.toCollectionState(): CollectionUiState {
    val cells = collectibles.map { collectible ->
        CollectionCell(
            goods = collectible.goods,
            tier = collectible.tier,
            owned = collectible.owned,
            remaining = collectible.remaining
        )
    }
    val price = nextStallPrice
    return CollectionUiState(
        cells = cells,
        owned = cells.count { it.owned },
        total = cells.size,
        coins = coins,
        nextGoods = nextStallGoods,
        nextPrice = price,
        affordable = price != null && coins >= price
    )
}
