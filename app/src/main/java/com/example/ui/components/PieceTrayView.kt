package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BlockPiece
import com.example.model.BoardTheme
import com.example.ui.theme.*

/**
 * PieceTrayView renders the 3 available polyomino pieces in the waiting area.
 * Uses an ultra-responsive custom pointer gesture loop with exact root coordinates
 * and rememberUpdatedState callbacks so pickup is instantaneous and release always
 * drops at the exact final finger position.
 */
@Composable
fun PieceTrayView(
    trayPieces: List<BlockPiece?>,
    selectedTrayIndex: Int?,
    activeDragIndex: Int?,
    onPieceSelect: (index: Int) -> Unit,
    onDragStart: (index: Int, startPositionInRoot: Offset) -> Unit,
    onDragMove: (index: Int, dragPositionInRoot: Offset) -> Unit,
    onDragRelease: (index: Int, finalPositionInRoot: Offset?) -> Unit,
    boardTheme: BoardTheme = BoardTheme.MAGIC_CASTLE,
    modifier: Modifier = Modifier
) {
    val trayColors = listOf(
        boardTheme.panelTop.copy(alpha = 0.94f),
        boardTheme.panelBottom.copy(alpha = 0.97f)
    )
    val trayBorderColors = listOf(
        BlixoraGoldBorder,
        boardTheme.accent,
        BlixoraGoldHighlight,
        boardTheme.accent,
        BlixoraGoldBorder
    )

    Box(
        modifier = modifier
            .testTag("piece_tray_view")
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = boardTheme.glowColor.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(20.dp))
            .background(brush = Brush.verticalGradient(colors = trayColors))
            .border(
                width = 2.5.dp,
                brush = Brush.horizontalGradient(colors = trayBorderColors),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (selectedTrayIndex != null) {
                    "Toca una casilla vacía en el tablero para colocar"
                } else {
                    "Arrastra o toca una pieza para colocarla"
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selectedTrayIndex != null) boardTheme.accent else Color.White.copy(alpha = 0.92f),
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                trayPieces.forEachIndexed { index, piece ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(98.dp)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (piece != null) {
                            TraySlotItem(
                                piece = piece,
                                index = index,
                                isSelected = selectedTrayIndex == index,
                                isDragging = activeDragIndex == index,
                                boardTheme = boardTheme,
                                onSelect = { onPieceSelect(index) },
                                onDragStart = { pos -> onDragStart(index, pos) },
                                onDragMove = { pos -> onDragMove(index, pos) },
                                onDragRelease = { finalPos -> onDragRelease(index, finalPos) }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(boardTheme.cellEmpty.copy(alpha = 0.50f))
                                    .border(1.dp, boardTheme.cellBorder.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TraySlotItem(
    piece: BlockPiece,
    index: Int,
    isSelected: Boolean,
    isDragging: Boolean,
    boardTheme: BoardTheme,
    onSelect: () -> Unit,
    onDragStart: (touchInRoot: Offset) -> Unit,
    onDragMove: (touchInRoot: Offset) -> Unit,
    onDragRelease: (finalTouchInRoot: Offset?) -> Unit
) {
    val density = LocalDensity.current
    val dragThresholdPx = remember(density) { with(density) { 4.dp.toPx() } }

    var itemOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val currentOrigin by rememberUpdatedState(itemOriginInRoot)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragRelease by rememberUpdatedState(onDragRelease)

    val pulseTransition = rememberInfiniteTransition(label = "pulse_selected")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSelected) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scale(if (isSelected) pulseScale else 1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) boardTheme.frameTop.copy(alpha = 0.72f) else Color.Transparent)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) boardTheme.accent else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .onGloballyPositioned { coordinates ->
                itemOriginInRoot = coordinates.positionInRoot()
            }
            .pointerInput(piece.id) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val pointerId = down.id
                    val startLocal = down.position
                    var lastRootPos = currentOrigin + startLocal
                    var totalDistance = 0f
                    var dragging = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break

                        if (!change.pressed) {
                            // Pointer lifted: drop synchronously at exact last finger coordinate
                            lastRootPos = currentOrigin + change.position
                            if (dragging) {
                                change.consume()
                                currentOnDragRelease(lastRootPos)
                            } else {
                                currentOnSelect()
                            }
                            break
                        }

                        val delta = change.positionChange()
                        totalDistance += delta.getDistance()
                        lastRootPos = currentOrigin + change.position

                        if (!dragging && totalDistance >= dragThresholdPx) {
                            dragging = true
                            change.consume()
                            currentOnDragStart(lastRootPos)
                        } else if (dragging) {
                            change.consume()
                            currentOnDragMove(lastRootPos)
                        }
                    }
                }
            }
            .alpha(if (isDragging) 0.25f else 1f),
        contentAlignment = Alignment.Center
    ) {
        PieceGrid(
            piece = piece,
            blockSize = 22.dp,
            modifier = Modifier.testTag("piece_tray_item_$index")
        )
    }
}

@Composable
fun PieceGrid(
    piece: BlockPiece,
    blockSize: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (r in 0 until piece.rows) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                for (c in 0 until piece.cols) {
                    if (piece.matrix[r][c]) {
                        GemBlock(
                            gemType = piece.gemType,
                            size = blockSize
                        )
                    } else {
                        Spacer(modifier = Modifier.size(blockSize))
                    }
                }
            }
        }
    }
}
