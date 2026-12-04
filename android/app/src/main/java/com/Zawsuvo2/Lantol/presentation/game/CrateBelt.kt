package com.Zawsuvo2.Lantol.presentation.game

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.GoldStar
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.Terracotta
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.MeterBar
import com.Zawsuvo2.Lantol.core.ui.SpriteIcon
import com.Zawsuvo2.Lantol.domain.model.Crate

@Composable
fun CrateBelt(
    crates: List<Crate>,
    selectedId: Int,
    goldenProgress: Float,
    showTag: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "beltLoop")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cratePulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp)
            .background(BorderSoft.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            crates.forEach { crate ->
                val active = crate.id == selectedId
                CrateChip(
                    crate = crate,
                    active = active,
                    pulse = pulse,
                    goldenProgress = goldenProgress,
                    showTag = showTag,
                    onSelect = { onSelect(crate.id) }
                )
            }
        }
    }
}

@Composable
private fun CrateChip(
    crate: Crate,
    active: Boolean,
    pulse: Float,
    goldenProgress: Float,
    showTag: Boolean,
    onSelect: () -> Unit
) {
    val label = stringResource(GoodsVisuals.label(crate.goods))
    val stateLabel = if (active) {
        stringResource(R.string.state_selected)
    } else {
        stringResource(R.string.state_queued)
    }
    val ring = when {
        crate.golden -> GoldStar
        active -> Terracotta.copy(alpha = pulse)
        else -> BorderSoft
    }
    Box(contentAlignment = Alignment.BottomCenter) {
        Surface(
            onClick = onSelect,
            shape = CircleShape,
            color = SurfaceCard,
            border = BorderStroke(if (active || crate.golden) 3.dp else 1.5.dp, ring),
            shadowElevation = if (active) 6.dp else 2.dp,
            modifier = Modifier
                .size(if (active) 64.dp else 56.dp)
                .offset(y = if (active) (-10).dp else 0.dp)
                .scale(if (active) 1.04f else 1f)
                .semantics { stateDescription = stateLabel }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.background(
                    Brush.verticalGradient(listOf(SurfaceCard, SurfaceRaised))
                )
            ) {
                SpriteIcon(
                    spriteRes = GoodsVisuals.sprite(crate.goods),
                    size = 40.dp,
                    description = label,
                    letterTag = if (showTag) {
                        stringResource(GoodsVisuals.tag(crate.goods))
                    } else {
                        null
                    }
                )
            }
        }
        if (crate.golden && goldenProgress > 0f) {
            MeterBar(
                progress = goldenProgress,
                color = GoldStar,
                barHeight = 4.dp,
                modifier = Modifier.size(width = 48.dp, height = 4.dp)
            )
        }
    }
}
