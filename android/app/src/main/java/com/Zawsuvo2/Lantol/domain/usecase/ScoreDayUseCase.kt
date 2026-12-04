package com.Zawsuvo2.Lantol.domain.usecase

import com.Zawsuvo2.Lantol.core.config.GameConfig

data class DayTally(
    val cardsFilled: Int,
    val cardsTotal: Int,
    val strikes: Int,
    val millisLeft: Long
)

class ScoreDayUseCase {

    fun stars(tally: DayTally): Int {
        if (tally.cardsFilled < tally.cardsTotal) return 0
        val clean = tally.strikes == 0
        val fast = tally.millisLeft >= GameConfig.THREE_STAR_TIME_MS
        return when {
            clean && fast -> 3
            clean || fast -> 2
            else -> 1
        }
    }

    fun starCoins(stars: Int): Int = stars * GameConfig.STAR_COIN_REWARD

    fun cardCoins(cardsAlreadyFilled: Int, doubled: Boolean): Int {
        val base = GameConfig.CARD_COIN_REWARD * (1 + cardsAlreadyFilled)
        return if (doubled) base * 2 else base
    }
}
