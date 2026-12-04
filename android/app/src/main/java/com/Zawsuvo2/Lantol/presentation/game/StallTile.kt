package com.Zawsuvo2.Lantol.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.DangerRed
import com.Zawsuvo2.Lantol.core.theme.Sage
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.TerracottaDark
import com.Zawsuvo2.Lantol.core.theme.TextPrimary
import com.Zawsuvo2.Lantol.core.theme.TextTertiary
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.SpriteIcon
import kotlinx.coroutines.launch

@Composable
fun StallTile(
    slot: StallSlot,
    feedbackToken: Int,
    feedbackCorrect: Boolean,
    feedbackGain: Int,
    showTag: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }
    val sageFlash = remember { Animatable(0f) }
    val redFlash = remember { Animatable(0f) }
    val tokenRise = remember { Animatable(0f) }

    LaunchedEffect(feedbackToken) {
        if (feedbackToken == 0) return@LaunchedEffect
        if (feedbackCorrect) {
            launch {
                sageFlash.snapTo(0.30f)
                sageFlash.animateTo(0f, tween(620))
            }
            launch {
                tokenRise.snapTo(0f)
                tokenRise.animateTo(1f, tween(700))
            }
            scale.animateTo(1.06f, tween(130))
            scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 600f))
        } else {
            launch {
                redFlash.snapTo(1f)
                redFlash.animateTo(0f, tween(420))
            }
            repeat(3) {
                shake.animateTo(8f, tween(52))
                shake.animateTo(-8f, tween(52))
            }
            shake.animateTo(0f, tween(40))
        }
    }

    val label = stringResource(GoodsVisuals.label(slot.goods))
    val stateLabel = if (slot.locked) {
        stringResource(R.string.state_locked)
    } else {
        stringResource(R.string.state_open)
    }

    Surface(
        onClick = onTap,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceRaised,
        border = BorderStroke(
            2.dp,
            if (redFlash.value > 0f) DangerRed else TerracottaDark.copy(alpha = 0.55f)
        ),
        shadowElevation = 4.dp,
        modifier = modifier
            .offset(x = shake.value.dp)
            .scale(scale.value)
            .semantics { stateDescription = stateLabel }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(SurfaceRaised, BorderSoft))
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(Brush.verticalGradient(listOf(SurfaceCard, SurfaceRaised)))
            )
            if (sageFlash.value > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Sage.copy(alpha = sageFlash.value))
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp)
                    .alpha(if (slot.locked) 0.45f else 1f)
            ) {
                SpriteIcon(
                    spriteRes = GoodsVisuals.sprite(slot.goods),
                    size = 60.dp,
                    description = label,
                    letterTag = if (showTag) stringResource(GoodsVisuals.tag(slot.goods)) else null
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (slot.locked) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Text(
                        text = stringResource(R.string.stall_locked_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(16.dp)
                    .background(Brush.verticalGradient(listOf(SurfaceCard, SurfaceRaised)))
            )
            if (tokenRise.value > 0f && tokenRise.value < 1f && feedbackGain > 0) {
                Text(
                    text = stringResource(R.string.score_token, feedbackGain),
                    style = MaterialTheme.typography.titleSmall,
                    color = Sage,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-28 * tokenRise.value).dp)
                        .alpha(1f - tokenRise.value)
                )
            }
        }
    }
}
