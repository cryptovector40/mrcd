package com.Zawsuvo2.Lantol.domain.repository

import com.Zawsuvo2.Lantol.domain.model.DayResult
import com.Zawsuvo2.Lantol.domain.model.Mission
import com.Zawsuvo2.Lantol.domain.model.Profile
import kotlinx.coroutines.flow.StateFlow

interface ProfileRepository {
    val profile: StateFlow<Profile>

    fun applyDayResult(result: DayResult, missions: List<Mission>)

    fun claimMission(index: Int): Boolean

    fun buyNextStall(): Boolean

    fun markTutorialSeen()

    fun resetMarket()
}
