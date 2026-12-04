package com.Zawsuvo2.Lantol.data.local

import android.content.Context
import android.content.SharedPreferences
import com.Zawsuvo2.Lantol.core.config.GameConfig
import com.Zawsuvo2.Lantol.data.sample.SampleData
import com.Zawsuvo2.Lantol.domain.model.AppSettings
import com.Zawsuvo2.Lantol.domain.model.CollectibleTier
import com.Zawsuvo2.Lantol.domain.model.DayOutcome
import com.Zawsuvo2.Lantol.domain.model.DayResult
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.model.MarketPace
import com.Zawsuvo2.Lantol.domain.model.Mission
import com.Zawsuvo2.Lantol.domain.model.MissionKind
import com.Zawsuvo2.Lantol.domain.model.Profile

class MarketPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("mercado_market", Context.MODE_PRIVATE)

    fun loadProfile(): Profile = Profile(
        coins = prefs.getInt(KEY_COINS, GameConfig.STARTING_COINS),
        stars = decodeStars(prefs.getString(KEY_STARS, "").orEmpty()),
        unlockedStalls = prefs.getInt(KEY_STALLS, 3).coerceIn(3, Goods.entries.size),
        sortedByGoods = decodeGoodsCounts(prefs.getString(KEY_SORTED_GOODS, "").orEmpty()),
        lifetimeSorted = prefs.getInt(KEY_LIFETIME, 0),
        bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
        bestCombo = prefs.getInt(KEY_BEST_COMBO, 0),
        missions = decodeMissions(prefs.getString(KEY_MISSIONS, "").orEmpty()),
        tutorialSeen = prefs.getBoolean(KEY_TUTORIAL, false),
        lastResult = decodeResult(prefs.getString(KEY_LAST_RESULT, "").orEmpty())
    )

    fun saveProfile(profile: Profile) {
        prefs.edit()
            .putInt(KEY_COINS, profile.coins)
            .putString(KEY_STARS, encodeStars(profile.stars))
            .putInt(KEY_STALLS, profile.unlockedStalls)
            .putString(KEY_SORTED_GOODS, encodeGoodsCounts(profile.sortedByGoods))
            .putInt(KEY_LIFETIME, profile.lifetimeSorted)
            .putInt(KEY_BEST_SCORE, profile.bestScore)
            .putInt(KEY_BEST_COMBO, profile.bestCombo)
            .putString(KEY_MISSIONS, encodeMissions(profile.missions))
            .putBoolean(KEY_TUTORIAL, profile.tutorialSeen)
            .putString(KEY_LAST_RESULT, encodeResult(profile.lastResult))
            .apply()
    }

    fun missionRound(): Int = prefs.getInt(KEY_MISSION_ROUND, 0)

    fun saveMissionRound(round: Int) {
        prefs.edit().putInt(KEY_MISSION_ROUND, round).apply()
    }

    fun clearProfile() {
        prefs.edit()
            .remove(KEY_COINS)
            .remove(KEY_STARS)
            .remove(KEY_STALLS)
            .remove(KEY_SORTED_GOODS)
            .remove(KEY_LIFETIME)
            .remove(KEY_BEST_SCORE)
            .remove(KEY_BEST_COMBO)
            .remove(KEY_MISSIONS)
            .remove(KEY_TUTORIAL)
            .remove(KEY_LAST_RESULT)
            .remove(KEY_MISSION_ROUND)
            .apply()
    }

    fun loadSettings(): AppSettings = AppSettings(
        pace = MarketPace.fromKey(prefs.getString(KEY_PACE, null)),
        letterTags = prefs.getBoolean(KEY_TAGS, false),
        controlHints = prefs.getBoolean(KEY_HINTS, true)
    )

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_PACE, settings.pace.name)
            .putBoolean(KEY_TAGS, settings.letterTags)
            .putBoolean(KEY_HINTS, settings.controlHints)
            .apply()
    }

    private fun encodeStars(stars: Map<Int, Int>): String =
        stars.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeStars(raw: String): Map<Int, Int> =
        raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            val stage = parts.getOrNull(0)?.toIntOrNull()
            val value = parts.getOrNull(1)?.toIntOrNull()
            if (stage == null || value == null) null else stage to value
        }.toMap()

    private fun encodeGoodsCounts(counts: Map<Goods, Int>): String =
        counts.entries.joinToString(",") { "${it.key.name}:${it.value}" }

    private fun decodeGoodsCounts(raw: String): Map<Goods, Int> =
        raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            val goods = Goods.entries.firstOrNull { it.name == parts.getOrNull(0) }
            val value = parts.getOrNull(1)?.toIntOrNull()
            if (goods == null || value == null) null else goods to value
        }.toMap()

    private fun encodeMissions(missions: List<Mission>): String =
        missions.joinToString(",") { "${it.kind.name}:${it.target}:${it.progress}:${it.claimed}" }

    private fun decodeMissions(raw: String): List<Mission> {
        val parsed = raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            val kind = MissionKind.entries.firstOrNull { it.name == parts.getOrNull(0) }
            val target = parts.getOrNull(1)?.toIntOrNull()
            val progress = parts.getOrNull(2)?.toIntOrNull()
            val claimed = parts.getOrNull(3)?.toBooleanStrictOrNull()
            if (kind == null || target == null || progress == null || claimed == null) {
                null
            } else {
                Mission(kind, target, progress, claimed)
            }
        }
        return parsed.ifEmpty { SampleData.dealMissions(0) }
    }

    private fun encodeResult(result: DayResult?): String {
        if (result == null) return ""
        return listOf(
            result.stageIndex.toString(),
            result.outcome.name,
            result.stars.toString(),
            result.score.toString(),
            result.bestCombo.toString(),
            result.cardsFilled.toString(),
            result.cardsTotal.toString(),
            result.sortedToday.toString(),
            result.strikes.toString(),
            result.coinsEarned.toString(),
            result.seed.toString(),
            result.unlockedGoods?.name.orEmpty(),
            result.unlockedTier?.name.orEmpty(),
            encodeGoodsCounts(result.sortedByGoods)
        ).joinToString("|")
    }

    private fun decodeResult(raw: String): DayResult? {
        val parts = raw.split("|")
        if (parts.size < 14) return null
        val stage = parts[0].toIntOrNull() ?: return null
        val outcome = DayOutcome.entries.firstOrNull { it.name == parts[1] } ?: return null
        return DayResult(
            stageIndex = stage,
            outcome = outcome,
            stars = parts[2].toIntOrNull() ?: 0,
            score = parts[3].toIntOrNull() ?: 0,
            bestCombo = parts[4].toIntOrNull() ?: 0,
            cardsFilled = parts[5].toIntOrNull() ?: 0,
            cardsTotal = parts[6].toIntOrNull() ?: GameConfig.CARDS_PER_DAY,
            sortedToday = parts[7].toIntOrNull() ?: 0,
            strikes = parts[8].toIntOrNull() ?: 0,
            coinsEarned = parts[9].toIntOrNull() ?: 0,
            seed = parts[10].toLongOrNull() ?: 0L,
            sortedByGoods = decodeGoodsCounts(parts[13]),
            unlockedGoods = Goods.entries.firstOrNull { it.name == parts[11] },
            unlockedTier = CollectibleTier.entries.firstOrNull { it.name == parts[12] }
        )
    }

    private companion object {
        const val KEY_COINS = "coins"
        const val KEY_STARS = "stars"
        const val KEY_STALLS = "stalls"
        const val KEY_SORTED_GOODS = "sorted_goods"
        const val KEY_LIFETIME = "lifetime_sorted"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BEST_COMBO = "best_combo"
        const val KEY_MISSIONS = "missions"
        const val KEY_TUTORIAL = "tutorial_seen"
        const val KEY_LAST_RESULT = "last_result"
        const val KEY_MISSION_ROUND = "mission_round"
        const val KEY_PACE = "pace"
        const val KEY_TAGS = "letter_tags"
        const val KEY_HINTS = "control_hints"
    }
}
