package com.Zawsuvo2.Lantol.data.repository

import com.Zawsuvo2.Lantol.core.config.GameConfig
import com.Zawsuvo2.Lantol.data.local.MarketPreferences
import com.Zawsuvo2.Lantol.data.sample.SampleData
import com.Zawsuvo2.Lantol.domain.model.DayResult
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.model.Mission
import com.Zawsuvo2.Lantol.domain.model.Profile
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProfileRepositoryImpl(
    private val preferences: MarketPreferences
) : ProfileRepository {

    private val state = MutableStateFlow(initialProfile())

    override val profile: StateFlow<Profile> = state.asStateFlow()

    override fun applyDayResult(result: DayResult, missions: List<Mission>) {
        val current = state.value
        val mergedGoods = current.sortedByGoods.toMutableMap()
        result.sortedByGoods.forEach { (goods, count) ->
            mergedGoods[goods] = (mergedGoods[goods] ?: 0) + count
        }
        val stars = current.stars.toMutableMap()
        val earned = maxOf(stars[result.stageIndex] ?: 0, result.stars)
        if (earned > 0) stars[result.stageIndex] = earned
        persist(
            current.copy(
                coins = current.coins + result.coinsEarned,
                stars = stars,
                sortedByGoods = mergedGoods,
                lifetimeSorted = current.lifetimeSorted + result.sortedToday,
                bestScore = maxOf(current.bestScore, result.score),
                bestCombo = maxOf(current.bestCombo, result.bestCombo),
                missions = missions,
                lastResult = result
            )
        )
    }

    override fun claimMission(index: Int): Boolean {
        val current = state.value
        val mission = current.missions.getOrNull(index) ?: return false
        if (!mission.complete || mission.claimed) return false
        val updated = current.missions.toMutableList()
        updated[index] = mission.copy(claimed = true)
        val allClaimed = updated.all { it.claimed }
        val nextMissions = if (allClaimed) {
            val round = preferences.missionRound() + 1
            preferences.saveMissionRound(round)
            SampleData.dealMissions(round)
        } else {
            updated
        }
        persist(
            current.copy(
                coins = current.coins + GameConfig.MISSION_REWARD,
                missions = nextMissions
            )
        )
        return true
    }

    override fun buyNextStall(): Boolean {
        val current = state.value
        val price = current.nextStallPrice ?: return false
        if (current.coins < price) return false
        persist(
            current.copy(
                coins = current.coins - price,
                unlockedStalls = (current.unlockedStalls + 1).coerceAtMost(Goods.entries.size)
            )
        )
        return true
    }

    override fun markTutorialSeen() {
        val current = state.value
        if (current.tutorialSeen) return
        persist(current.copy(tutorialSeen = true))
    }

    override fun resetMarket() {
        preferences.clearProfile()
        state.value = initialProfile()
    }

    private fun persist(profile: Profile) {
        state.value = profile
        preferences.saveProfile(profile)
    }

    private fun initialProfile(): Profile {
        val loaded = preferences.loadProfile()
        return if (loaded.missions.isEmpty()) {
            loaded.copy(missions = SampleData.dealMissions(preferences.missionRound()))
        } else {
            loaded
        }
    }
}
