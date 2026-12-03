package com.Xehnopo2.Ponzuw.presentation.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.theme.BevelLight
import com.Xehnopo2.Ponzuw.core.theme.BevelShadow
import com.Xehnopo2.Ponzuw.core.theme.Carnelian
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.Lapis
import com.Xehnopo2.Ponzuw.core.theme.LapisGlow
import com.Xehnopo2.Ponzuw.core.theme.Obsidian
import com.Xehnopo2.Ponzuw.core.theme.Sand
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised
import com.Xehnopo2.Ponzuw.core.theme.TextMuted
import com.Xehnopo2.Ponzuw.domain.model.Chamber
import com.Xehnopo2.Ponzuw.domain.model.ChannelKind
import com.Xehnopo2.Ponzuw.domain.model.Edge
import com.Xehnopo2.Ponzuw.domain.model.Seal

fun sealDrawable(seal: Seal): Int = when (seal) {
    Seal.ANKH -> R.drawable.sprite_1
    Seal.SCARAB -> R.drawable.sprite_2
    Seal.EYE -> R.drawable.sprite_3
    Seal.FEATHER -> R.drawable.sprite_4
    Seal.SUN -> R.drawable.sprite_5
}

@Composable
fun ChamberTile(
    chamber: Chamber,
    charged: Boolean,
    blockedEdges: Set<Edge>,
    shaken: Boolean,
    selected: Boolean,
    reducedMotion: Boolean,
    tileSize: Dp,
    description: String,
    sealDescription: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetAngle = chamber.rotation * 90f
    val angle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = if (reducedMotion) tween(120) else spring(dampingRatio = 0.62f, stiffness = 320f),
        label = "chamberRotation"
    )
    val shake by animateFloatAsState(
        targetValue = if (shaken) 1f else 0f,
        animationSpec = tween(140),
        label = "chamberShake"
    )
    val obsidian = chamber.kind == ChannelKind.OBSIDIAN
    val isGate = chamber.kind == ChannelKind.GATE
    val isEntry = chamber.kind == ChannelKind.ENTRY
    val baseFill = when {
        obsidian -> Obsidian
        isGate && charged -> Gold.copy(alpha = 0.32f)
        isGate -> SurfaceRaised
        isEntry -> Gold.copy(alpha = 0.18f)
        else -> SurfaceRaised
    }
    val rim = when {
        selected -> GoldLight
        chamber.isRelic -> Sand
        isGate || isEntry -> Gold.copy(alpha = 0.7f)
        obsidian -> Color(0x33FFFFFF)
        else -> Color(0x1FFFFFFF)
    }

    Box(
        modifier = modifier
            .size(tileSize)
            .padding(2.dp)
            .graphicsLayer { translationX = shake * 7f }
            .clip(RoundedCornerShape(12.dp))
            .background(baseFill)
            .background(
                Brush.verticalGradient(
                    0.0f to BevelLight,
                    0.35f to Color.Transparent,
                    1.0f to BevelShadow
                )
            )
            .border(BorderStroke(if (selected) 2.dp else 1.dp, rim), RoundedCornerShape(12.dp))
            .clickable(enabled = true, onClick = onTap)
            .semantics { stateDescription = description },
        contentAlignment = Alignment.Center
    ) {
        if (!obsidian) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = if (chamber.rotatable) angle else 0f }
            ) {
                val centre = Offset(size.width / 2f, size.height / 2f)
                val core = if (charged) Lapis else TextMuted.copy(alpha = 0.5f)
                val bloom = if (charged) LapisGlow.copy(alpha = 0.35f) else Color.Transparent
                val openings = if (chamber.rotatable) chamber.kind.baseOpenings else chamber.openings
                for (edge in openings) {
                    val target = Offset(
                        x = centre.x + edge.colStep * size.width / 2f,
                        y = centre.y + edge.rowStep * size.height / 2f
                    )
                    if (charged) {
                        drawLine(
                            color = bloom,
                            start = centre,
                            end = target,
                            strokeWidth = 14f * density,
                            cap = StrokeCap.Round
                        )
                    }
                    drawLine(
                        color = core,
                        start = centre,
                        end = target,
                        strokeWidth = 7f * density,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(color = core, radius = 5f * density, center = centre)
            }
            Image(
                painter = painterResource(sealDrawable(chamber.seal)),
                contentDescription = sealDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(tileSize * 0.46f)
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 2f * density
                drawLine(
                    color = Color(0x55FFFFFF),
                    start = Offset(size.width * 0.22f, size.height * 0.12f),
                    end = Offset(size.width * 0.58f, size.height * 0.72f),
                    strokeWidth = stroke
                )
                drawLine(
                    color = Color(0x33FFFFFF),
                    start = Offset(size.width * 0.72f, size.height * 0.2f),
                    end = Offset(size.width * 0.44f, size.height * 0.88f),
                    strokeWidth = stroke
                )
            }
        }

        if (chamber.isRelic) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(BorderStroke(2.dp, Sand.copy(alpha = 0.75f)), RoundedCornerShape(12.dp))
            )
        }

        if (blockedEdges.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (edge in blockedEdges) {
                    val centre = Offset(
                        x = size.width / 2f + edge.colStep * size.width * 0.42f,
                        y = size.height / 2f + edge.rowStep * size.height * 0.42f
                    )
                    drawCircle(color = Carnelian, radius = 7f * density, center = centre)
                    drawCircle(
                        color = Obsidian,
                        radius = 3f * density,
                        center = centre
                    )
                }
            }
        }
    }
}
