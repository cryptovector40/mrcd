package com.Zawsuvo2.Lantol.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Zawsuvo2.Lantol.domain.repository.ProfileRepository
import com.Zawsuvo2.Lantol.domain.repository.SettingsRepository
import com.Zawsuvo2.Lantol.domain.usecase.AdvanceMissionsUseCase
import com.Zawsuvo2.Lantol.domain.usecase.GenerateMarketDayUseCase
import com.Zawsuvo2.Lantol.domain.usecase.ScoreDayUseCase
import com.Zawsuvo2.Lantol.domain.usecase.SortCrateUseCase
import com.Zawsuvo2.Lantol.presentation.app.AppViewModel
import com.Zawsuvo2.Lantol.presentation.collection.CollectionViewModel
import com.Zawsuvo2.Lantol.presentation.game.GameViewModel
import com.Zawsuvo2.Lantol.presentation.gameover.GameOverViewModel
import com.Zawsuvo2.Lantol.presentation.levelmap.LevelMapViewModel
import com.Zawsuvo2.Lantol.presentation.menu.MenuViewModel
import com.Zawsuvo2.Lantol.presentation.missions.MissionsViewModel
import com.Zawsuvo2.Lantol.presentation.settings.SettingsViewModel
import com.Zawsuvo2.Lantol.presentation.splash.SplashViewModel
import com.Zawsuvo2.Lantol.presentation.tutorial.TutorialViewModel

class AppViewModelFactory(
    private val profiles: ProfileRepository,
    private val settings: SettingsRepository,
    private val generateMarketDay: GenerateMarketDayUseCase,
    private val sortCrate: SortCrateUseCase,
    private val scoreDay: ScoreDayUseCase,
    private val advanceMissions: AdvanceMissionsUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(profiles)
            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(profiles, settings, generateMarketDay, sortCrate, scoreDay, advanceMissions)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(profiles)
            modelClass.isAssignableFrom(LevelMapViewModel::class.java) ->
                LevelMapViewModel(profiles)
            modelClass.isAssignableFrom(CollectionViewModel::class.java) ->
                CollectionViewModel(profiles)
            modelClass.isAssignableFrom(MissionsViewModel::class.java) ->
                MissionsViewModel(profiles)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(settings, profiles)
            modelClass.isAssignableFrom(TutorialViewModel::class.java) ->
                TutorialViewModel(profiles)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
