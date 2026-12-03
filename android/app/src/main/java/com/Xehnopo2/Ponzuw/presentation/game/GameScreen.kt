package com.Xehnopo2.Ponzuw.presentation.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.core.config.groupedNumber
import com.Xehnopo2.Ponzuw.core.di.ServiceLocator
import com.Xehnopo2.Ponzuw.core.theme.Carnelian
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.Lapis
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.core.theme.RimSoft
import com.Xehnopo2.Ponzuw.core.theme.Sand
import com.Xehnopo2.Ponzuw.core.theme.SurfaceDeep
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised
import com.Xehnopo2.Ponzuw.core.theme.SurfaceWarm
import com.Xehnopo2.Ponzuw.core.theme.TextMuted
import com.Xehnopo2.Ponzuw.core.theme.TextSecondary
import com.Xehnopo2.Ponzuw.core.ui.CrackPips
import com.Xehnopo2.Ponzuw.core.ui.PrimaryButton
import com.Xehnopo2.Ponzuw.core.ui.ProgressBarThin
import com.Xehnopo2.Ponzuw.core.ui.SecondaryButton
import com.Xehnopo2.Ponzuw.core.ui.StoneSurface
import com.Xehnopo2.Ponzuw.core.ui.TempleBackdrop
import com.Xehnopo2.Ponzuw.domain.model.StageResult
import com.Xehnopo2.Ponzuw.presentation.dialog.ConfirmDialog
import com.Xehnopo2.Ponzuw.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    epoch: Int,
    onFinished: (StageResult) -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(epoch) {
        viewModel.beginStage(epoch)
    }
    LaunchedEffect(Unit) {
        viewModel.finished.collect { onFinished(it) }
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.pause() }
    }
    GameContent(
        state = state,
        onTap = viewModel::onChamberTap,
        onAttune = viewModel::attune,
        onReset = viewModel::requestReset,
        onResetConfirm = viewModel::resetStage,
        onResetDismiss = viewModel::dismissReset,
        onEnterGate = viewModel::enterGate,
        onPause = { viewModel.togglePause(true) },
        onResume = { viewModel.togglePause(false) },
        onRestart = {
            viewModel.togglePause(false)
            viewModel.restartStage()
        },
        onMenu = onMenu
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onTap: (Int, Int) -> Unit,
    onAttune: () -> Unit,
    onReset: () -> Unit,
    onResetConfirm: () -> Unit,
    onResetDismiss: () -> Unit,
    onEnterGate: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "gameLoop")
    val sandPulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sandPulse"
    )
    val cracksLeft = GameConfig.MAX_CRACKS - state.cracks
    val crackDescription = stringResource(R.string.cd_cracks_left, cracksLeft)
    val sandDescription = stringResource(R.string.cd_sand_left, (state.sandLeftMs / 1000L).toInt())

    Box(modifier = Modifier.fillMaxSize().background(Obsidian)) {
        TempleBackdrop(
            overlay = listOf(
                Obsidian.copy(alpha = 0.82f),
                SurfaceWarm.copy(alpha = 0.74f),
                Obsidian.copy(alpha = 0.88f)
            ),
            artAlpha = 0.55f,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .background(Obsidian.copy(alpha = 0.55f))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceRaised)
                        .border(BorderStroke(1.dp, RimSoft), RoundedCornerShape(14.dp))
                        .clickable(onClick = onPause),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_pause),
                        contentDescription = stringResource(R.string.cd_pause),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Text(
                        text = stringResource(R.string.stage_label, state.stageIndex + 1),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = stringResource(R.string.move_seals_label, state.movesLeft),
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldLight
                    )
                }
                CrackPips(
                    used = state.cracks,
                    max = GameConfig.MAX_CRACKS,
                    description = crackDescription
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProgressBarThin(
                    fraction = state.sandFraction,
                    accent = if (state.sandFraction < 0.2f) Carnelian else Sand,
                    thickness = 8,
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (state.sandFraction < 0.2f) sandPulse else 1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (index in 0 until GameConfig.SHIFT_INTERVAL_MOVES) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    if (index < state.movesToShift) Gold else TextMuted.copy(alpha = 0.3f),
                                    CircleShape
                                )
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sandDescription,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    text = stringResource(R.string.score_label, groupedNumber(state.score)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                TempleBoard(state = state, onTap = onTap)
                if (state.banner != BannerKind.NONE) {
                    BannerText(state = state)
                }
            }

            Text(
                text = if (state.gateOpen) {
                    stringResource(R.string.hint_route_open)
                } else {
                    stringResource(R.string.hint_tap_rotate)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (state.gateOpen) GoldLight else TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )

            StoneSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(76.dp),
                shape = RoundedCornerShape(22.dp),
                fill = SurfaceDeep,
                rim = RimSoft,
                elevation = 18.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.gateOpen) {
                        PrimaryButton(
                            text = stringResource(R.string.open_gate),
                            onClick = onEnterGate,
                            heightDp = 54,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        SecondaryButton(
                            text = stringResource(R.string.attune_label, state.attuneLeft),
                            onClick = onAttune,
                            enabled = state.attuneLeft > 0 && state.selected >= 0,
                            leadingPainter = painterResource(R.drawable.sprite_3),
                            leadingDescription = stringResource(R.string.seal_eye),
                            accent = GoldLight,
                            heightDp = 52,
                            modifier = Modifier.weight(1.3f)
                        )
                        SecondaryButton(
                            text = stringResource(R.string.reset),
                            onClick = onReset,
                            enabled = state.movesLeft > 3,
                            accent = Lapis,
                            heightDp = 52,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (state.paused) {
            PauseDialog(onResume = onResume, onRestart = onRestart, onMenu = onMenu)
        }
        if (state.confirmReset) {
            ConfirmDialog(
                title = stringResource(R.string.reset),
                message = stringResource(R.string.reset_stage_body),
                confirmText = stringResource(R.string.reset),
                onConfirm = onResetConfirm,
                onDismiss = onResetDismiss
            )
        }
    }
}

@Composable
private fun BannerText(state: GameUiState) {
    var raised by remember { mutableStateOf(false) }
    LaunchedEffect(state.banner) {
        raised = true
    }
    val pop by animateFloatAsState(
        targetValue = if (raised) 1f else 0.7f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "bannerPop"
    )
    val label = when (state.banner) {
        BannerKind.BLESSING -> stringResource(R.string.banner_blessing, state.bannerValue)
        BannerKind.SHIFT -> stringResource(R.string.banner_shift)
        BannerKind.GATE -> stringResource(R.string.banner_gate)
        BannerKind.NONE -> stringResource(R.string.banner_shift)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .graphicsLayer {
                scaleX = pop
                scaleY = pop
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Obsidian.copy(alpha = 0.0f),
                        Obsidian.copy(alpha = 0.92f),
                        Obsidian.copy(alpha = 0.0f)
                    )
                )
            )
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium,
            color = GoldLight,
            textAlign = TextAlign.Center
        )
    }
}
