package com.Zawsuvo2.Lantol.domain.repository

import com.Zawsuvo2.Lantol.domain.model.AppSettings
import com.Zawsuvo2.Lantol.domain.model.MarketPace
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<AppSettings>

    fun setPace(pace: MarketPace)

    fun setLetterTags(enabled: Boolean)

    fun setControlHints(enabled: Boolean)
}
