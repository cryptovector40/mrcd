package com.Zawsuvo2.Lantol.domain.usecase

import com.Zawsuvo2.Lantol.core.config.GameConfig
import com.Zawsuvo2.Lantol.domain.model.Crate
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.model.MarketDay
import com.Zawsuvo2.Lantol.domain.model.OrderCard
import com.Zawsuvo2.Lantol.domain.model.Quota
import com.Zawsuvo2.Lantol.domain.model.Stages
import kotlin.random.Random

class GenerateMarketDayUseCase {

    operator fun invoke(stageIndex: Int, attempt: Int, unlockedStalls: Int): MarketDay {
        val config = Stages.of(stageIndex)
        val seed = Stages.seedOf(stageIndex, attempt)
        val available = Goods.entries.take(
            minOf(config.categories, unlockedStalls).coerceAtLeast(2)
        )
        var tries = 0
        while (tries < GameConfig.SOLVABILITY_ATTEMPTS) {
            val random = Random(seed + tries)
            val cards = buildCards(random, available, config.cards, config.quotaMin, config.quotaMax)
            val belt = buildBelt(random, available)
            val stalls = Goods.entries.shuffled(random)
            val golden = random.nextInt(6, 16)
            if (isSolvable(belt, cards, available)) {
                return MarketDay(
                    stageIndex = stageIndex,
                    attempt = attempt,
                    seed = seed,
                    belt = belt,
                    cards = cards,
                    stallOrder = stalls,
                    goldenAt = golden,
                    fallback = false
                )
            }
            tries += 1
        }
        return fallbackDay(stageIndex, attempt, seed, available, config.cards, config.quotaMin)
    }

    private fun buildCards(
        random: Random,
        available: List<Goods>,
        count: Int,
        quotaMin: Int,
        quotaMax: Int
    ): List<OrderCard> = (0 until count).map { index ->
        val picked = available.shuffled(random).take(2)
        OrderCard(
            id = index,
            quotas = picked.map { goods ->
                Quota(goods = goods, target = random.nextInt(quotaMin, quotaMax + 1))
            }
        )
    }

    private fun buildBelt(random: Random, available: List<Goods>): List<Crate> =
        (0 until GameConfig.BELT_LENGTH).map { index ->
            Crate(id = index, goods = available[random.nextInt(available.size)])
        }

    private fun isSolvable(
        belt: List<Crate>,
        cards: List<OrderCard>,
        available: List<Goods>
    ): Boolean {
        val demand = mutableMapOf<Goods, Int>()
        cards.forEach { card ->
            card.quotas.forEach { quota ->
                if (quota.goods !in available) return false
                demand[quota.goods] = (demand[quota.goods] ?: 0) + quota.target
            }
        }
        return demand.all { (goods, needed) ->
            belt.count { it.goods == goods } >= needed + GameConfig.SOLVABILITY_MARGIN
        }
    }

    private fun fallbackDay(
        stageIndex: Int,
        attempt: Int,
        seed: Long,
        available: List<Goods>,
        cardCount: Int,
        quota: Int
    ): MarketDay {
        val cards = (0 until cardCount).map { index ->
            OrderCard(
                id = index,
                quotas = listOf(
                    Quota(available[index % available.size], quota),
                    Quota(available[(index + 1) % available.size], quota)
                )
            )
        }
        val belt = (0 until GameConfig.BELT_LENGTH).map { index ->
            Crate(id = index, goods = available[index % available.size])
        }
        return MarketDay(
            stageIndex = stageIndex,
            attempt = attempt,
            seed = seed,
            belt = belt,
            cards = cards,
            stallOrder = Goods.entries.toList(),
            goldenAt = 8,
            fallback = true
        )
    }
}
