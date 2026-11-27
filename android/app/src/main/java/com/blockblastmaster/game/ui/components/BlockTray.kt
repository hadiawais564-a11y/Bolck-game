package com.blockblastmaster.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import com.blockblastmaster.game.engine.BlockColor
import com.blockblastmaster.game.engine.GameEngine
import com.blockblastmaster.game.engine.TrayPiece
import com.blockblastmaster.game.ui.theme.GamePalette
import kotlin.math.max

@Composable
fun BlockTray(
    tray: List<TrayPiece?>,
    board: List<List<BlockColor?>>,
    activeDragInstanceId: String?,
    disabled: Boolean,
    onDragStart: (piece: TrayPiece, slotIndex: Int, rootStartOffset: Offset) -> Unit,
    onDragMove: (dragDeltaFromStart: Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnStart by rememberUpdatedState(onDragStart)
    val currentOnMove by rememberUpdatedState(onDragMove)
    val currentOnEnd by rememberUpdatedState(onDragEnd)
    val currentOnCancel by rememberUpdatedState(onDragCancel)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(GamePalette.CardNavy.copy(alpha = 0.85f))
            .border(1.dp, GamePalette.CellBorder, RoundedCornerShape(18.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        tray.forEachIndexed { idx, piece ->
            if (piece == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(102.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GamePalette.DeepNavy.copy(alpha = 0.45f))
                        .border(1.dp, GamePalette.CellBorder.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                )
            } else {
                val isDragging = activeDragInstanceId == piece.instanceId
                val canFit = GameEngine.canPieceFitAnywhere(board, piece.shape)
                val maxDim = max(piece.shape.rows, piece.shape.cols)
                val cellDp = when {
                    maxDim >= 5 -> 13.dp
                    maxDim == 4 -> 16.dp
                    maxDim == 3 -> 19.dp
                    else -> 22.dp
                }

                var slotRootPosition by remember(piece.instanceId) { mutableStateOf(Offset.Zero) }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(102.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GamePalette.DeepNavy.copy(alpha = 0.58f))
                        .border(1.dp, GamePalette.CellBorder.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                        .alpha(
                            when {
                                isDragging -> 0.18f
                                !canFit -> 0.42f
                                disabled -> 0.55f
                                else -> 1f
                            }
                        )
                        .onGloballyPositioned { coords ->
                            slotRootPosition = coords.positionInRoot()
                        }
                        .pointerInput(piece.instanceId, disabled) {
                            if (disabled) return@pointerInput
                            detectDragGestures(
                                onDragStart = { localOffset ->
                                    currentOnStart(piece, idx, slotRootPosition + localOffset)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    currentOnMove(dragAmount)
                                },
                                onDragEnd = {
                                    currentOnEnd()
                                },
                                onDragCancel = {
                                    currentOnCancel()
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (r in 0 until piece.shape.rows) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                for (c in 0 until piece.shape.cols) {
                                    Box(modifier = Modifier.size(cellDp)) {
                                        if (piece.shape.matrix[r][c] == 1) {
                                            BlockTile(color = piece.shape.color)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
