package com.Zawsuvo2.Lantol.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.core.di.ServiceLocator
import com.Zawsuvo2.Lantol.core.theme.BackgroundBase
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.GoldStar
import com.Zawsuvo2.Lantol.core.theme.Sage
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.Terracotta
import com.Zawsuvo2.Lantol.core.theme.TextPrimary
import com.Zawsuvo2.Lantol.core.theme.TextSecondary
import com.Zawsuvo2.Lantol.core.theme.TextTertiary
import com.Zawsuvo2.Lantol.core.ui.GlassCard
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.PrimaryButton
import com.Zawsuvo2.Lantol.core.ui.ScreenBackground
import com.Zawsuvo2.Lantol.core.ui.ScreenHeader
import com.Zawsuvo2.Lantol.core.ui.SecondaryButton
import com.Zawsuvo2.Lantol.core.ui.SpriteIcon
import com.Zawsuvo2.Lantol.core.ui.StatCard
import com.Zawsuvo2.Lantol.domain.model.Goods

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    MenuContent(
        state = state,
        onPlay = { onPlay(state.stageIndex) },
        onLevels = onLevels,
        onCollection = onCollection,
        onMissions = onMissions,
        onTutorial = onTutorial,
        onSettings = onSettings,
        modifier = modifier
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onLevels: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "menuLoop")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweep"
    )

    ScreenBackground(
        overlay = Brush.verticalGradient(
            0f to BackgroundBase.copy(alpha = 0.93f),
            0.5f to SurfaceCard.copy(alpha = 0.88f),
            1f to SurfaceRaised.copy(alpha = 0.94f)
        ),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Terracotta.copy(alpha = 0.10f), Color.Transparent)
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 44.dp)
                .alpha(0.20f)
        ) {
            repeat(6) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderSoft)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            ScreenHeader(
                title = stringResource(R.string.brand_title),
                coins = stringResource(
                    R.string.coin_badge,
                    GoodsVisuals.formatCoins(state.coins)
                ),
                coinsDescription = stringResource(R.string.coin_badge_description),
                showLogo = true,
                logoDescription = stringResource(R.string.logo_description)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.menu_tagline, state.stageIndex),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            HeroShelf(modifier = Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    value = stringResource(
                        R.string.value_fraction,
                        state.stallsOpen,
                        state.stallsTotal
                    ),
                    label = stringResource(R.string.stat_stalls),
                    accent = Sage,
                    modifier = Modifier.weight(1f).height(84.dp)
                )
                StatCard(
                    value = GoodsVisuals.formatCoins(state.coins),
                    label = stringResource(R.string.stat_takings),
                    accent = Terracotta,
                    modifier = Modifier.weight(1f).height(84.dp)
                )
                if (state.bestScore > 0) {
                    StatCard(
                        value = state.bestScore.toString(),
                        label = stringResource(R.string.stat_best_day),
                        accent = GoldStar,
                        modifier = Modifier.weight(1f).height(84.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NavTile(
                    iconRes = R.drawable.ic_levels,
                    caption = stringResource(R.string.nav_levels),
                    sub = stringResource(R.string.nav_levels_sub, state.stageIndex),
                    accent = Terracotta,
                    onClick = onLevels,
                    modifier = Modifier.weight(1f)
                )
                NavTile(
                    iconRes = R.drawable.ic_collection,
                    caption = stringResource(R.string.nav_collection),
                    sub = stringResource(
                        R.string.value_fraction,
                        state.collected,
                        state.collectedTotal
                    ),
                    accent = Sage,
                    onClick = onCollection,
                    modifier = Modifier.weight(1f)
                )
                NavTile(
                    iconRes = R.drawable.ic_missions,
                    caption = stringResource(R.string.nav_missions),
                    sub = stringResource(R.string.nav_missions_sub, state.activeMissions),
                    accent = GoldStar,
                    onClick = onMissions,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.menu_hint),
                style = MaterialTheme.typography.labelMedium,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            PrimaryButton(
                text = stringResource(R.string.cta_play),
                onClick = onPlay,
                height = 96.dp,
                corner = 22.dp,
                iconRes = R.drawable.ic_play,
                textStyle = MaterialTheme.typography.headlineSmall,
                highlight = sweep,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton(
                    text = stringResource(R.string.nav_tutorial),
                    onClick = onTutorial,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.nav_settings),
                    onClick = onSettings,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.disclaimer_long),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            )
        }
    }
}

@Composable
private fun HeroShelf(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Terracotta.copy(alpha = 0.16f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(104.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            GlassCard(corner = 18.dp, elevation = 3.dp) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.menu_shelf_title),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Goods.entries.forEach { goods ->
                            SpriteIcon(
                                spriteRes = GoodsVisuals.sprite(goods),
                                size = 40.dp,
                                description = stringResource(GoodsVisuals.label(goods))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTile(
    iconRes: Int,
    caption: String,
    sub: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard.copy(alpha = 0.90f),
        border = BorderStroke(1.5.dp, BorderSoft),
        shadowElevation = 4.dp,
        modifier = modifier.height(112.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center
            )
        }
    }
}
