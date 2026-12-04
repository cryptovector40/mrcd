package com.Zawsuvo2.Lantol.domain.model

enum class CollectibleTier(val requirement: Int) {
    COMMON(5),
    FINE(25),
    PRIZE(60)
}

data class Collectible(
    val goods: Goods,
    val tier: CollectibleTier,
    val sorted: Int
) {
    val owned: Boolean get() = sorted >= tier.requirement
    val remaining: Int get() = (tier.requirement - sorted).coerceAtLeast(0)
}
