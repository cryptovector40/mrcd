package com.Zawsuvo2.Lantol.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawsuvo2.Lantol.domain.model.AppSettings
import com.Zawsuvo2.Lantol.domain.model.MarketPace
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import com.Zawsuvo2.Lantol.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val confirmReset: Boolean = false
)

class SettingsViewModel(
    private val settings: SettingsRepository,
    private val profiles: ProfileRepository
) : ViewModel() {

    private val resetPrompt = MutableStateFlow(false)

    val state: StateFlow<SettingsUiState> =
        combine(settings.settings, resetPrompt) { options, prompt ->
            SettingsUiState(settings = options, confirmReset = prompt)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(settings = settings.settings.value)
        )

    fun selectPace(pace: MarketPace) = settings.setPace(pace)

    fun toggleLetterTags(enabled: Boolean) = settings.setLetterTags(enabled)

    fun toggleControlHints(enabled: Boolean) = settings.setControlHints(enabled)

    fun askReset() {
        resetPrompt.value = true
    }

    fun cancelReset() {
        resetPrompt.value = false
    }

    fun confirmReset() {
        profiles.resetMarket()
        resetPrompt.value = false
    }
}
