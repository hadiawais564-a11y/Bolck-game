package com.blockblastmaster.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blockblastmaster.game.engine.BlockColor
import com.blockblastmaster.game.engine.GRID_SIZE
import com.blockblastmaster.game.engine.PlacementPreview
import com.blockblastmaster.game.engine.PraiseLabel
import com.blockblastmaster.game.ui.theme.GamePalette
import kotlin.math.roundToInt

data class FloatingScoreEvent(
    val id: Long,
    val points: Int,
    val praise: PraiseLabel?,
    val multiplier: Int,
    val xFraction: Float,
    val yFraction: Float
)

@Composable
fun GameBoard(
    board: List<List<BlockColor?>>,
    preview: PlacementPreview?,
    previewColor: BlockColor?,
    clearingRows: Set<Int>,
    clearingCols: Set<Int>,
    justPlacedKeys: Set<String>,
    floatingEvents: List<FloatingScoreEvent>,
    onGridPositioned: (LayoutCoordinates) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewCells = remember(preview) {
        if (preview?.valid == true) {
            preview.targetCells.map { "${it.r}-${it.c}" }.toSet()
        } else {
            emptySet()
        }
    }
    val previewClearRows = remember(preview) { preview?.clearedRows?.toSet() ?: emptySet() }
    val previewClearCols = remember(preview) { preview?.clearedCols?.toSet() ?: emptySet() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(GamePalette.BoardBezel)
                .border(1.dp, GamePalette.SlateBorder.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                .padding(8.dp)
        ) {
            val boardPx = with(LocalDensity.current) { maxWidth.toPx() }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned(onGridPositioned),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (r in 0 until GRID_SIZE) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (c in 0 until GRID_SIZE) {
                            val key = "$r-$c"
                            val cellColor = board[r][c]
                            val isGhost = key in previewCells
                            val isClearing = r in clearingRows || c in clearingCols
                            val isWillClear = (preview?.valid == true) && (r in previewClearRows || c in previewClearCols)
                            val isJustPlaced = key in justPlacedKeys

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when {
                                            cellColor != null -> Color.Transparent
                                            isWillClear -> GamePalette.AccentAmber.copy(alpha = 0.16f)
                                            else -> GamePalette.EmptyCell
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = when {
                                            cellColor != null -> Color.Transparent
                                            isWillClear -> GamePalette.AccentAmber.copy(alpha = 0.4f)
                                            else -> GamePalette.CellBorder.copy(alpha = 0.9f)
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    )
                            ) {
                                if (cellColor != null) {
                                    BlockTile(
                                        color = cellColor,
                                        isClearing = isClearing,
                                        isJustPlaced = isJustPlaced,
                                        isWillClearHighlight = isWillClear
                                    )
                                } else if (isGhost && previewColor != null) {
                                    BlockTile(
                                        color = previewColor,
                                        isGhost = true
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating score popups & Praise banners
            floatingEvents.forEach { ev ->
                FloatingScoreItem(event = ev, boardPx = boardPx)
            }
        }
    }
}

@Composable
private fun FloatingScoreItem(
    event: FloatingScoreEvent,
    boardPx: Float
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(event.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
        )
    }

    val p = progress.value
    val alpha = when {
        p < 0.2f -> p / 0.2f
        p > 0.75f -> ((1f - p) / 0.25f).coerceAtLeast(0f)
        else -> 1f
    }
    val offsetY = -p * 110f
    val clampedX = (event.xFraction.coerceIn(0.18f, 0.82f) * boardPx).roundToInt()
    val clampedY = (event.yFraction.coerceIn(0.18f, 0.82f) * boardPx).roundToInt()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .offset { IntOffset(clampedX - 48, (clampedY + offsetY).roundToInt() - 30) }
                .graphicsLayer { this.alpha = alpha },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "+${event.points}",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    shadow = Shadow(color = Color.Black, offset = Offset(0f, 3f), blurRadius = 8f)
                )
            )
            if (event.multiplier >= 2) {
                Text(
                    text = "${event.multiplier}x Combo",
                    style = TextStyle(
                        color = GamePalette.AccentAmber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(color = Color.Black, offset = Offset(0f, 2f), blurRadius = 6f)
                    )
                )
            }
        }

        if (event.praise != null) {
            val praiseColor = when (event.praise) {
                PraiseLabel.AMAZING -> GamePalette.AccentAmber
                PraiseLabel.EXCELLENT -> GamePalette.AccentCyan
                PraiseLabel.GREAT -> GamePalette.AccentEmerald
                PraiseLabel.GOOD -> Color.White
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        this.alpha = alpha
                        translationY = -42f - p * 36f
                        val s = 0.85f + 0.2f * (1f - kotlin.math.abs(p - 0.35f))
                        scaleX = s
                        scaleY = s
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = event.praise.displayText(),
                    style = TextStyle(
                        color = praiseColor,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        shadow = Shadow(color = Color.Black, offset = Offset(0f, 5f), blurRadius = 12f)
                    )
                )
            }
        }
    }
}
