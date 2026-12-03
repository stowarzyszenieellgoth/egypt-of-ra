package com.Xehnopo2.Ponzuw.presentation.tutorial

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.di.ServiceLocator
import com.Xehnopo2.Ponzuw.core.theme.Carnelian
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.Lapis
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.core.theme.RimSoft
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised
import com.Xehnopo2.Ponzuw.core.theme.SurfaceWarm
import com.Xehnopo2.Ponzuw.core.theme.TextMuted
import com.Xehnopo2.Ponzuw.core.theme.TextPrimary
import com.Xehnopo2.Ponzuw.core.ui.PrimaryButton
import com.Xehnopo2.Ponzuw.core.ui.ScreenScaffold
import com.Xehnopo2.Ponzuw.core.ui.SecondaryButton
import com.Xehnopo2.Ponzuw.core.ui.StoneSurface

@Composable
fun TutorialPanel(onDone: () -> Unit) {
    val viewModel: TutorialViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val step by viewModel.step.collectAsStateWithLifecycle()
    TutorialContent(
        step = step,
        onNext = viewModel::next,
        onBack = viewModel::previous,
        onDone = {
            viewModel.reset()
            onDone()
        }
    )
}

@Composable
private fun TutorialContent(
    step: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val titles = stringArrayResource(R.array.tutorial_titles)
    val bodies = stringArrayResource(R.array.tutorial_bodies)
    ScreenScaffold(
        title = stringResource(R.string.tutorial),
        overlay = listOf(
            Obsidian.copy(alpha = 0.90f),
            SurfaceWarm.copy(alpha = 0.80f)
        ),
        artAlpha = 0.42f
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(200)) },
            label = "tutorialStep",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { current ->
            StoneSurface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(20.dp),
                fill = SurfaceRaised,
                rim = RimSoft,
                elevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    TutorialArt(step = current)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = titles[current],
                        style = MaterialTheme.typography.headlineSmall,
                        color = GoldLight,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = bodies[current],
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            for (index in 0 until TUTORIAL_STEPS) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(8.dp)
                        .background(if (index == step) Gold else TextMuted.copy(alpha = 0.35f), CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.back),
                onClick = onBack,
                enabled = step > 0,
                modifier = Modifier.weight(1f)
            )
            if (step < TUTORIAL_STEPS - 1) {
                SecondaryButton(
                    text = stringResource(R.string.next),
                    onClick = onNext,
                    modifier = Modifier.weight(1f)
                )
            } else {
                PrimaryButton(
                    text = stringResource(R.string.done),
                    onClick = onDone,
                    heightDp = 50,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        SecondaryButton(
            text = stringResource(R.string.menu),
            onClick = onDone,
            leadingPainter = painterResource(R.drawable.icon_home),
            leadingDescription = stringResource(R.string.cd_home),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun TutorialArt(step: Int) {
    Box(
        modifier = Modifier.size(150.dp),
        contentAlignment = Alignment.Center
    ) {
        when (step) {
            0 -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = Gold,
                        startAngle = 200f,
                        sweepAngle = 220f,
                        useCenter = false,
                        topLeft = Offset(8f, 8f),
                        size = Size(size.width - 16f, size.height - 16f),
                        style = Stroke(width = 4f * density, cap = StrokeCap.Round)
                    )
                }
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = stringResource(R.string.seal_ankh),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(78.dp)
                )
            }
            1 -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = stringResource(R.string.seal_ankh),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(56.dp)
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(Carnelian, CircleShape)
                )
                Image(
                    painter = painterResource(R.drawable.sprite_4),
                    contentDescription = stringResource(R.string.seal_feather),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(56.dp)
                )
            }
            2 -> Image(
                painter = painterResource(R.drawable.sprite_3),
                contentDescription = stringResource(R.string.seal_eye),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(92.dp)
            )
            else -> Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(Obsidian, RoundedCornerShape(14.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = Lapis,
                        start = Offset(size.width * 0.2f, size.height * 0.1f),
                        end = Offset(size.width * 0.6f, size.height * 0.8f),
                        strokeWidth = 3f * density
                    )
                    drawLine(
                        color = Carnelian,
                        start = Offset(size.width * 0.75f, size.height * 0.2f),
                        end = Offset(size.width * 0.4f, size.height * 0.9f),
                        strokeWidth = 3f * density
                    )
                }
            }
        }
    }
}
