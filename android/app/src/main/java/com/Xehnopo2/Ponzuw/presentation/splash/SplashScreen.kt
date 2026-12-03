package com.Xehnopo2.Ponzuw.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.di.ServiceLocator
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.core.theme.SurfaceDeep
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised
import com.Xehnopo2.Ponzuw.core.theme.SurfaceWarm
import com.Xehnopo2.Ponzuw.core.theme.TextMuted
import com.Xehnopo2.Ponzuw.core.theme.TextSecondary
import com.Xehnopo2.Ponzuw.core.ui.StoneSurface
import kotlin.math.sin

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val viewModel: SplashViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val finished by viewModel.finished.collectAsStateWithLifecycle()
    LaunchedEffect(finished) {
        if (finished) onFinished()
    }
    SplashContent()
}

@Composable
private fun SplashContent() {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
    }
    val medallionScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.82f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "medallionScale"
    )
    val medallionAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "medallionAlpha"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(620, delayMillis = 240, easing = FastOutSlowInEasing),
        label = "titleAlpha"
    )
    val titleRise by animateFloatAsState(
        targetValue = if (appeared) 0f else 26f,
        animationSpec = tween(620, delayMillis = 240, easing = FastOutSlowInEasing),
        label = "titleRise"
    )

    val transition = rememberInfiniteTransition(label = "splashLoop")
    val halo by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "halo"
    )
    val dust by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "dust"
    )
    val loadingPulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "loadingPulse"
    )

    Box(modifier = Modifier.fillMaxSize().background(Obsidian)) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.18f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Obsidian.copy(alpha = 0.96f),
                            SurfaceDeep.copy(alpha = 0.93f),
                            SurfaceWarm.copy(alpha = 0.90f)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val motes = 14
            for (index in 0 until motes) {
                val columnRatio = (index * 67 % 100) / 100f
                val phase = (dust + index / motes.toFloat()) % 1f
                val radius = 2f + (index % 3)
                val wobble = sin((phase + index) * 6.28f) * 10f
                drawCircle(
                    color = GoldLight.copy(alpha = 0.06f + (index % 5) * 0.02f),
                    radius = radius * density,
                    center = Offset(
                        x = size.width * columnRatio + wobble,
                        y = size.height * (0.12f + phase * 0.76f)
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Gold.copy(alpha = 0.10f * halo), Color.Transparent),
                        radius = 620f * halo
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            StoneSurface(
                modifier = Modifier
                    .size(208.dp)
                    .graphicsLayer {
                        scaleX = medallionScale
                        scaleY = medallionScale
                        alpha = medallionAlpha
                    }
                    .shadow(18.dp, CircleShape, clip = false),
                shape = CircleShape,
                fill = SurfaceRaised,
                rim = Gold.copy(alpha = 0.55f),
                rimWidth = 2.dp,
                elevation = 18.dp
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(168.dp)
                )
            }
            Spacer(modifier = Modifier.height(34.dp))
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.displaySmall,
                color = GoldLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha
                    translationY = titleRise
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(titleAlpha)
            )
            Spacer(modifier = Modifier.height(40.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .clip(CircleShape),
                color = Gold,
                trackColor = SurfaceRaised
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.alpha(loadingPulse)
            )
        }

        Text(
            text = stringResource(R.string.disclaimer),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        )
    }
}
