package com.Zawsuvo2.Lantol.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised

@Composable
fun MeterBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    track: Color = SurfaceRaised,
    barHeight: Dp = 6.dp
) {
    val fraction = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(barHeight)
            .background(track, RoundedCornerShape(barHeight / 2)),
        contentAlignment = Alignment.CenterStart
    ) {
        if (fraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(color, RoundedCornerShape(barHeight / 2))
            )
        }
    }
}
