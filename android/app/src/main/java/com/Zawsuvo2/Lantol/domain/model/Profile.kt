package com.Zawsuvo2.Lantol.domain.model

import com.Zawsuvo2.Lantol.core.config.GameConfig

data class Profile(
    val coins: Int = GameConfig.STARTING_COINS,
    val stars: Map<Int, Int> = emptyMap(),
    val unlockedStalls: Int = 3,
    val sortedByGoods: Map<Goods, Int> = emptyMap(),
    val lifetimeSorted: Int = 0,
    val bestScore: Int = 0,
    val bestCombo: Int = 0,
    val missions: List<Mission> = emptyList(),
    val tutorialSeen: Boolean = false,
    val lastResult: DayResult? = null
) {
    val totalStars: Int get() = stars.values.sum()

    val highestUnlockedStage: Int
        get() {
            var stage = 1
            while (stage < GameConfig.TOTAL_STAGES && (stars[stage] ?: 0) >= 1) {
                stage += 1
            }
            return stage
        }

    fun isStageUnlocked(index: Int): Boolean =
        index <= 1 || (stars[index - 1] ?: 0) >= 1

    fun sortedOf(goods: Goods): Int = sortedByGoods[goods] ?: 0

    val collectibles: List<Collectible>
        get() = Goods.entries.flatMap { goods ->
            CollectibleTier.entries.map { tier -> Collectible(goods, tier, sortedOf(goods)) }
        }

    val ownedCollectibles: Int get() = collectibles.count { it.owned }

    val nextStallPrice: Int?
        get() = when (unlockedStalls) {
            3 -> GameConfig.STALL4_PRICE
            4 -> GameConfig.STALL5_PRICE
            else -> null
        }

    val nextStallGoods: Goods?
        get() = Goods.entries.getOrNull(unlockedStalls)
}
