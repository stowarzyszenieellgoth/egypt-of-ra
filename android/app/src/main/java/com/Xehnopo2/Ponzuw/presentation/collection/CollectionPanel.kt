package com.Xehnopo2.Ponzuw.presentation.collection

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.config.ratioText
import com.Xehnopo2.Ponzuw.core.di.ServiceLocator
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.core.theme.RimSoft
import com.Xehnopo2.Ponzuw.core.theme.SurfaceDeep
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised
import com.Xehnopo2.Ponzuw.core.theme.SurfaceWarm
import com.Xehnopo2.Ponzuw.core.theme.TextMuted
import com.Xehnopo2.Ponzuw.core.theme.TextPrimary
import com.Xehnopo2.Ponzuw.core.theme.TextSecondary
import com.Xehnopo2.Ponzuw.core.ui.EmptyNote
import com.Xehnopo2.Ponzuw.core.ui.ProgressBarThin
import com.Xehnopo2.Ponzuw.core.ui.ScreenScaffold
import com.Xehnopo2.Ponzuw.core.ui.SecondaryButton
import com.Xehnopo2.Ponzuw.core.ui.StoneSurface
import com.Xehnopo2.Ponzuw.domain.model.Relic
import com.Xehnopo2.Ponzuw.presentation.game.sealDrawable

@Composable
fun CollectionPanel(onMenu: () -> Unit) {
    val viewModel: CollectionViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }
    CollectionContent(state = state, onMenu = onMenu)
}

@Composable
private fun CollectionContent(state: CollectionUiState, onMenu: () -> Unit) {
    val names = stringArrayResource(R.array.relic_names)
    ScreenScaffold(
        title = stringResource(R.string.collection),
        overlay = listOf(
            Obsidian.copy(alpha = 0.90f),
            SurfaceWarm.copy(alpha = 0.78f)
        ),
        artAlpha = 0.38f
    ) {
        Text(
            text = stringResource(R.string.relics_counter, ratioText(state.unlockedCount, state.total)),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        ProgressBarThin(
            fraction = if (state.total == 0) 0f else state.unlockedCount.toFloat() / state.total,
            accent = Gold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        if (state.unlockedCount == 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                EmptyNote(text = stringResource(R.string.collection_empty))
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.relics) { relic ->
                    RelicCard(relic = relic, name = names[relic.id % names.size])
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
private fun RelicCard(relic: Relic, name: String) {
    val masked = stringResource(R.string.relic_unknown)
    val lockedMark = stringResource(R.string.relic_locked_mark)
    StoneSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .alpha(if (relic.unlocked) 1f else 0.45f),
        shape = RoundedCornerShape(16.dp),
        fill = if (relic.unlocked) SurfaceRaised else SurfaceDeep,
        rim = if (relic.unlocked) RimSoft else null,
        elevation = if (relic.unlocked) 6.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (relic.unlocked) {
                Image(
                    painter = painterResource(sealDrawable(relic.seal)),
                    contentDescription = name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp)
                )
            } else {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lockedMark,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextMuted
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (relic.unlocked) name else masked,
                style = MaterialTheme.typography.labelSmall,
                color = if (relic.unlocked) TextPrimary else TextMuted,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Text(
                text = stringResource(R.string.stage_label, relic.stageIndex + 1),
                style = MaterialTheme.typography.labelSmall,
                color = if (relic.unlocked) GoldLight else TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
