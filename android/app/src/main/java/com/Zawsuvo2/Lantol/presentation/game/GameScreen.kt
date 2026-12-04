package com.Zawsuvo2.Lantol.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.core.config.GameConfig
import com.Zawsuvo2.Lantol.core.di.ServiceLocator
import com.Zawsuvo2.Lantol.core.theme.AmberMid
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.DangerRed
import com.Zawsuvo2.Lantol.core.theme.ParchmentDeep
import com.Zawsuvo2.Lantol.core.theme.Sage
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.Terracotta
import com.Zawsuvo2.Lantol.core.theme.TextSecondary
import com.Zawsuvo2.Lantol.core.theme.TextTertiary
import com.Zawsuvo2.Lantol.core.ui.MeterBar
import com.Zawsuvo2.Lantol.core.ui.ScreenBackground
import com.Zawsuvo2.Lantol.core.ui.StatCard
import com.Zawsuvo2.Lantol.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    stageIndex: Int,
    onDayFinished: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: GameViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(stageIndex) {
        viewModel.enterStage(stageIndex)
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.pause() }
    }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                GameEvent.DayFinished -> onDayFinished()
            }
        }
    }

    GameContent(
        state = state,
        onBack = onBack,
        onPause = viewModel::openPause,
        onResume = viewModel::closePause,
        onRestart = viewModel::restartDay,
        onSelectCrate = viewModel::selectCrate,
        onTapStall = viewModel::tapStall,
        modifier = modifier
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onBack: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSelectCrate: (Int) -> Unit,
    onTapStall: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            0f to SurfaceRaised.copy(alpha = 0.90f),
            0.45f to SurfaceCard.copy(alpha = 0.82f),
            1f to BorderSoft.copy(alpha = 0.95f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            GameHeader(state = state, onBack = onBack, onPause = onPause)
            Spacer(modifier = Modifier.height(10.dp))
            OrderCardBanner(
                card = state.activeCard,
                index = (state.cardsFilled + 1).coerceAtMost(state.cardsTotal),
                total = state.cardsTotal,
                progress = state.cardProgress
            )
            Spacer(modifier = Modifier.height(10.dp))
            StatStrip(state = state)
            Spacer(modifier = Modifier.height(10.dp))
            StallGrid(
                state = state,
                onTapStall = onTapStall,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            ControlsBlock(
                state = state,
                onSelectCrate = onSelectCrate
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (state.dialogVisible) {
            PauseDialog(
                onResume = onResume,
                onRestart = onRestart,
                onMenu = onBack
            )
        }
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onBack: () -> Unit,
    onPause: () -> Unit
) {
    val timerColor = when {
        state.dayProgress > 0.5f -> Sage
        state.dayProgress > 0.2f -> AmberMid
        else -> DangerRed
    }
    Surface(
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        color = SurfaceCard.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, BorderSoft),
        modifier = Modifier.fillMaxWidth().height(72.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
        ) {
            RoundIconButton(
                imageRes = R.drawable.icon_home,
                description = stringResource(R.string.action_back_hub),
                onClick = onBack
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.stage_label, state.stageIndex),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                MeterBar(
                    progress = state.dayProgress,
                    color = timerColor,
                    barHeight = 6.dp,
                    modifier = Modifier.width(120.dp)
                )
            }
            RoundIconButton(
                imageRes = R.drawable.icon_pause,
                description = stringResource(R.string.action_pause),
                onClick = onPause
            )
        }
    }
}

@Composable
private fun RoundIconButton(
    imageRes: Int,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = SurfaceRaised,
        border = BorderStroke(1.5.dp, BorderSoft),
        shadowElevation = 3.dp,
        modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = description,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun StallGrid(
    state: GameUiState,
    onTapStall: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        repeat(2) { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                repeat(3) { column ->
                    val index = row * 3 + column
                    if (index < state.stalls.size) {
                        val slot = state.stalls[index]
                        StallTile(
                            slot = slot,
                            feedbackToken = if (state.feedbackGoods == slot.goods) {
                                state.feedbackToken
                            } else {
                                0
                            },
                            feedbackCorrect = state.feedbackCorrect,
                            feedbackGain = state.feedbackGain,
                            showTag = state.showTags || state.stageIndex <= 1,
                            onTap = { onTapStall(index) },
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    } else {
                        ExpansionPlot(
                            sorted = state.lifetimeSorted,
                            goal = state.expansionGoal,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpansionPlot(
    sorted: Int,
    goal: Int,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .drawBehind {
                drawRoundRect(
                    color = BorderSoft,
                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                    )
                )
            }
            .padding(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .background(
                        Brush.verticalGradient(listOf(SurfaceCard, SurfaceRaised)),
                        RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                    )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.expansion_title),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.value_fraction, sorted, goal),
                style = MaterialTheme.typography.titleSmall,
                color = Terracotta,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            MeterBar(
                progress = if (goal > 0) sorted.toFloat() / goal.toFloat() else 0f,
                color = Terracotta,
                barHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StatStrip(state: GameUiState) {
    val dash = stringResource(R.string.value_dash)
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(ParchmentDeep.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
    ) {
        StatCard(
            value = if (state.combo > 0) {
                stringResource(R.string.value_combo, state.combo)
            } else {
                dash
            },
            label = stringResource(R.string.stat_combo),
            accent = Terracotta,
            compact = true,
            announce = true,
            modifier = Modifier.weight(1f).fillMaxHeight()
        )
        StatCard(
            value = stringResource(
                R.string.value_fraction,
                state.strikes,
                GameConfig.MAX_STRIKES
            ),
            label = stringResource(R.string.stat_strikes),
            accent = DangerRed,
            compact = true,
            modifier = Modifier.weight(1f).fillMaxHeight()
        )
        StatCard(
            value = if (state.sortedToday > 0) state.sortedToday.toString() else dash,
            label = stringResource(R.string.stat_sorted),
            accent = Sage,
            compact = true,
            announce = true,
            modifier = Modifier.weight(1f).fillMaxHeight()
        )
    }
}

@Composable
private fun ControlsBlock(
    state: GameUiState,
    onSelectCrate: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = SurfaceCard.copy(alpha = 0.92f),
        border = BorderStroke(2.dp, BorderSoft),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth().height(170.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            CrateBelt(
                crates = state.visibleBelt,
                selectedId = state.selectedCrate?.id ?: -1,
                goldenProgress = (
                    state.goldenMillisLeft.toFloat() /
                        GameConfig.GOLDEN_CRATE_WINDOW_MS.toFloat()
                    ).coerceIn(0f, 1f),
                showTag = state.showTags,
                onSelect = onSelectCrate
            )
            if (state.showHints) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.menu_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
