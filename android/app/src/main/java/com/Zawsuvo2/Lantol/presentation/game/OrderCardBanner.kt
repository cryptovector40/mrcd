package com.Zawsuvo2.Lantol.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.Sage
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.Terracotta
import com.Zawsuvo2.Lantol.core.theme.TextSecondary
import com.Zawsuvo2.Lantol.core.theme.TextTertiary
import com.Zawsuvo2.Lantol.core.ui.GlassCard
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.MeterBar
import com.Zawsuvo2.Lantol.core.ui.SpriteIcon
import com.Zawsuvo2.Lantol.domain.model.OrderCard

@Composable
fun OrderCardBanner(
    card: OrderCard?,
    index: Int,
    total: Int,
    progress: Float,
    modifier: Modifier = Modifier
) {
    GlassCard(
        corner = 16.dp,
        elevation = 4.dp,
        modifier = modifier.fillMaxWidth().height(118.dp).rotate(-1.2f)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = stringResource(R.string.order_caption, index, total),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (card == null) {
                Text(
                    text = stringResource(R.string.order_all_done),
                    style = MaterialTheme.typography.labelMedium,
                    color = Sage
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    card.quotas.forEach { quota ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (quota.done) {
                                Sage.copy(alpha = 0.22f)
                            } else {
                                SurfaceCard.copy(alpha = 0.9f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (quota.done) Sage else BorderSoft
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                SpriteIcon(
                                    spriteRes = GoodsVisuals.sprite(quota.goods),
                                    size = 28.dp,
                                    description = stringResource(GoodsVisuals.label(quota.goods))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        R.string.value_fraction,
                                        quota.filled,
                                        quota.target
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (quota.done) Sage else TextSecondary
                                )
                                if (quota.done) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.mark_check),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Sage
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            MeterBar(
                progress = progress,
                color = Terracotta,
                barHeight = 3.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
