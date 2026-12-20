package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.BlockPiece
import com.example.model.BoardCell
import com.example.model.BoardTheme
import com.example.ui.theme.*

@Composable
fun WoodenBoardView(
    board: List<List<BoardCell>>,
    draggedPiece: BlockPiece?,
    previewRow: Int?,
    previewCol: Int?,
    boardTheme: BoardTheme = BoardTheme.CLASSIC_OAK,
    showGhostPreview: Boolean = true,
    showGridCoords: Boolean = false,
    modifier: Modifier = Modifier,
    onCellClick: (row: Int, col: Int) -> Unit = { _, _ -> },
    onBoardBoundsChanged: (boardOffset: Offset, boardSize: Size, rows: Int, cols: Int) -> Unit = { _, _, _, _ -> }
) {
    val rows = board.size.coerceAtLeast(1)
    val cols = (board.firstOrNull()?.size ?: 8).coerceAtLeast(1)

    Box(
        modifier = modifier
            .testTag("wooden_game_board")
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .shadow(elevation = 14.dp, shape = RoundedCornerShape(20.dp), spotColor = Color.Black)
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        boardTheme.boardBorder,
                        boardTheme.boardInner,
                        boardTheme.boardBorder
                    )
                )
            )
            .border(
                width = 3.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        boardTheme.accent.copy(alpha = 0.9f),
                        boardTheme.boardBorder,
                        boardTheme.accent.copy(alpha = 0.65f),
                        boardTheme.boardBorder
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawLine(
                color = boardTheme.accent.copy(alpha = 0.35f),
                start = Offset(14f, 14f),
                end = Offset(w - 14f, 14f),
                strokeWidth = 1.2f
            )
            drawLine(
                color = boardTheme.accent.copy(alpha = 0.35f),
                start = Offset(14f, h - 14f),
                end = Offset(w - 14f, h - 14f),
                strokeWidth = 1.2f
            )
        }

        GoldRivet(accent = boardTheme.accent, modifier = Modifier.align(Alignment.TopStart).padding(3.dp))
        GoldRivet(accent = boardTheme.accent, modifier = Modifier.align(Alignment.TopEnd).padding(3.dp))
        GoldRivet(accent = boardTheme.accent, modifier = Modifier.align(Alignment.BottomStart).padding(3.dp))
        GoldRivet(accent = boardTheme.accent, modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp))

        BoxWithConstraints(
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

                            WoodenCellView(
                                cell = cell,
                                row = r,
                                col = c,
                                isPreview = isPreviewCell,
                                previewGemType = draggedPiece?.gemType,
                                boardTheme = boardTheme,
                                showGhostPreview = showGhostPreview,
                                showGridCoords = showGridCoords,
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
private fun GoldRivet(accent: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(accent, accent.copy(alpha = 0.6f), WoodDarkBackground)
                )
            )
            .border(0.8.dp, accent.copy(alpha = 0.8f), CircleShape)
    )
}
