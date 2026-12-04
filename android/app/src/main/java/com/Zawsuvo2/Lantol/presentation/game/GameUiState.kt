package com.Zawsuvo2.Lantol.presentation.game

import com.Zawsuvo2.Lantol.core.config.GameConfig
import com.Zawsuvo2.Lantol.domain.model.Crate
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.model.OrderCard

enum class GamePhase {
    LOADING,
    PLAYING,
    PAUSED,
    FINISHED
}

data class StallSlot(
    val goods: Goods,
    val locked: Boolean
)

data class GameUiState(
    val stageIndex: Int = 1,
    val seed: Long = 0L,
    val stalls: List<StallSlot> = emptyList(),
    val belt: List<Crate> = emptyList(),
    val selectedCrateId: Int = -1,
    val cards: List<OrderCard> = emptyList(),
    val cardsFilled: Int = 0,
    val cardsTotal: Int = GameConfig.CARDS_PER_DAY,
    val combo: Int = 0,
    val bestCombo: Int = 0,
    val strikes: Int = 0,
    val score: Int = 0,
    val sortedToday: Int = 0,
    val lifetimeSorted: Int = 0,
    val coinsEarned: Int = 0,
    val dayMillisLeft: Long = 0L,
    val dayMillisTotal: Long = 1L,
    val cardMillisLeft: Long = 0L,
    val goldenMillisLeft: Long = 0L,
    val phase: GamePhase = GamePhase.LOADING,
    val dialogVisible: Boolean = false,
    val showTags: Boolean = false,
    val showHints: Boolean = true,
    val lookahead: Int = 3,
    val feedbackToken: Int = 0,
    val feedbackGoods: Goods? = null,
    val feedbackCorrect: Boolean = true,
    val feedbackGain: Int = 0,
    val expansionGoal: Int = GameConfig.EXPANSION_GOAL_1
) {
    val activeCard: OrderCard? get() = cards.firstOrNull()

    val visibleBelt: List<Crate> get() = belt.take(minOf(lookahead + 1, 4))

    val selectedCrate: Crate?
        get() = belt.firstOrNull { it.id == selectedCrateId } ?: belt.firstOrNull()

    val dayProgress: Float
        get() = (dayMillisLeft.toFloat() / dayMillisTotal.toFloat()).coerceIn(0f, 1f)

    val cardProgress: Float
        get() = (cardMillisLeft.toFloat() / GameConfig.ORDER_CARD_TIMEOUT_MS.toFloat())
            .coerceIn(0f, 1f)
}
