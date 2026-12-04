package com.Zawsuvo2.Lantol.domain.model

enum class Goods {
    FRUIT,
    BREAD,
    FISH,
    FLOWERS,
    POTTERY;

    companion object {
        fun firstOpen(unlockedStalls: Int): List<Goods> =
            entries.take(unlockedStalls.coerceIn(3, entries.size))
    }
}
