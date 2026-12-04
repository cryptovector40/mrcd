package com.Zawsuvo2.Lantol.domain.usecase

import com.Zawsuvo2.Lantol.domain.model.DayResult
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.model.Mission
import com.Zawsuvo2.Lantol.domain.model.MissionKind

class AdvanceMissionsUseCase {

    operator fun invoke(missions: List<Mission>, result: DayResult): List<Mission> =
        missions.map { mission ->
            if (mission.claimed) return@map mission
            val progress = when (mission.kind) {
                MissionKind.SORT_CRATES -> mission.progress + result.sortedToday
                MissionKind.REACH_COMBO -> maxOf(mission.progress, result.bestCombo)
                MissionKind.FILL_CARDS -> maxOf(mission.progress, result.cardsFilled)
                MissionKind.NO_STRIKE_DAY ->
                    if (result.won && result.strikes == 0) mission.target else mission.progress
                MissionKind.SORT_FLOWERS ->
                    mission.progress + (result.sortedByGoods[Goods.FLOWERS] ?: 0)
                MissionKind.EARN_TAKINGS -> mission.progress + result.coinsEarned
            }
            mission.copy(progress = progress.coerceAtMost(mission.target))
        }
}
