package com.Xehnopo2.Ponzuw.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.di.ServiceLocator
import com.Xehnopo2.Ponzuw.core.theme.Carnelian
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.HairlineWhite
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.core.theme.SurfaceInert
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised
import com.Xehnopo2.Ponzuw.core.theme.SurfaceWarm
import com.Xehnopo2.Ponzuw.core.theme.TextMuted
import com.Xehnopo2.Ponzuw.core.theme.TextPrimary
import com.Xehnopo2.Ponzuw.core.theme.TextSecondary
import com.Xehnopo2.Ponzuw.core.ui.ScreenScaffold
import com.Xehnopo2.Ponzuw.core.ui.SecondaryButton
import com.Xehnopo2.Ponzuw.core.ui.StoneSurface
import com.Xehnopo2.Ponzuw.presentation.dialog.ConfirmDialog

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }
    SettingsContent(
        state = state,
        onClockwise = viewModel::setClockwise,
        onHints = viewModel::setHintMarkers,
        onReduced = viewModel::setReducedMotion,
        onConfirm = viewModel::setConfirmActions,
        onWipeRequest = viewModel::requestWipe,
        onWipeConfirm = viewModel::wipe,
        onWipeDismiss = viewModel::dismissWipe,
        onMenu = onMenu
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onClockwise: (Boolean) -> Unit,
    onHints: (Boolean) -> Unit,
    onReduced: (Boolean) -> Unit,
    onConfirm: (Boolean) -> Unit,
    onWipeRequest: () -> Unit,
    onWipeConfirm: () -> Unit,
    onWipeDismiss: () -> Unit,
    onMenu: () -> Unit
) {
    val onWord = stringResource(R.string.state_on)
    val offWord = stringResource(R.string.state_off)
    val clockwiseWord = stringResource(R.string.rotation_clockwise)
    val counterWord = stringResource(R.string.rotation_counter)

    ScreenScaffold(
        title = stringResource(R.string.settings),
        overlay = listOf(
            Obsidian.copy(alpha = 0.91f),
            SurfaceWarm.copy(alpha = 0.80f)
        ),
        artAlpha = 0.36f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OptionRow(
                title = stringResource(R.string.option_rotation),
                caption = if (state.settings.clockwise) clockwiseWord else counterWord,
                checked = state.settings.clockwise,
                stateText = if (state.settings.clockwise) clockwiseWord else counterWord,
                onChange = onClockwise
            )
            OptionRow(
                title = stringResource(R.string.option_hints),
                caption = stringResource(R.string.option_hints_caption),
                checked = state.settings.hintMarkers,
                stateText = if (state.settings.hintMarkers) onWord else offWord,
                onChange = onHints
            )
            OptionRow(
                title = stringResource(R.string.option_reduced_motion),
                caption = stringResource(R.string.option_reduced_motion_caption),
                checked = state.settings.reducedMotion,
                stateText = if (state.settings.reducedMotion) onWord else offWord,
                onChange = onReduced
            )
            OptionRow(
                title = stringResource(R.string.option_confirm),
                caption = stringResource(R.string.option_confirm_caption),
                checked = state.settings.confirmActions,
                stateText = if (state.settings.confirmActions) onWord else offWord,
                onChange = onConfirm
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onWipeRequest,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Carnelian),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = stringResource(R.string.reset_progress),
                    style = MaterialTheme.typography.labelSmall,
                    color = Carnelian
                )
            }
            if (state.wiped) {
                Text(
                    text = stringResource(R.string.progress_wiped),
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Text(
            text = stringResource(R.string.disclaimer),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        SecondaryButton(
            text = stringResource(R.string.menu),
            onClick = onMenu,
            leadingPainter = painterResource(R.drawable.icon_home),
            leadingDescription = stringResource(R.string.cd_home),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(18.dp))
    }

    if (state.confirmWipe) {
        ConfirmDialog(
            title = stringResource(R.string.reset_progress),
            message = stringResource(R.string.reset_progress_body),
            confirmText = stringResource(R.string.reset_progress),
            onConfirm = onWipeConfirm,
            onDismiss = onWipeDismiss
        )
    }
}

@Composable
private fun OptionRow(
    title: String,
    caption: String,
    checked: Boolean,
    stateText: String,
    onChange: (Boolean) -> Unit
) {
    StoneSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .semantics { stateDescription = stateText },
        shape = RoundedCornerShape(16.dp),
        fill = SurfaceRaised,
        rim = HairlineWhite,
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Obsidian,
                    checkedTrackColor = Gold,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = SurfaceInert
                )
            )
        }
    }
}
