package com.Zawsuvo2.Lantol.core.di

import android.content.Context
import com.Zawsuvo2.Lantol.data.local.MarketPreferences
import com.Zawsuvo2.Lantol.data.repository.ProfileRepositoryImpl
import com.Zawsuvo2.Lantol.data.repository.SettingsRepositoryImpl
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import com.Zawsuvo2.Lantol.domain.repository.SettingsRepository
import com.Zawsuvo2.Lantol.domain.usecase.AdvanceMissionsUseCase
import com.Zawsuvo2.Lantol.domain.usecase.GenerateMarketDayUseCase
import com.Zawsuvo2.Lantol.domain.usecase.ScoreDayUseCase
import com.Zawsuvo2.Lantol.domain.usecase.SortCrateUseCase

object ServiceLocator {

    private var profileRepository: ProfileRepository? = null
    private var settingsRepository: SettingsRepository? = null
    private var viewModelFactory: AppViewModelFactory? = null

    val generateMarketDay = GenerateMarketDayUseCase()
    val sortCrate = SortCrateUseCase()
    val scoreDay = ScoreDayUseCase()
    val advanceMissions = AdvanceMissionsUseCase()

    fun init(context: Context) {
        if (profileRepository != null && settingsRepository != null) return
        val preferences = MarketPreferences(context)
        profileRepository = ProfileRepositoryImpl(preferences)
        settingsRepository = SettingsRepositoryImpl(preferences)
    }

    fun profiles(): ProfileRepository = requireNotNull(profileRepository)

    fun settings(): SettingsRepository = requireNotNull(settingsRepository)

    fun factory(): AppViewModelFactory {
        val existing = viewModelFactory
        if (existing != null) return existing
        val created = AppViewModelFactory(
            profiles = profiles(),
            settings = settings(),
            generateMarketDay = generateMarketDay,
            sortCrate = sortCrate,
            scoreDay = scoreDay,
            advanceMissions = advanceMissions
        )
        viewModelFactory = created
        return created
    }
}
