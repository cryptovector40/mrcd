package com.Zawsuvo2.Lantol.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.TextSecondary

@Composable
fun SpriteIcon(
    spriteRes: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    description: String? = null,
    letterTag: String? = null,
    dimmed: Boolean = false
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(spriteRes),
            contentDescription = description,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size).alpha(if (dimmed) 0.16f else 1f)
        )
        if (letterTag != null) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = SurfaceCard.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, BorderSoft),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = letterTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}
