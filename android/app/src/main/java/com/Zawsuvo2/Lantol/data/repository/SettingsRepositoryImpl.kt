package com.Zawsuvo2.Lantol.data.repository

import com.Zawsuvo2.Lantol.data.local.MarketPreferences
import com.Zawsuvo2.Lantol.domain.model.AppSettings
import com.Zawsuvo2.Lantol.domain.model.MarketPace
import com.Zawsuvo2.Lantol.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(
    private val preferences: MarketPreferences
) : SettingsRepository {

    private val state = MutableStateFlow(preferences.loadSettings())

    override val settings: StateFlow<AppSettings> = state.asStateFlow()

    override fun setPace(pace: MarketPace) = persist(state.value.copy(pace = pace))

    override fun setLetterTags(enabled: Boolean) = persist(state.value.copy(letterTags = enabled))

    override fun setControlHints(enabled: Boolean) =
        persist(state.value.copy(controlHints = enabled))

    private fun persist(settings: AppSettings) {
        state.value = settings
        preferences.saveSettings(settings)
    }
}
