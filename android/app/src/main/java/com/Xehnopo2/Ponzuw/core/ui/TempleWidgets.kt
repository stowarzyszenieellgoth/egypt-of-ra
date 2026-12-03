package com.Xehnopo2.Ponzuw.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.config.groupedNumber
import com.Xehnopo2.Ponzuw.core.theme.Carnelian
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.GoldLight
import com.Xehnopo2.Ponzuw.core.theme.RimSoft
import com.Xehnopo2.Ponzuw.core.theme.SurfaceDeep
import com.Xehnopo2.Ponzuw.core.theme.SurfaceRaised
import com.Xehnopo2.Ponzuw.core.theme.TextMuted
import com.Xehnopo2.Ponzuw.core.theme.TextSecondary

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.width(10.dp))
        GoldHairline(modifier = Modifier.weight(1f))
    }
}

@Composable
fun ProgressBarThin(
    fraction: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    thickness: Int = 6
) {
    Box(
        modifier = modifier
            .height(thickness.dp)
            .clip(CircleShape)
            .background(SurfaceRaised)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(Brush.horizontalGradient(listOf(accent, GoldLight)))
        )
    }
}

@Composable
fun CrackPips(used: Int, max: Int, description: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.semantics { stateDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until max) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .rotate(45f)
                    .background(
                        if (index < used) Carnelian else SurfaceRaised,
                        RoundedCornerShape(2.dp)
                    )
            )
        }
    }
}

@Composable
fun CoinChip(coins: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceDeep.copy(alpha = 0.86f))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = stringResource(R.string.cd_scarab_coin),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = groupedNumber(coins),
            style = MaterialTheme.typography.titleSmall,
            color = GoldLight
        )
    }
}

@Composable
fun StarRow(earned: Int, total: Int, sizeDp: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until total) {
            Box(
                modifier = Modifier
                    .size(sizeDp.dp)
                    .background(
                        if (index < earned) Gold else TextMuted.copy(alpha = 0.35f),
                        CircleShape
                    )
            )
        }
    }
}

@Composable
fun GildedRim(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(3.dp)
            .background(Brush.horizontalGradient(listOf(Gold, GoldLight, Gold)))
    )
}

@Composable
fun EmptyNote(text: String, modifier: Modifier = Modifier) {
    StoneSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        rim = RimSoft,
        elevation = 6.dp
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun StoneRowDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0x14FFFFFF))
    )
}
