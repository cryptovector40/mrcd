package com.Zawsuvo2.Lantol.domain.usecase

import com.Zawsuvo2.Lantol.core.config.GameConfig
import com.Zawsuvo2.Lantol.domain.model.Goods

sealed interface SortVerdict {
    data class Correct(val points: Int, val combo: Int) : SortVerdict
    data object Wrong : SortVerdict
}

class SortCrateUseCase {

    operator fun invoke(crateGoods: Goods, stallGoods: Goods, combo: Int): SortVerdict {
        if (crateGoods != stallGoods) return SortVerdict.Wrong
        val nextCombo = combo + 1
        val points = (GameConfig.SCORE_BASE + GameConfig.SCORE_PER_COMBO * (nextCombo - 1))
            .coerceAtMost(GameConfig.SCORE_CAP)
        return SortVerdict.Correct(points, nextCombo)
    }
}
