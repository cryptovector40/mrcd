package com.Zawsuvo2.Lantol.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
import com.Zawsuvo2.Lantol.core.theme.DangerRed
import com.Zawsuvo2.Lantol.core.theme.Sage
import com.Zawsuvo2.Lantol.core.theme.SurfaceCard
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.Terracotta
import com.Zawsuvo2.Lantol.core.theme.TextOnDark
import com.Zawsuvo2.Lantol.core.theme.TextPrimary
import com.Zawsuvo2.Lantol.core.theme.TextSecondary
import com.Zawsuvo2.Lantol.core.theme.TextTertiary
import com.Zawsuvo2.Lantol.core.ui.GlassCard
import com.Zawsuvo2.Lantol.core.ui.GoodsVisuals
import com.Zawsuvo2.Lantol.core.ui.ScreenBackground
import com.Zawsuvo2.Lantol.core.ui.ScreenHeader
import com.Zawsuvo2.Lantol.core.ui.SecondaryButton
import com.Zawsuvo2.Lantol.domain.model.MarketPace
import com.Zawsuvo2.Lantol.presentation.dialog.ConfirmResetDialog

@Composable
fun SettingsPanel(onMenu: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel: SettingsViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    SettingsContent(
        state = state,
        onPace = viewModel::selectPace,
        onTags = viewModel::toggleLetterTags,
        onHints = viewModel::toggleControlHints,
        onAskReset = viewModel::askReset,
        onCancelReset = viewModel::cancelReset,
        onConfirmReset = viewModel::confirmReset,
        onMenu = onMenu,
        modifier = modifier
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onPace: (MarketPace) -> Unit,
    onTags: (Boolean) -> Unit,
    onHints: (Boolean) -> Unit,
    onAskReset: () -> Unit,
    onCancelReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            0f to SurfaceRaised.copy(alpha = 0.95f),
            0.5f to BackgroundBase.copy(alpha = 0.88f),
            1f to SurfaceCard.copy(alpha = 0.95f)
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
                title = stringResource(R.string.settings_header),
                subtitle = stringResource(R.string.settings_subtitle)
            )
            Spacer(modifier = Modifier.height(16.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(
                        text = stringResource(R.string.settings_pace),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.settings_pace_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MarketPace.entries.forEach { pace ->
                            PaceChip(
                                label = stringResource(GoodsVisuals.paceLabel(pace)),
                                selected = state.settings.pace == pace,
                                onClick = { onPace(pace) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            ToggleRow(
                title = stringResource(R.string.settings_tags),
                hint = stringResource(R.string.settings_tags_hint),
                checked = state.settings.letterTags,
                onChange = onTags
            )
            Spacer(modifier = Modifier.height(12.dp))
            ToggleRow(
                title = stringResource(R.string.settings_hints),
                hint = stringResource(R.string.settings_hints_hint),
                checked = state.settings.controlHints,
                onChange = onHints
            )

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                onClick = onAskReset,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_reset),
                    style = MaterialTheme.typography.labelLarge,
                    color = DangerRed
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.disclaimer_settings),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.action_menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (state.confirmReset) {
            ConfirmResetDialog(onConfirm = onConfirmReset, onCancel = onCancelReset)
        }
    }
}

@Composable
private fun PaceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stateLabel = if (selected) {
        stringResource(R.string.state_selected)
    } else {
        stringResource(R.string.state_queued)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Terracotta else SurfaceCard.copy(alpha = 0.85f),
        border = BorderStroke(1.5.dp, if (selected) Terracotta else BorderSoft),
        modifier = modifier.height(52.dp).semantics { stateDescription = stateLabel }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) TextOnDark else TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    hint: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    val stateLabel = if (checked) {
        stringResource(R.string.state_on)
    } else {
        stringResource(R.string.state_off)
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TextOnDark,
                    checkedTrackColor = Sage,
                    uncheckedThumbColor = TextTertiary,
                    uncheckedTrackColor = SurfaceRaised
                ),
                modifier = Modifier.semantics { stateDescription = stateLabel }
            )
        }
    }
}
