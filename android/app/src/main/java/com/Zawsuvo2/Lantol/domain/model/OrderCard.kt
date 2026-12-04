package com.Zawsuvo2.Lantol.domain.model

data class Quota(
    val goods: Goods,
    val target: Int,
    val filled: Int = 0
) {
    val done: Boolean get() = filled >= target
}

data class OrderCard(
    val id: Int,
    val quotas: List<Quota>
) {
    val complete: Boolean get() = quotas.all { it.done }

    fun needs(goods: Goods): Boolean = quotas.any { it.goods == goods && !it.done }

    fun advance(goods: Goods): OrderCard {
        var applied = false
        val next = quotas.map { quota ->
            if (!applied && quota.goods == goods && !quota.done) {
                applied = true
                quota.copy(filled = quota.filled + 1)
            } else {
                quota
            }
        }
        return copy(quotas = next)
    }
}
