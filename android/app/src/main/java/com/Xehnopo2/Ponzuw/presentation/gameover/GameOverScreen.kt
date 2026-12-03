package com.Xehnopo2.Ponzuw.presentation.gameover

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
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
import com.Xehnopo2.Ponzuw.core.config.ratioText
import com.Xehnopo2.Ponzuw.core.di.ServiceLocator
import com.Xehnopo2.Ponzuw.core.theme.Carnelian
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.Lapis
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.core.theme.RimSoft
import com.Xehnopo2.Ponzuw.core.theme.Sand
import com.Xehnopo2.Ponzuw.core.theme.SurfaceWarm
import com.Xehnopo2.Ponzuw.core.theme.TextSecondary
import com.Xehnopo2.Ponzuw.core.ui.PrimaryButton
import com.Xehnopo2.Ponzuw.core.ui.ProgressBarThin
import com.Xehnopo2.Ponzuw.core.ui.SecondaryButton
import com.Xehnopo2.Ponzuw.core.ui.StarRow
import com.Xehnopo2.Ponzuw.core.ui.StatCard
import com.Xehnopo2.Ponzuw.core.ui.StoneSurface
import com.Xehnopo2.Ponzuw.core.ui.TempleBackdrop
import com.Xehnopo2.Ponzuw.data.sample.SampleData
import com.Xehnopo2.Ponzuw.domain.model.StageOutcome
import com.Xehnopo2.Ponzuw.domain.model.StageResult
import com.Xehnopo2.Ponzuw.presentation.game.sealDrawable

@Composable
fun GameOverScreen(
    result: StageResult,
    onPlayAgain: () -> Unit,
    onLevels: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameOverViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(result) {
        viewModel.refresh()
    }
    GameOverContent(
        result = result,
        state = state,
        onPlayAgain = {
            viewModel.replaySameStage(result.stageIndex)
            onPlayAgain()
        },
        onLevels = onLevels,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: StageResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onLevels: () -> Unit,
    onMenu: () -> Unit
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(result) {
        shown = true
    }
    val titlePop by animateFloatAsState(
        targetValue = if (shown) 1f else 0.82f,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "titlePop"
    )
    val titleColour = when (result.outcome) {
        StageOutcome.GATE_OPENED -> GoldLight
        StageOutcome.SAND_TOOK -> Sand
        StageOutcome.COLLAPSED -> Carnelian
    }
    val titleText = when (result.outcome) {
        StageOutcome.GATE_OPENED -> stringResource(R.string.outcome_gate_opened)
        StageOutcome.SAND_TOOK -> stringResource(R.string.outcome_sand_took)
        StageOutcome.COLLAPSED -> stringResource(R.string.outcome_collapsed)
    }
    val relicNames = stringArrayResource(R.array.relic_names)
    val missionTitles = stringArrayResource(R.array.mission_titles)

    Box(modifier = Modifier.fillMaxSize().background(Obsidian)) {
        TempleBackdrop(
            overlay = listOf(
                Obsidian.copy(alpha = 0.93f),
                SurfaceWarm.copy(alpha = 0.87f)
            ),
            artAlpha = 0.30f,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(26.dp))
            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineMedium,
                color = titleColour,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = titlePop
                        scaleY = titlePop
                    }
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(16.dp))
            StarRow(earned = result.stars, total = 3, sizeDp = 26)
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    value = groupedNumber(result.score),
                    label = stringResource(R.string.stat_score),
                    accent = Gold,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = result.chambersCharged.toString(),
                    label = stringResource(R.string.stat_chambers),
                    accent = Lapis,
                    modifier = Modifier.weight(1f)
                )
                if (result.coins > 0) {
                    StatCard(
                        value = groupedNumber(result.coins),
                        label = stringResource(R.string.stat_shards),
                        accent = Sand,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (result.relicRecovered) {
                Spacer(modifier = Modifier.height(16.dp))
                StoneSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    rim = RimSoft,
                    elevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(
                                sealDrawable(SampleData.relicSeals[result.relicId % SampleData.relicSeals.size])
                            ),
                            contentDescription = relicNames[result.relicId % relicNames.size],
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(52.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.relic_recovered),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = relicNames[result.relicId % relicNames.size],
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldLight
                            )
                        }
                    }
                }
            }
            val tracked = state.tracked
            if (tracked != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(
                            R.string.mission_line,
                            missionTitles[tracked.kind.ordinal],
                            ratioText(tracked.progress, tracked.target)
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ProgressBarThin(
                        fraction = tracked.fraction,
                        accent = Gold,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(
                    R.string.relics_counter,
                    ratioText(state.relics, GameConfig.RELIC_COUNT)
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.weight(1f))
            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                heightDp = 62,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.levels),
                onClick = onLevels,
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
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
