package com.Zawsuvo2.Lantol.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawsuvo2.Lantol.core.di.ServiceLocator
import com.Zawsuvo2.Lantol.core.navigation.Screen
import com.Zawsuvo2.Lantol.presentation.collection.CollectionPanel
import com.Zawsuvo2.Lantol.presentation.game.GameScreen
import com.Zawsuvo2.Lantol.presentation.gameover.GameOverScreen
import com.Zawsuvo2.Lantol.presentation.levelmap.LevelMapPanel
import com.Zawsuvo2.Lantol.presentation.menu.MenuScreen
import com.Zawsuvo2.Lantol.presentation.missions.MissionsPanel
import com.Zawsuvo2.Lantol.presentation.settings.SettingsPanel
import com.Zawsuvo2.Lantol.presentation.splash.SplashScreen
import com.Zawsuvo2.Lantol.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory())
    val nav by appViewModel.state.collectAsStateWithLifecycle()

    BackHandler(enabled = nav.canGoBack) { appViewModel.back() }

    AnimatedContent(
        targetState = nav.current,
        transitionSpec = {
            val enter = if (targetState is Screen.Game) {
                slideInVertically(animationSpec = tween(300)) { full -> full / 6 } +
                    fadeIn(animationSpec = tween(300))
            } else {
                fadeIn(animationSpec = tween(350))
            }
            (enter togetherWith fadeOut(animationSpec = tween(250)))
                .using(SizeTransform(clip = false))
        },
        label = "screenHost",
        modifier = Modifier.fillMaxSize()
    ) { screen ->
        when (screen) {
            is Screen.Splash -> SplashScreen(onFinished = appViewModel::openMenu)
            is Screen.Menu -> MenuScreen(
                onPlay = { stage -> appViewModel.openGame(stage) },
                onLevels = { appViewModel.open(Screen.LevelMap) },
                onCollection = { appViewModel.open(Screen.Collection) },
                onMissions = { appViewModel.open(Screen.Missions) },
                onTutorial = { appViewModel.open(Screen.Tutorial) },
                onSettings = { appViewModel.open(Screen.Settings) }
            )
            is Screen.Game -> GameScreen(
                stageIndex = screen.stageIndex,
                onDayFinished = appViewModel::openResult,
                onBack = appViewModel::toMenu
            )
            is Screen.GameOver -> GameOverScreen(
                onPlayAgain = { stage -> appViewModel.openGame(stage) },
                onLevels = { appViewModel.open(Screen.LevelMap) },
                onMenu = appViewModel::toMenu,
                onCollection = { appViewModel.open(Screen.Collection) }
            )
            is Screen.Tutorial -> TutorialPanel(onClose = appViewModel::toMenu)
            is Screen.LevelMap -> LevelMapPanel(
                onStage = { stage -> appViewModel.openGame(stage) },
                onMenu = appViewModel::toMenu
            )
            is Screen.Collection -> CollectionPanel(onMenu = appViewModel::toMenu)
            is Screen.Missions -> MissionsPanel(onMenu = appViewModel::toMenu)
            is Screen.Settings -> SettingsPanel(onMenu = appViewModel::toMenu)
        }
    }
}
