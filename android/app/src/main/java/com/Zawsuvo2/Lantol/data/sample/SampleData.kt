package com.Zawsuvo2.Lantol.data.sample

import com.Zawsuvo2.Lantol.domain.model.Mission
import com.Zawsuvo2.Lantol.domain.model.MissionKind

object SampleData {

    val missionPool: List<Mission> = listOf(
        Mission(MissionKind.SORT_CRATES, 40),
        Mission(MissionKind.REACH_COMBO, 8),
        Mission(MissionKind.FILL_CARDS, 3),
        Mission(MissionKind.NO_STRIKE_DAY, 1),
        Mission(MissionKind.SORT_FLOWERS, 12),
        Mission(MissionKind.EARN_TAKINGS, 500)
    )

    const val ACTIVE_MISSIONS = 3

    fun dealMissions(round: Int): List<Mission> {
        val size = missionPool.size
        val offset = (round * ACTIVE_MISSIONS) % size
        return (0 until ACTIVE_MISSIONS).map { step ->
            missionPool[(offset + step) % size].copy(progress = 0, claimed = false)
        }
    }
}
