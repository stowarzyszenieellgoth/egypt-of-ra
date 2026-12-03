package com.Xehnopo2.Ponzuw.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Xehnopo2.Ponzuw.R
import com.Xehnopo2.Ponzuw.core.theme.Gold
import com.Xehnopo2.Ponzuw.core.theme.SurfaceWarm
import com.Xehnopo2.Ponzuw.domain.model.BoardState
import com.Xehnopo2.Ponzuw.domain.model.ChannelKind
import com.Xehnopo2.Ponzuw.domain.usecase.BlockedJunction
import kotlin.math.floor
import kotlin.math.min

private const val BOARD_PAD = 6
private const val BOARD_BORDER = 2
private const val BOARD_MAX = 330

@Composable
fun TempleBoard(
    state: GameUiState,
    onTap: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val board: BoardState = state.board ?: return
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val frame = BOARD_PAD + BOARD_BORDER
    val maxWidth = min(screenWidth - 40, BOARD_MAX)
    val tile = floor(((maxWidth - 2 * frame).toFloat() / board.cols)).toInt()
    val boardWidth: Dp = (tile * board.cols + 2 * frame).dp
    val boardHeight: Dp = (tile * board.rows + 2 * frame).dp
    val tileSize: Dp = tile.dp

    val sealNames = listOf(
        stringResource(R.string.seal_ankh),
        stringResource(R.string.seal_scarab),
        stringResource(R.string.seal_eye),
        stringResource(R.string.seal_feather),
        stringResource(R.string.seal_sun)
    )
    val chargedWord = stringResource(R.string.state_charged)
    val dormantWord = stringResource(R.string.state_dormant)
    val obsidianWord = stringResource(R.string.state_obsidian)

    Box(
        modifier = modifier
            .size(width = boardWidth, height = boardHeight)
            .shadow(16.dp, RoundedCornerShape(20.dp), clip = false)
            .background(SurfaceWarm, RoundedCornerShape(20.dp))
            .border(BorderStroke(BOARD_BORDER.dp, Gold.copy(alpha = 0.45f)), RoundedCornerShape(20.dp))
            .padding(BOARD_PAD.dp)
    ) {
        Column {
            for (row in 0 until board.rows) {
                Row {
                    for (col in 0 until board.cols) {
                        val chamber = board.at(row, col)
                        val index = row * board.cols + col
                        val charged = state.charged.contains(index)
                        val allBlocked = state.blocked
                            .filter { it.row == row && it.col == col }
                            .map(BlockedJunction::edge)
                        val blockedEdges = if (state.settings.hintMarkers) {
                            allBlocked.toSet()
                        } else {
                            allBlocked.take(1).toSet()
                        }
                        val sealName = sealNames[chamber.seal.ordinal]
                        val status = when {
                            chamber.kind == ChannelKind.OBSIDIAN -> obsidianWord
                            charged -> chargedWord
                            else -> dormantWord
                        }
                        ChamberTile(
                            chamber = chamber,
                            charged = charged,
                            blockedEdges = blockedEdges,
                            shaken = state.shaken == index,
                            selected = state.selected == index,
                            reducedMotion = state.settings.reducedMotion,
                            tileSize = tileSize,
                            description = status + " " + sealName,
                            sealDescription = sealName,
                            onTap = { onTap(row, col) }
                        )
                    }
                }
            }
        }
    }
}
