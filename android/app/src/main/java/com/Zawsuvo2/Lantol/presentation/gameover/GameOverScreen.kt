package com.Zawsuvo2.Lantol.presentation.gameover

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.core.di.ServiceLocator
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.Dusk500
import com.Zawsuvo2.Lantol.core.theme.Dusk700
import com.Zawsuvo2.Lantol.core.theme.Dusk900
import com.Zawsuvo2.Lantol.core.theme.GoldStar
import com.Zawsuvo2.Lantol.core.theme.Sage
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.Terracotta
import com.Zawsuvo2.Lantol.core.theme.TextOnDark
import com.Zawsuvo2.Lantol.core.theme.TextPrimary
import com.Zawsuvo2.Lantol.core.theme.TextTertiary
import com.Zawsuvo2.Lantol.core.ui.EmptyStateMessage
import com.Zawsuvo2.Lantol.core.ui.GlassCard
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.PrimaryButton
import com.Zawsuvo2.Lantol.core.ui.ScreenBackground
import com.Zawsuvo2.Lantol.core.ui.SecondaryButton
import com.Zawsuvo2.Lantol.core.ui.SpriteIcon
import com.Zawsuvo2.Lantol.core.ui.StatCard
import com.Zawsuvo2.Lantol.domain.model.DayOutcome
import com.Zawsuvo2.Lantol.domain.model.Goods

@Composable
fun GameOverScreen(
    onPlayAgain: (Int) -> Unit,
    onLevels: () -> Unit,
    onMenu: () -> Unit,
    onCollection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    GameOverContent(
        state = state,
        onPlayAgain = { onPlayAgain(state.stageIndex) },
        onLevels = onLevels,
        onMenu = onMenu,
        onCollection = onCollection,
        modifier = modifier
    )
}

@Composable
private fun GameOverContent(
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onLevels: () -> Unit,
    onMenu: () -> Unit,
    onCollection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val overlay = if (state.won) {
        Brush.verticalGradient(
            0f to SurfaceCard.copy(alpha = 0.92f),
            0.5f to Sage.copy(alpha = 0.35f),
            1f to SurfaceRaised.copy(alpha = 0.92f)
        )
    } else {
        Brush.verticalGradient(
            0f to Dusk700.copy(alpha = 0.90f),
            0.5f to Dusk500.copy(alpha = 0.80f),
            1f to Dusk900.copy(alpha = 0.94f)
        )
    }
    val headlineColor = if (state.won) TextPrimary else TextOnDark
    val headline = when {
        state.outcome == DayOutcome.TAKINGS -> stringResource(R.string.result_takings)
        state.outcome == DayOutcome.STALL_SHUT -> stringResource(R.string.result_stall_shut)
        else -> stringResource(R.string.result_market_closed)
    }

    ScreenBackground(overlay = overlay, modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = headline,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    letterSpacing = 2.sp
                ),
                color = headlineColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(14.dp))
            StarRow(stars = state.stars)
            Spacer(modifier = Modifier.height(20.dp))
            ReportCard(state = state)

            if (state.unlockedGoods != null && state.unlockedTier != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    onClick = onCollection,
                    shape = RoundedCornerShape(16.dp),
                    color = Sage.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, Sage),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_collection),
                            contentDescription = null,
                            tint = Sage,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = stringResource(
                                R.string.unlock_banner,
                                stringResource(GoodsVisuals.tierLabel(state.unlockedTier)),
                                stringResource(GoodsVisuals.label(state.unlockedGoods))
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.won) TextPrimary else TextOnDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            GoodsBreakdown(state = state)

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.seed_line, state.seed),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                text = stringResource(R.string.cta_play_again),
                onClick = onPlayAgain,
                height = 72.dp,
                corner = 20.dp,
                textStyle = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton(
                    text = stringResource(R.string.nav_levels),
                    onClick = onLevels,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.action_menu),
                    onClick = onMenu,
                    leadingImage = R.drawable.icon_home,
                    leadingDescription = null,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun StarRow(stars: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(3) { index ->
            val pop = remember { Animatable(0.6f) }
            LaunchedEffect(stars) {
                pop.snapTo(0.6f)
                pop.animateTo(1.15f, tween(durationMillis = 180, delayMillis = index * 120))
                pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 700f))
            }
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                tint = if (index < stars) GoldStar else BorderSoft.copy(alpha = 0.6f),
                modifier = Modifier.size(34.dp).scale(pop.value)
            )
        }
    }
}

@Composable
private fun GoodsBreakdown(state: GameOverUiState) {
    val sorted = Goods.entries.filter { (state.sortedByGoods[it] ?: 0) > 0 }
    if (sorted.size < 2) return
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 10.dp)
        ) {
            Text(
                text = stringResource(R.string.result_breakdown),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                sorted.forEach { goods ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SpriteIcon(
                            spriteRes = GoodsVisuals.sprite(goods),
                            size = 38.dp,
                            description = stringResource(GoodsVisuals.label(goods))
                        )
                        Text(
                            text = (state.sortedByGoods[goods] ?: 0).toString(),
                            style = MaterialTheme.typography.titleSmall,
                            color = Terracotta
                        )
                    }
                }
            }
        }
    }
}

private data class ReportEntry(val value: String, val label: String, val accent: Color)

@Composable
private fun ReportCard(state: GameOverUiState) {
    val sortedValue = state.sortedToday.toString()
    val sortedLabel = stringResource(R.string.stat_crates_sorted)
    val comboValue = stringResource(R.string.value_combo, state.bestCombo)
    val comboLabel = stringResource(R.string.stat_best_combo)
    val ordersValue = stringResource(
        R.string.value_fraction,
        state.cardsFilled,
        state.cardsTotal
    )
    val ordersLabel = stringResource(R.string.stat_orders_filled)
    val coinsValue = stringResource(
        R.string.value_gain,
        GoodsVisuals.formatCoins(state.coinsEarned)
    )
    val coinsLabel = stringResource(R.string.stat_coins_earned)
    val emptyLine = stringResource(R.string.result_empty)

    val entries = listOfNotNull(
        if (state.sortedToday > 0) ReportEntry(sortedValue, sortedLabel, Sage) else null,
        if (state.bestCombo > 0) ReportEntry(comboValue, comboLabel, Terracotta) else null,
        if (state.cardsFilled > 0) ReportEntry(ordersValue, ordersLabel, GoldStar) else null,
        if (state.coinsEarned > 0) ReportEntry(coinsValue, coinsLabel, Terracotta) else null
    )

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            if (entries.size < 2) {
                EmptyStateMessage(line = emptyLine)
            } else {
                entries.chunked(2).forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    ) {
                        pair.forEach { entry ->
                            StatCard(
                                value = entry.value,
                                label = entry.label,
                                accent = entry.accent,
                                modifier = Modifier.weight(1f).height(76.dp)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
