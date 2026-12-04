package com.Zawsuvo2.Lantol.domain.model

enum class DayOutcome {
    TAKINGS,
    MARKET_CLOSED,
    STALL_SHUT
}

data class DayResult(
    val stageIndex: Int,
    val outcome: DayOutcome,
    val stars: Int,
    val score: Int,
    val bestCombo: Int,
    val cardsFilled: Int,
    val cardsTotal: Int,
    val sortedToday: Int,
    val strikes: Int,
    val coinsEarned: Int,
    val seed: Long,
    val sortedByGoods: Map<Goods, Int>,
    val unlockedGoods: Goods? = null,
    val unlockedTier: CollectibleTier? = null
) {
    val won: Boolean get() = outcome == DayOutcome.TAKINGS
}
