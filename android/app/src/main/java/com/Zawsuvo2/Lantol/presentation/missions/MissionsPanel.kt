package com.Zawsuvo2.Lantol.presentation.missions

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawsuvo2.Lantol.R
import com.Zawsuvo2.Lantol.core.di.ServiceLocator
import com.Zawsuvo2.Lantol.core.theme.BackgroundBase
import com.Zawsuvo2.Lantol.core.theme.Sage
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.TextPrimary
import com.Zawsuvo2.Lantol.core.theme.TextTertiary
import com.Zawsuvo2.Lantol.core.ui.EmptyStateMessage
import com.Zawsuvo2.Lantol.core.ui.GlassCard
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.MeterBar
import com.Zawsuvo2.Lantol.core.ui.PrimaryButton
import com.Zawsuvo2.Lantol.core.ui.ScreenBackground
import com.Zawsuvo2.Lantol.core.ui.ScreenHeader
import com.Zawsuvo2.Lantol.core.ui.SecondaryButton
import com.Zawsuvo2.Lantol.domain.model.Mission

@Composable
fun MissionsPanel(onMenu: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel: MissionsViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    MissionsContent(
        state = state,
        onClaim = viewModel::claim,
        onMenu = onMenu,
        modifier = modifier
    )
}

@Composable
private fun MissionsContent(
    state: MissionsUiState,
    onClaim: (Int) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            0f to SurfaceCard.copy(alpha = 0.94f),
            0.5f to BackgroundBase.copy(alpha = 0.86f),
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
                title = stringResource(R.string.missions_header),
                subtitle = stringResource(R.string.nav_missions_sub, state.activeCount),
                coins = stringResource(
                    R.string.coin_badge,
                    GoodsVisuals.formatCoins(state.coins)
                ),
                coinsDescription = stringResource(R.string.coin_badge_description)
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (state.allClaimed) {
                EmptyStateMessage(line = stringResource(R.string.missions_empty))
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.missions.forEachIndexed { index, mission ->
                    MissionCard(
                        mission = mission,
                        onClaim = { onClaim(index) }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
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
private fun MissionCard(mission: Mission, onClaim: () -> Unit) {
    val claimState = when {
        mission.claimed -> stringResource(R.string.state_claimed)
        mission.complete -> stringResource(R.string.state_available)
        else -> stringResource(R.string.state_blocked)
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = if (mission.complete) Sage else TextTertiary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = stringResource(
                        GoodsVisuals.missionLabel(mission.kind),
                        mission.target
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            MeterBar(
                progress = mission.progress.toFloat() / mission.target.toFloat(),
                color = Sage,
                barHeight = 8.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        R.string.value_fraction,
                        mission.progress,
                        mission.target
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextTertiary,
                    modifier = Modifier.weight(1f)
                )
                if (mission.claimed) {
                    Text(
                        text = stringResource(R.string.state_claimed),
                        style = MaterialTheme.typography.labelLarge,
                        color = Sage,
                        modifier = Modifier.semantics { stateDescription = claimState }
                    )
                } else {
                    PrimaryButton(
                        text = stringResource(R.string.action_claim),
                        onClick = onClaim,
                        enabled = mission.complete,
                        height = 48.dp,
                        modifier = Modifier.semantics { stateDescription = claimState }
                    )
                }
            }
        }
    }
}
