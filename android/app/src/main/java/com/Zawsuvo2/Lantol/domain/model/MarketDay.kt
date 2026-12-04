package com.Zawsuvo2.Lantol.domain.model

data class MarketDay(
    val stageIndex: Int,
    val attempt: Int,
    val seed: Long,
    val belt: List<Crate>,
    val cards: List<OrderCard>,
    val stallOrder: List<Goods>,
    val goldenAt: Int,
    val fallback: Boolean
)
