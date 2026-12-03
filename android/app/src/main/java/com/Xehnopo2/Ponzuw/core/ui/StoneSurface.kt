package com.Xehnopo2.Ponzuw.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Xehnopo2.Ponzuw.core.theme.BevelLight
import com.Xehnopo2.Ponzuw.core.theme.BevelShadow
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised

val carvedBevel: Brush = Brush.verticalGradient(
    0.0f to BevelLight,
    0.22f to Color.Transparent,
    0.86f to Color.Transparent,
    1.0f to BevelShadow
)

@Composable
fun StoneSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    fill: Color = SurfaceRaised,
    rim: Color? = null,
    rimWidth: Dp = 1.dp,
    elevation: Dp = 4.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.shadow(elevation, shape, clip = false),
        shape = shape,
        color = fill,
        border = rim?.let { BorderStroke(rimWidth, it) }
    ) {
        Box {
            Box(modifier = Modifier.matchParentSize().background(carvedBevel))
            content()
        }
    }
}
