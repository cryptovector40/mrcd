package com.Zawsuvo2.Lantol.domain.model

import com.Zawsuvo2.Lantol.core.config.GameConfig

enum class MarketPace(val dayMillis: Long, val lookahead: Int) {
    CALM(GameConfig.DAY_DURATION_CALM_MS, 2),
    MARKET_DAY(GameConfig.DAY_DURATION_NORMAL_MS, 3),
    RUSH(GameConfig.DAY_DURATION_RUSH_MS, 4);

    companion object {
        fun fromKey(key: String?): MarketPace =
            entries.firstOrNull { it.name == key } ?: MARKET_DAY
    }
}
