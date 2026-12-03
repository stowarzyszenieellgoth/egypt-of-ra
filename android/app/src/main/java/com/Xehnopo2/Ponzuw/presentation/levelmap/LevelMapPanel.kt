package com.Xehnopo2.Ponzuw.presentation.levelmap

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.config.GameConfig
import com.Xehnopo2.Ponzuw.core.di.ServiceLocator
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.core.theme.RimSoft
import com.Xehnopo2.Ponzuw.core.theme.SurfaceDeep
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised
import com.Xehnopo2.Ponzuw.core.theme.SurfaceWarm
import com.Xehnopo2.Ponzuw.core.theme.TextMuted
import com.Xehnopo2.Ponzuw.core.theme.TextSecondary
import com.Xehnopo2.Ponzuw.core.ui.CoinChip
import com.Xehnopo2.Ponzuw.core.ui.ScreenScaffold
import com.Xehnopo2.Ponzuw.core.ui.SecondaryButton
import com.Xehnopo2.Ponzuw.core.ui.StarRow
import androidx.compose.ui.res.painterResource

@Composable
fun LevelMapPanel(
    onStage: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: LevelMapViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }
    LevelMapContent(
        state = state,
        onStage = { index ->
            viewModel.selectStage(index)
            onStage()
        },
        onBuy = viewModel::buyAttune,
        onMenu = onMenu
    )
}

@Composable
private fun LevelMapContent(
    state: LevelMapUiState,
    onStage: (Int) -> Unit,
    onBuy: () -> Unit,
    onMenu: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "mapLoop")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "nodePulse"
    )
    val lockedWord = stringResource(R.string.state_locked)
    val openWord = stringResource(R.string.state_open)

    ScreenScaffold(
        title = stringResource(R.string.level_map_title),
        overlay = listOf(
            Obsidian.copy(alpha = 0.88f),
            SurfaceWarm.copy(alpha = 0.76f)
        ),
        artAlpha = 0.45f,
        trailing = { CoinChip(coins = state.coins) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            for (rowIndex in 0 until 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (colIndex in 0 until 3) {
                        val index = rowIndex * 3 + colIndex
                        if (index >= GameConfig.STAGE_COUNT) continue
                        val unlocked = index < state.unlocked
                        val stars = state.stars.getOrElse(index) { 0 }
                        val current = index == state.unlocked - 1
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(78.dp)
                                    .graphicsLayer {
                                        if (current) {
                                            scaleX = pulse
                                            scaleY = pulse
                                        }
                                    }
                                    .background(
                                        if (current) {
                                            Brush.verticalGradient(listOf(Gold, GoldLight))
                                        } else {
                                            Brush.verticalGradient(listOf(SurfaceRaised, SurfaceDeep))
                                        },
                                        CircleShape
                                    )
                                    .border(
                                        BorderStroke(1.dp, if (unlocked) RimSoft else TextMuted.copy(alpha = 0.3f)),
                                        CircleShape
                                    )
                                    .clickable(enabled = unlocked) { onStage(index) }
                                    .semantics {
                                        stateDescription = if (unlocked) openWord else lockedWord
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (unlocked) {
                                    Text(
                                        text = (index + 1).toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (current) Obsidian else GoldLight
                                    )
                                } else {
                                    PadlockMark(modifier = Modifier.size(26.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            StarRow(earned = stars, total = 3, sizeDp = 8)
                        }
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.attune_owned, state.attuneCharges, state.attuneCap),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (state.canBuy) {
            SecondaryButton(
                text = stringResource(R.string.buy_attune, state.price),
                onClick = onBuy,
                accent = GoldLight,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                text = if (state.attuneCharges >= state.attuneCap) {
                    stringResource(R.string.attune_maxed)
                } else {
                    stringResource(R.string.not_enough_coins)
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp)
            )
        }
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
}

@Composable
private fun PadlockMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val bodyTop = size.height * 0.45f
        drawRoundRect(
            color = TextMuted,
            topLeft = Offset(size.width * 0.18f, bodyTop),
            size = Size(size.width * 0.64f, size.height * 0.42f),
            cornerRadius = CornerRadius(3f * density, 3f * density)
        )
        drawArc(
            color = TextMuted,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width * 0.30f, size.height * 0.20f),
            size = Size(size.width * 0.40f, size.height * 0.46f),
            style = Stroke(width = 3f * density, cap = StrokeCap.Round)
        )
    }
}
