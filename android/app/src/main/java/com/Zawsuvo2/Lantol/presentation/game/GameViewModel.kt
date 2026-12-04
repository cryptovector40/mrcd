package com.Zawsuvo2.Lantol.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawsuvo2.Lantol.core.config.GameConfig
import com.Zawsuvo2.Lantol.domain.model.CollectibleTier
import com.Zawsuvo2.Lantol.domain.model.Crate
import com.Zawsuvo2.Lantol.domain.model.DayOutcome
import com.Zawsuvo2.Lantol.domain.model.DayResult
import com.Zawsuvo2.Lantol.domain.model.Goods
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import com.Zawsuvo2.Lantol.domain.repository.SettingsRepository
import com.Zawsuvo2.Lantol.domain.usecase.AdvanceMissionsUseCase
import com.Zawsuvo2.Lantol.domain.usecase.DayTally
import com.Zawsuvo2.Lantol.domain.usecase.GenerateMarketDayUseCase
import com.Zawsuvo2.Lantol.domain.usecase.ScoreDayUseCase
import com.Zawsuvo2.Lantol.domain.usecase.SortCrateUseCase
import com.Zawsuvo2.Lantol.domain.usecase.SortVerdict
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface GameEvent {
    data object DayFinished : GameEvent
}

class GameViewModel(
    private val profiles: ProfileRepository,
    private val settings: SettingsRepository,
    private val generateMarketDay: GenerateMarketDayUseCase,
    private val sortCrate: SortCrateUseCase,
    private val scoreDay: ScoreDayUseCase,
    private val advanceMissions: AdvanceMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    private var loop: Job? = null
    private var currentStage = 0
    private var attempt = 0
    private var goldenAt = 8
    private var goldenBonusArmed = false
    private val sortedByGoods = mutableMapOf<Goods, Int>()

    fun enterStage(stageIndex: Int) {
        val snapshot = _state.value
        if (currentStage == stageIndex) {
            when (snapshot.phase) {
                GamePhase.PLAYING -> return
                GamePhase.PAUSED -> {
                    resume()
                    return
                }
                GamePhase.FINISHED -> attempt += 1
                GamePhase.LOADING -> Unit
            }
        } else {
            currentStage = stageIndex
            attempt = 0
        }
        startDay()
    }

    fun restartDay() {
        attempt += 1
        startDay()
    }

    fun selectCrate(crateId: Int) {
        if (_state.value.phase != GamePhase.PLAYING) return
        _state.update { it.copy(selectedCrateId = crateId) }
    }

    fun tapStall(slotIndex: Int) {
        val snapshot = _state.value
        if (snapshot.phase != GamePhase.PLAYING) return
        val slot = snapshot.stalls.getOrNull(slotIndex) ?: return
        val crate = snapshot.selectedCrate ?: return
        if (slot.locked) {
            applyWrong(slot.goods)
            return
        }
        when (val verdict = sortCrate(crate.goods, slot.goods, snapshot.combo)) {
            is SortVerdict.Correct -> applyCorrect(crate, verdict.points, verdict.combo)
            SortVerdict.Wrong -> applyWrong(slot.goods)
        }
    }

    fun openPause() {
        if (_state.value.phase != GamePhase.PLAYING) return
        stopLoop()
        _state.update { it.copy(phase = GamePhase.PAUSED, dialogVisible = true) }
    }

    fun closePause() {
        _state.update { it.copy(dialogVisible = false) }
        resume()
    }

    fun pause() {
        if (_state.value.phase != GamePhase.PLAYING) return
        stopLoop()
        _state.update { it.copy(phase = GamePhase.PAUSED) }
    }

    private fun resume() {
        val snapshot = _state.value
        if (snapshot.phase != GamePhase.PAUSED || snapshot.dialogVisible) return
        _state.update { it.copy(phase = GamePhase.PLAYING) }
        startLoop()
    }

    private fun startDay() {
        stopLoop()
        sortedByGoods.clear()
        goldenBonusArmed = false
        val profile = profiles.profile.value
        val options = settings.settings.value
        val day = generateMarketDay(currentStage, attempt, profile.unlockedStalls)
        goldenAt = day.goldenAt
        val stalls = day.stallOrder.map { goods ->
            StallSlot(goods = goods, locked = goods.ordinal >= profile.unlockedStalls)
        }
        val expansionGoal = if (profile.lifetimeSorted < GameConfig.EXPANSION_GOAL_1) {
            GameConfig.EXPANSION_GOAL_1
        } else {
            GameConfig.EXPANSION_GOAL_2
        }
        _state.value = GameUiState(
            stageIndex = currentStage,
            seed = day.seed,
            stalls = stalls,
            belt = day.belt,
            selectedCrateId = day.belt.firstOrNull()?.id ?: -1,
            cards = day.cards,
            cardsTotal = day.cards.size,
            dayMillisLeft = options.pace.dayMillis,
            dayMillisTotal = options.pace.dayMillis,
            cardMillisLeft = GameConfig.ORDER_CARD_TIMEOUT_MS,
            lifetimeSorted = profile.lifetimeSorted,
            phase = GamePhase.PLAYING,
            showTags = options.letterTags,
            showHints = options.controlHints,
            lookahead = options.pace.lookahead,
            expansionGoal = expansionGoal
        )
        startLoop()
    }

    private fun startLoop() {
        stopLoop()
        loop = viewModelScope.launch {
            var last = System.nanoTime()
            while (isActive) {
                delay(GameConfig.TICK_MS)
                val now = System.nanoTime()
                val elapsed = (now - last) / 1_000_000L
                last = now
                if (elapsed > 0) tick(elapsed)
            }
        }
    }

    private fun stopLoop() {
        loop?.cancel()
        loop = null
    }

    private fun tick(elapsed: Long) {
        val snapshot = _state.value
        if (snapshot.phase != GamePhase.PLAYING) return
        val remaining = snapshot.dayMillisLeft - elapsed
        if (remaining <= 0L) {
            _state.update { it.copy(dayMillisLeft = 0L) }
            finishDay(DayOutcome.MARKET_CLOSED)
            return
        }
        var golden = snapshot.goldenMillisLeft
        var belt = snapshot.belt
        if (golden > 0L) {
            golden -= elapsed
            if (golden <= 0L) {
                golden = 0L
                goldenBonusArmed = false
                belt = belt.map { crate -> if (crate.golden) crate.copy(golden = false) else crate }
            }
        }
        var cardMillis = snapshot.cardMillisLeft - elapsed
        var cards = snapshot.cards
        if (cardMillis <= 0L) {
            cardMillis = GameConfig.ORDER_CARD_TIMEOUT_MS
            if (cards.size > 1) {
                cards = cards.drop(1) + cards.first()
            }
        }
        _state.update {
            it.copy(
                dayMillisLeft = remaining,
                cardMillisLeft = cardMillis,
                goldenMillisLeft = golden,
                cards = cards,
                belt = belt
            )
        }
    }

    private fun applyCorrect(crate: Crate, points: Int, combo: Int) {
        val wasGolden = crate.golden && _state.value.goldenMillisLeft > 0L
        if (wasGolden) goldenBonusArmed = true
        sortedByGoods[crate.goods] = (sortedByGoods[crate.goods] ?: 0) + 1

        val snapshot = _state.value
        val belt = snapshot.belt.filterNot { it.id == crate.id }
        var cards = snapshot.cards
        var cardsFilled = snapshot.cardsFilled
        var coins = snapshot.coinsEarned
        var cardMillis = snapshot.cardMillisLeft
        val active = cards.firstOrNull()
        if (active != null && active.needs(crate.goods)) {
            val advanced = active.advance(crate.goods)
            if (advanced.complete) {
                coins += scoreDay.cardCoins(cardsFilled, goldenBonusArmed)
                goldenBonusArmed = false
                cardsFilled += 1
                cards = cards.drop(1)
                cardMillis = GameConfig.ORDER_CARD_TIMEOUT_MS
            } else {
                cards = listOf(advanced) + cards.drop(1)
            }
        }

        var golden = snapshot.goldenMillisLeft
        var finalBelt = belt
        if (golden <= 0L &&
            combo >= GameConfig.COMBO_FOR_GOLDEN &&
            snapshot.sortedToday + 1 >= goldenAt &&
            finalBelt.isNotEmpty()
        ) {
            golden = GameConfig.GOLDEN_CRATE_WINDOW_MS
            finalBelt = finalBelt.mapIndexed { index, item ->
                if (index == 0) item.copy(golden = true) else item
            }
        }

        _state.update {
            it.copy(
                belt = finalBelt,
                selectedCrateId = finalBelt.firstOrNull()?.id ?: -1,
                cards = cards,
                cardsFilled = cardsFilled,
                combo = combo,
                bestCombo = maxOf(it.bestCombo, combo),
                score = it.score + points,
                sortedToday = it.sortedToday + 1,
                lifetimeSorted = it.lifetimeSorted + 1,
                coinsEarned = coins,
                cardMillisLeft = cardMillis,
                goldenMillisLeft = golden,
                feedbackToken = it.feedbackToken + 1,
                feedbackGoods = crate.goods,
                feedbackCorrect = true,
                feedbackGain = points
            )
        }

        if (cardsFilled >= snapshot.cardsTotal) {
            finishDay(DayOutcome.TAKINGS)
            return
        }
        if (finalBelt.isEmpty()) {
            finishDay(DayOutcome.MARKET_CLOSED)
        }
    }

    private fun applyWrong(goods: Goods) {
        _state.update {
            it.copy(
                strikes = it.strikes + 1,
                combo = 0,
                feedbackToken = it.feedbackToken + 1,
                feedbackGoods = goods,
                feedbackCorrect = false,
                feedbackGain = 0
            )
        }
        if (_state.value.strikes >= GameConfig.MAX_STRIKES) {
            finishDay(DayOutcome.STALL_SHUT)
        }
    }

    private fun finishDay(outcome: DayOutcome) {
        stopLoop()
        val snapshot = _state.value
        if (snapshot.phase == GamePhase.FINISHED) return
        val tally = DayTally(
            cardsFilled = snapshot.cardsFilled,
            cardsTotal = snapshot.cardsTotal,
            strikes = snapshot.strikes,
            millisLeft = snapshot.dayMillisLeft
        )
        val stars = if (outcome == DayOutcome.TAKINGS) scoreDay.stars(tally) else 0
        val coins = snapshot.coinsEarned + scoreDay.starCoins(stars)
        val unlock = findUnlock()
        val result = DayResult(
            stageIndex = snapshot.stageIndex,
            outcome = outcome,
            stars = stars,
            score = snapshot.score,
            bestCombo = snapshot.bestCombo,
            cardsFilled = snapshot.cardsFilled,
            cardsTotal = snapshot.cardsTotal,
            sortedToday = snapshot.sortedToday,
            strikes = snapshot.strikes,
            coinsEarned = coins,
            seed = snapshot.seed,
            sortedByGoods = sortedByGoods.toMap(),
            unlockedGoods = unlock?.first,
            unlockedTier = unlock?.second
        )
        val missions = advanceMissions(profiles.profile.value.missions, result)
        profiles.applyDayResult(result, missions)
        _state.update { it.copy(phase = GamePhase.FINISHED, dialogVisible = false) }
        eventChannel.trySend(GameEvent.DayFinished)
    }

    private fun findUnlock(): Pair<Goods, CollectibleTier>? {
        val profile = profiles.profile.value
        sortedByGoods.forEach { (goods, gained) ->
            val before = profile.sortedOf(goods)
            val after = before + gained
            CollectibleTier.entries.forEach { tier ->
                if (before < tier.requirement && after >= tier.requirement) {
                    return goods to tier
                }
            }
        }
        return null
    }

    override fun onCleared() {
        super.onCleared()
        stopLoop()
    }
}