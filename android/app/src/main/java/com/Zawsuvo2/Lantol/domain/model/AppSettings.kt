package com.Zawsuvo2.Lantol.domain.model

data class AppSettings(
    val pace: MarketPace = MarketPace.MARKET_DAY,
    val letterTags: Boolean = false,
    val controlHints: Boolean = true
)
