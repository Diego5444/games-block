package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import com.example.model.BlockStyle
import com.example.model.BoardTheme
import com.example.ui.theme.*

/**
 * PieceTrayView renders the 3 available polyomino pieces plus a Hold/Reserva pedestal
 * and a 90° clockwise Rotate control for the selected piece.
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
    blockStyle: BlockStyle = BlockStyle.CARTOON_GEM,
    holdPiece: BlockPiece? = null,
    onHoldSlotClick: () -> Unit = {},
    onRotatePiece: (index: Int) -> Unit = {},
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
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = boardTheme.glowColor.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(20.dp))
            .background(brush = Brush.verticalGradient(colors = trayColors))
            .border(
                width = 2.5.dp,
                brush = Brush.horizontalGradient(colors = trayBorderColors),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(vertical = 8.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (selectedTrayIndex != null) {
                        "Toca el tablero o gira la pieza"
                    } else {
                        "Arrastra o toca una pieza"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selectedTrayIndex != null) boardTheme.accent else Color.White.copy(alpha = 0.92f)
                )

                // Rotate 90° control (48dp accessible hit area)
                val canRotate = selectedTrayIndex != null && trayPieces.getOrNull(selectedTrayIndex) != null
                Surface(
                    onClick = { if (canRotate) onRotatePiece(selectedTrayIndex!!) },
                    enabled = canRotate,
                    shape = RoundedCornerShape(14.dp),
                    color = if (canRotate) boardTheme.accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.2.dp,
                        color = if (canRotate) boardTheme.accent else Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .testTag("rotate_piece_button")
                        .heightIn(min = 32.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RotateRight,
                            contentDescription = "Girar pieza 90 grados",
                            tint = if (canRotate) BlixoraGoldHighlight else Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Girar",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canRotate) Color.White else Color.White.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hold / Reserva slot on the far left
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .testTag("hold_piece_slot")
                            .size(62.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(boardTheme.cellEmpty.copy(alpha = 0.85f))
                            .border(
                                width = 1.8.dp,
                                color = if (holdPiece != null) BlixoraGoldMain else boardTheme.accent.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onHoldSlotClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (holdPiece != null) {
                            PieceGrid(
                                piece = holdPiece,
                                blockSize = 13.dp,
                                blockStyle = blockStyle
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = "Guardar pieza en reserva",
                                tint = boardTheme.accent.copy(alpha = 0.55f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Text(
                        text = if (holdPiece != null) "Usar" else "Reserva",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (holdPiece != null) BlixoraGoldHighlight else Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Vertical subtle divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(66.dp)
                        .background(boardTheme.accent.copy(alpha = 0.30f))
                )

                trayPieces.forEachIndexed { index, piece ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(92.dp)
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (piece != null) {
                            TraySlotItem(
                                piece = piece,
                                index = index,
                                isSelected = selectedTrayIndex == index,
                                isDragging = activeDragIndex == index,
                                boardTheme = boardTheme,
                                blockStyle = blockStyle,
                                onSelect = { onPieceSelect(index) },
                                onDragStart = { pos -> onDragStart(index, pos) },
                                onDragMove = { pos -> onDragMove(index, pos) },
                                onDragRelease = { finalPos -> onDragRelease(index, finalPos) }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(boardTheme.cellEmpty.copy(alpha = 0.45f))
                                    .border(1.dp, boardTheme.cellBorder.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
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
    blockStyle: BlockStyle,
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
            blockSize = 19.dp,
            blockStyle = blockStyle,
            modifier = Modifier.testTag("piece_tray_item_$index")
        )
    }
}

@Composable
fun PieceGrid(
    piece: BlockPiece,
    blockSize: Dp = 22.dp,
    blockStyle: BlockStyle = BlockStyle.CARTOON_GEM,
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
                            size = blockSize,
                            blockStyle = blockStyle
                        )
                    } else {
                        Spacer(modifier = Modifier.size(blockSize))
                    }
                }
            }
        }
    }
}
