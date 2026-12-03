package com.Xehnopo2.Ponzuw.presentation.missions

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.config.groupedNumber
import com.Xehnopo2.Ponzuw.core.config.ratioText
import com.Xehnopo2.Ponzuw.core.di.ServiceLocator
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.core.theme.RimSoft
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised
import com.Xehnopo2.Ponzuw.core.theme.SurfaceWarm
import com.Xehnopo2.Ponzuw.core.theme.TextMuted
import com.Xehnopo2.Ponzuw.core.theme.TextPrimary
import com.Xehnopo2.Ponzuw.core.theme.TextSecondary
import com.Xehnopo2.Ponzuw.core.ui.CoinChip
import com.Xehnopo2.Ponzuw.core.ui.EmptyNote
import com.Xehnopo2.Ponzuw.core.ui.ProgressBarThin
import com.Xehnopo2.Ponzuw.core.ui.ScreenScaffold
import com.Xehnopo2.Ponzuw.core.ui.SecondaryButton
import com.Xehnopo2.Ponzuw.core.ui.StoneSurface
import com.Xehnopo2.Ponzuw.domain.model.Mission

@Composable
fun MissionsPanel(onMenu: () -> Unit) {
    val viewModel: MissionsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }
    MissionsContent(state = state, onClaim = viewModel::claim, onMenu = onMenu)
}

@Composable
private fun MissionsContent(
    state: MissionsUiState,
    onClaim: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val titles = stringArrayResource(R.array.mission_titles)
    ScreenScaffold(
        title = stringResource(R.string.missions),
        overlay = listOf(
            Obsidian.copy(alpha = 0.90f),
            SurfaceWarm.copy(alpha = 0.78f)
        ),
        artAlpha = 0.40f,
        trailing = { CoinChip(coins = state.coins) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.missions.isEmpty()) {
                EmptyNote(text = stringResource(R.string.missions_empty))
            } else {
                state.missions.forEachIndexed { index, mission ->
                    MissionCard(
                        mission = mission,
                        title = titles[mission.kind.ordinal],
                        onClaim = { onClaim(index) }
                    )
                }
            }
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
private fun MissionCard(mission: Mission, title: String, onClaim: () -> Unit) {
    val claimedWord = stringResource(R.string.mission_claimed)
    val readyWord = stringResource(R.string.mission_ready)
    val lockedWord = stringResource(R.string.mission_locked)
    val status = when {
        mission.claimed -> claimedWord
        mission.complete -> readyWord
        else -> lockedWord
    }
    StoneSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .semantics { stateDescription = status },
        shape = RoundedCornerShape(18.dp),
        fill = SurfaceRaised,
        rim = RimSoft,
        elevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                ProgressBarThin(
                    fraction = mission.fraction,
                    accent = if (mission.complete) Gold else GoldLight,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = ratioText(mission.progress, mission.target),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = stringResource(R.string.mission_reward, groupedNumber(mission.reward)),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            if (mission.claimed) {
                Text(
                    text = claimedWord,
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold,
                    modifier = Modifier.width(78.dp)
                )
            } else {
                SecondaryButton(
                    text = stringResource(R.string.claim),
                    onClick = onClaim,
                    enabled = mission.complete,
                    accent = GoldLight,
                    heightDp = 48,
                    modifier = Modifier.width(88.dp)
                )
            }
        }
    }
}
