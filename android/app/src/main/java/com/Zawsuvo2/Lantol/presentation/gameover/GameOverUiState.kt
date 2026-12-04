package com.Zawsuvo2.Lantol.presentation.gameover

import com.Zawsuvo2.Lantol.core.config.GameConfig
import com.Zawsuvo2.Lantol.domain.model.CollectibleTier
import com.Zawsuvo2.Lantol.domain.model.DayOutcome
import com.Zawsuvo2.Lantol.domain.model.Goods

data class GameOverUiState(
    val hasResult: Boolean = false,
    val stageIndex: Int = 1,
    val outcome: DayOutcome = DayOutcome.MARKET_CLOSED,
    val stars: Int = 0,
    val score: Int = 0,
    val bestCombo: Int = 0,
    val cardsFilled: Int = 0,
    val cardsTotal: Int = GameConfig.CARDS_PER_DAY,
    val sortedToday: Int = 0,
    val coinsEarned: Int = 0,
    val seed: Long = 0L,
    val unlockedGoods: Goods? = null,
    val unlockedTier: CollectibleTier? = null,
    val coins: Int = GameConfig.STARTING_COINS,
    val sortedByGoods: Map<Goods, Int> = emptyMap()
) {
    val won: Boolean get() = outcome == DayOutcome.TAKINGS
}
