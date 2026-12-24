package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.BlockPiece
import com.example.model.BlockStyle
import com.example.model.BoardCell
import com.example.model.BoardTheme
import com.example.model.PowerUpType
import com.example.ui.theme.*

@Composable
fun WoodenBoardView(
    board: List<List<BoardCell>>,
    draggedPiece: BlockPiece?,
    previewRow: Int?,
    previewCol: Int?,
    boardTheme: BoardTheme = BoardTheme.MAGIC_CASTLE,
    blockStyle: BlockStyle = BlockStyle.CARTOON_GEM,
    activePowerUp: PowerUpType? = null,
    tutorialTargetCoord: Pair<Int, Int>? = null,
    showGhostPreview: Boolean = true,
    showGridCoords: Boolean = false,
    modifier: Modifier = Modifier,
    onCellClick: (row: Int, col: Int) -> Unit = { _, _ -> },
    onBoardBoundsChanged: (boardOffset: Offset, boardSize: Size, rows: Int, cols: Int) -> Unit = { _, _, _, _ -> }
) {
    val rows = board.size.coerceAtLeast(1)
    val cols = (board.firstOrNull()?.size ?: 8).coerceAtLeast(1)

    val armedPulse = if (activePowerUp != null) {
        val inf = rememberInfiniteTransition(label = "armed_board_pulse")
        val p by inf.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
            label = "armed_alpha"
        )
        p
    } else 1f

    val borderColors = when (activePowerUp) {
        PowerUpType.HAMMER -> listOf(Color(0xFFFFE57F), Color(0xFFFF8F00), Color(0xFFFFE57F))
        PowerUpType.BOMB -> listOf(Color(0xFFFF8A80), Color(0xFFD50000), Color(0xFFFFD54F))
        PowerUpType.ROW_RAY -> listOf(Color(0xFF84FFFF), Color(0xFF00B0FF), Color(0xFFE040FB))
        else -> listOf(
            BlixoraGoldHighlight,
            boardTheme.accent,
            BlixoraGoldDeep,
            boardTheme.accent,
            BlixoraGoldHighlight
        )
    }

    Box(
        modifier = modifier
            .testTag("wooden_game_board")
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp)
            .shadow(
                elevation = if (activePowerUp != null) 22.dp else 16.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = if (activePowerUp != null) borderColors.first().copy(alpha = armedPulse) else boardTheme.glowColor
            )
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        boardTheme.frameTop,
                        boardTheme.frameMid,
                        boardTheme.frameBottom
                    )
                )
            )
            .border(
                width = if (activePowerUp != null) 4.5.dp else 4.dp,
                brush = Brush.linearGradient(colors = borderColors),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawLine(
                color = boardTheme.accent.copy(alpha = 0.40f),
                start = Offset(18f, 14f),
                end = Offset(w - 18f, 14f),
                strokeWidth = 1.4f
            )
            drawLine(
                color = boardTheme.accent.copy(alpha = 0.40f),
                start = Offset(18f, h - 14f),
                end = Offset(w - 18f, h - 14f),
                strokeWidth = 1.4f
            )
        }

        CornerGemDiamond(core = boardTheme.cornerGemCore, modifier = Modifier.align(Alignment.TopStart))
        CornerGemDiamond(core = boardTheme.cornerGemCore, modifier = Modifier.align(Alignment.TopEnd))
        CornerGemDiamond(core = boardTheme.cornerGemCore, modifier = Modifier.align(Alignment.BottomStart))
        CornerGemDiamond(core = boardTheme.cornerGemCore, modifier = Modifier.align(Alignment.BottomEnd))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(cols.toFloat() / rows.toFloat())
                .padding(4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(boardTheme.boardInner)
                .border(2.dp, boardTheme.cellBorder, RoundedCornerShape(12.dp))
                .onGloballyPositioned { coordinates ->
                    val pos = coordinates.positionInRoot()
                    val size = coordinates.size
                    onBoardBoundsChanged(
                        pos,
                        Size(size.width.toFloat(), size.height.toFloat()),
                        rows,
                        cols
                    )
                }
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        for (c in 0 until cols) {
                            val cell = board.getOrNull(r)?.getOrNull(c) ?: BoardCell()
                            val isPreviewCell = if (draggedPiece != null && previewRow != null && previewCol != null) {
                                val pRow = r - previewRow
                                val pCol = c - previewCol
                                if (pRow in 0 until draggedPiece.rows && pCol in 0 until draggedPiece.cols) {
                                    draggedPiece.matrix[pRow][pCol]
                                } else false
                            } else false

                            val isTutCell = tutorialTargetCoord != null &&
                                draggedPiece != null &&
                                r >= tutorialTargetCoord.first &&
                                r < tutorialTargetCoord.first + draggedPiece.rows &&
                                c >= tutorialTargetCoord.second &&
                                c < tutorialTargetCoord.second + draggedPiece.cols &&
                                draggedPiece.matrix[r - tutorialTargetCoord.first][c - tutorialTargetCoord.second]

                            WoodenCellView(
                                cell = cell,
                                row = r,
                                col = c,
                                isPreview = isPreviewCell,
                                previewGemType = draggedPiece?.gemType,
                                boardTheme = boardTheme,
                                blockStyle = blockStyle,
                                showGhostPreview = showGhostPreview,
                                showGridCoords = showGridCoords,
                                isTutorialTarget = isTutCell,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { onCellClick(r, c) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CornerGemDiamond(core: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(17.dp)) {
        val w = size.width
        val h = size.height
        val diamond = Path().apply {
            moveTo(w / 2f, 0f)
            lineTo(w, h / 2f)
            lineTo(w / 2f, h)
            lineTo(0f, h / 2f)
            close()
        }
        drawPath(
            path = diamond,
            brush = Brush.radialGradient(
                colors = listOf(Color.White, core, core.copy(alpha = 0.72f), Color(0xFF1A072E)),
                center = Offset(w * 0.42f, h * 0.36f),
                radius = w * 0.62f
            )
        )
        drawPath(
            path = diamond,
            color = BlixoraGoldHighlight,
            style = Stroke(width = 2.4f)
        )
    }
}
