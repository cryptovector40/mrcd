package com.Zawsuvo2.Lantol.domain.model

import com.Zawsuvo2.Lantol.core.config.GameConfig

data class StageConfig(
    val index: Int,
    val categories: Int,
    val cards: Int,
    val quotaMin: Int,
    val quotaMax: Int
)

object Stages {
    fun of(index: Int): StageConfig {
        val stage = index.coerceIn(1, GameConfig.TOTAL_STAGES)
        return when (stage) {
            1, 2 -> StageConfig(stage, 3, GameConfig.CARDS_PER_DAY, 2, 2)
            3, 4, 5 -> StageConfig(stage, 3, GameConfig.CARDS_PER_DAY, 2, 3)
            6, 7, 8 -> StageConfig(stage, 4, GameConfig.CARDS_PER_DAY, 3, 3)
            9, 10, 11 -> StageConfig(stage, 5, GameConfig.CARDS_PER_DAY, 3, 4)
            else -> StageConfig(stage, 5, GameConfig.CARDS_PER_DAY, 4, 4)
        }
    }

    fun seedOf(stageIndex: Int, attempt: Int): Long =
        (stageIndex.toLong() * 7919L) xor (attempt.toLong() * 104729L)
}
