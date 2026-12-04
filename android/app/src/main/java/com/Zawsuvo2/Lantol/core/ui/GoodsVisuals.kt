package com.Zawsuvo2.Lantol.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.domain.model.CollectibleTier
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.model.MarketPace
import com.Zawsuvo2.Lantol.domain.model.MissionKind

object GoodsVisuals {

    @DrawableRes
    fun sprite(goods: Goods): Int = when (goods) {
        Goods.FRUIT -> R.drawable.sprite_1
        Goods.BREAD -> R.drawable.sprite_2
        Goods.FISH -> R.drawable.sprite_3
        Goods.FLOWERS -> R.drawable.sprite_4
        Goods.POTTERY -> R.drawable.sprite_5
    }

    @StringRes
    fun label(goods: Goods): Int = when (goods) {
        Goods.FRUIT -> R.string.goods_fruit
        Goods.BREAD -> R.string.goods_bread
        Goods.FISH -> R.string.goods_fish
        Goods.FLOWERS -> R.string.goods_flowers
        Goods.POTTERY -> R.string.goods_pottery
    }

    @StringRes
    fun tag(goods: Goods): Int = when (goods) {
        Goods.FRUIT -> R.string.tag_a
        Goods.BREAD -> R.string.tag_b
        Goods.FISH -> R.string.tag_c
        Goods.FLOWERS -> R.string.tag_d
        Goods.POTTERY -> R.string.tag_e
    }

    @StringRes
    fun tierLabel(tier: CollectibleTier): Int = when (tier) {
        CollectibleTier.COMMON -> R.string.tier_common
        CollectibleTier.FINE -> R.string.tier_fine
        CollectibleTier.PRIZE -> R.string.tier_prize
    }

    @StringRes
    fun paceLabel(pace: MarketPace): Int = when (pace) {
        MarketPace.CALM -> R.string.pace_calm
        MarketPace.MARKET_DAY -> R.string.pace_market_day
        MarketPace.RUSH -> R.string.pace_rush
    }

    @StringRes
    fun missionLabel(kind: MissionKind): Int = when (kind) {
        MissionKind.SORT_CRATES -> R.string.mission_sort_crates
        MissionKind.REACH_COMBO -> R.string.mission_reach_combo
        MissionKind.FILL_CARDS -> R.string.mission_fill_cards
        MissionKind.NO_STRIKE_DAY -> R.string.mission_no_strikes
        MissionKind.SORT_FLOWERS -> R.string.mission_sort_flowers
        MissionKind.EARN_TAKINGS -> R.string.mission_earn_takings
    }

    fun formatCoins(amount: Int): String {
        val digits = amount.toString()
        if (digits.length <= 3) return digits
        val builder = StringBuilder()
        digits.forEachIndexed { index, char ->
            if (index > 0 && (digits.length - index) % 3 == 0) builder.append(' ')
            builder.append(char)
        }
        return builder.toString()
    }
}
