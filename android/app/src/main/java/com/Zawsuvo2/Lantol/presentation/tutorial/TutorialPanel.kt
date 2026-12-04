package com.Zawsuvo2.Lantol.presentation.tutorial

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.core.di.ServiceLocator
import com.Zawsuvo2.Lantol.core.theme.BackgroundBase
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.Terracotta
import com.Zawsuvo2.Lantol.core.theme.TextPrimary
import com.Zawsuvo2.Lantol.core.theme.TextSecondary
import com.Zawsuvo2.Lantol.core.ui.GlassCard
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.PrimaryButton
import com.Zawsuvo2.Lantol.core.ui.ScreenBackground
import com.Zawsuvo2.Lantol.core.ui.ScreenHeader
import com.Zawsuvo2.Lantol.core.ui.SecondaryButton
import com.Zawsuvo2.Lantol.core.ui.SpriteIcon
import com.Zawsuvo2.Lantol.domain.model.Goods

@Composable
fun TutorialPanel(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel: TutorialViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    TutorialContent(
        state = state,
        onNext = viewModel::next,
        onPrevious = viewModel::previous,
        onClose = {
            viewModel.complete()
            onClose()
        },
        modifier = modifier
    )
}

@Composable
private fun TutorialContent(
    state: TutorialUiState,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titles = listOf(
        stringResource(R.string.tutorial_title_1),
        stringResource(R.string.tutorial_title_2),
        stringResource(R.string.tutorial_title_3),
        stringResource(R.string.tutorial_title_4)
    )
    val bodies = listOf(
        stringResource(R.string.tutorial_body_1),
        stringResource(R.string.tutorial_body_2),
        stringResource(R.string.tutorial_body_3),
        stringResource(R.string.tutorial_body_4)
    )
    val sprites = listOf(
        listOf(Goods.FRUIT, Goods.BREAD, Goods.FISH),
        listOf(Goods.BREAD, Goods.FLOWERS),
        listOf(Goods.FISH, Goods.POTTERY),
        listOf(Goods.FRUIT, Goods.POTTERY, Goods.FLOWERS)
    )

    ScreenBackground(
        overlay = Brush.verticalGradient(
            0f to BackgroundBase.copy(alpha = 0.95f),
            0.6f to SurfaceCard.copy(alpha = 0.90f),
            1f to SurfaceRaised.copy(alpha = 0.95f)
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
                title = stringResource(R.string.tutorial_header),
                subtitle = stringResource(R.string.tutorial_subtitle)
            )
            Spacer(modifier = Modifier.height(20.dp))

            Crossfade(
                targetState = state.step,
                animationSpec = tween(250),
                label = "tutorialStep"
            ) { step ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(18.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            sprites[step].forEach { goods ->
                                SpriteIcon(
                                    spriteRes = GoodsVisuals.sprite(goods),
                                    size = 64.dp,
                                    description = stringResource(GoodsVisuals.label(goods))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = titles[step],
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = bodies[step],
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(state.total) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == state.step) 10.dp else 6.dp)
                            .background(
                                if (index == state.step) Terracotta else BorderSoft,
                                CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton(
                    text = stringResource(R.string.action_back),
                    onClick = onPrevious,
                    enabled = !state.isFirst,
                    modifier = Modifier.weight(1f)
                )
                if (state.isLast) {
                    PrimaryButton(
                        text = stringResource(R.string.action_close),
                        onClick = onClose,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    PrimaryButton(
                        text = stringResource(R.string.action_next),
                        onClick = onNext,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.action_menu),
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
