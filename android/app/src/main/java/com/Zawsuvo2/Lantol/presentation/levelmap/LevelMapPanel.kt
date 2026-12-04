package com.Zawsuvo2.Lantol.presentation.levelmap

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.core.di.ServiceLocator
import com.Zawsuvo2.Lantol.core.theme.BackgroundBase
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.GoldStar
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.Terracotta
import com.Zawsuvo2.Lantol.core.theme.TextPrimary
import com.Zawsuvo2.Lantol.core.theme.TextTertiary
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.ScreenBackground
import com.Zawsuvo2.Lantol.core.ui.ScreenHeader
import com.Zawsuvo2.Lantol.core.ui.SecondaryButton
import com.Zawsuvo2.Lantol.core.ui.SpriteIcon

@Composable
fun LevelMapPanel(
    onStage: (Int) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: LevelMapViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    LevelMapContent(state = state, onStage = onStage, onMenu = onMenu, modifier = modifier)
}

@Composable
private fun LevelMapContent(
    state: LevelMapUiState,
    onStage: (Int) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "laneLoop")
    val glow by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "nodeGlow"
    )

    ScreenBackground(
        overlay = Brush.verticalGradient(
            0f to SurfaceRaised.copy(alpha = 0.94f),
            0.5f to BackgroundBase.copy(alpha = 0.88f),
            1f to SurfaceCard.copy(alpha = 0.94f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            ScreenHeader(
                title = stringResource(R.string.levelmap_header),
                subtitle = stringResource(
                    R.string.levelmap_stars,
                    state.totalStars,
                    state.maxStars
                )
            )
            Spacer(modifier = Modifier.height(14.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(state.stages, key = { node -> node.index }) { node ->
                    StageRow(node = node, glow = glow, onStage = onStage)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.action_menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StageRow(
    node: StageNode,
    glow: Float,
    onStage: (Int) -> Unit
) {
    val alignLeft = node.index % 2 == 1
    val stateLabel = when {
        !node.unlocked -> stringResource(R.string.state_locked)
        node.current -> stringResource(R.string.state_current)
        else -> stringResource(R.string.state_done)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (!alignLeft) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .background(BorderSoft.copy(alpha = 0.6f))
            )
        }
        Surface(
            onClick = { if (node.unlocked) onStage(node.index) },
            enabled = node.unlocked,
            shape = RoundedCornerShape(20.dp),
            color = if (node.unlocked) SurfaceCard else SurfaceRaised.copy(alpha = 0.6f),
            border = BorderStroke(
                if (node.current) 3.dp else 1.5.dp,
                if (node.current) Terracotta.copy(alpha = glow) else BorderSoft
            ),
            shadowElevation = if (node.unlocked) 4.dp else 0.dp,
            modifier = Modifier
                .width(190.dp)
                .semantics { stateDescription = stateLabel }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.stage_number, node.index),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (node.unlocked) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(3) { starIndex ->
                            Icon(
                                painter = painterResource(R.drawable.ic_star),
                                contentDescription = null,
                                tint = if (starIndex < node.stars) {
                                    GoldStar
                                } else {
                                    BorderSoft
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        node.goods.forEach { goods ->
                            SpriteIcon(
                                spriteRes = GoodsVisuals.sprite(goods),
                                size = 20.dp,
                                description = null
                            )
                        }
                    }
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.stage_locked_hint, node.index - 1),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        if (alignLeft) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .background(BorderSoft.copy(alpha = 0.6f))
            )
        }
    }
}
