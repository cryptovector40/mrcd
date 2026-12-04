package com.Zawsuvo2.Lantol.presentation.collection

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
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
import com.Zawsuvo2.Lantol.core.theme.Sage
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.TextPrimary
import com.Zawsuvo2.Lantol.core.theme.TextSecondary
import com.Zawsuvo2.Lantol.core.theme.TextTertiary
import com.Zawsuvo2.Lantol.core.ui.EmptyStateMessage
import com.Zawsuvo2.Lantol.core.ui.GlassCard
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.PrimaryButton
import com.Zawsuvo2.Lantol.core.ui.ScreenBackground
import com.Zawsuvo2.Lantol.core.ui.ScreenHeader
import com.Zawsuvo2.Lantol.core.ui.SecondaryButton
import com.Zawsuvo2.Lantol.core.ui.SpriteIcon

@Composable
fun CollectionPanel(onMenu: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel: CollectionViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    CollectionContent(
        state = state,
        onBuy = viewModel::buyStall,
        onMenu = onMenu,
        modifier = modifier
    )
}

@Composable
private fun CollectionContent(
    state: CollectionUiState,
    onBuy: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            0f to BackgroundBase.copy(alpha = 0.94f),
            0.45f to SurfaceCard.copy(alpha = 0.86f),
            1f to SurfaceRaised.copy(alpha = 0.95f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            ScreenHeader(
                title = stringResource(R.string.collection_header),
                subtitle = stringResource(
                    R.string.collection_progress,
                    state.owned,
                    state.total
                ),
                coins = stringResource(
                    R.string.coin_badge,
                    GoodsVisuals.formatCoins(state.coins)
                ),
                coinsDescription = stringResource(R.string.coin_badge_description)
            )
            Spacer(modifier = Modifier.height(14.dp))

            ExpansionCard(state = state, onBuy = onBuy)

            Spacer(modifier = Modifier.height(14.dp))
            if (state.nothingOwned) {
                EmptyStateMessage(line = stringResource(R.string.collection_empty))
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(state.cells, key = { cell -> cell.goods.name + cell.tier.name }) { cell ->
                    CollectionTile(cell = cell)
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
private fun ExpansionCard(state: CollectionUiState, onBuy: () -> Unit) {
    val buyStateLabel = if (state.affordable) {
        stringResource(R.string.state_available)
    } else {
        stringResource(R.string.state_blocked)
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Text(
                text = stringResource(R.string.expansion_card_title),
                style = MaterialTheme.typography.labelMedium,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (state.nextGoods == null || state.nextPrice == null) {
                Text(
                    text = stringResource(R.string.expansion_all_open),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Sage
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SpriteIcon(
                        spriteRes = GoodsVisuals.sprite(state.nextGoods),
                        size = 44.dp,
                        description = stringResource(GoodsVisuals.label(state.nextGoods))
                    )
                    Spacer(modifier = Modifier.size(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(GoodsVisuals.label(state.nextGoods)),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(
                                R.string.coin_badge,
                                GoodsVisuals.formatCoins(state.nextPrice)
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    PrimaryButton(
                        text = stringResource(R.string.action_buy_stall),
                        onClick = onBuy,
                        enabled = state.affordable,
                        height = 48.dp,
                        modifier = Modifier.semantics { stateDescription = buyStateLabel }
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionTile(cell: CollectionCell) {
    val label = stringResource(GoodsVisuals.label(cell.goods))
    val stateLabel = if (cell.owned) {
        stringResource(R.string.state_owned)
    } else {
        stringResource(R.string.state_locked)
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (cell.owned) BackgroundBase else SurfaceRaised.copy(alpha = 0.7f),
        border = BorderStroke(2.dp, if (cell.owned) Sage else BorderSoft),
        modifier = Modifier.height(112.dp).semantics { stateDescription = stateLabel }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(6.dp)
        ) {
            SpriteIcon(
                spriteRes = GoodsVisuals.sprite(cell.goods),
                size = 44.dp,
                description = if (cell.owned) label else null,
                dimmed = !cell.owned
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (cell.owned) {
                Text(
                    text = stringResource(GoodsVisuals.tierLabel(cell.tier)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Sage,
                    textAlign = TextAlign.Center
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.collection_requirement, cell.remaining),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
