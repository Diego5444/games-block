package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BoardCell
import com.example.model.BoardTheme
import com.example.model.GemType
import com.example.ui.theme.*

@Composable
fun WoodenCellView(
    cell: BoardCell,
    row: Int,
    col: Int,
    isPreview: Boolean = false,
    previewGemType: GemType? = null,
    boardTheme: BoardTheme = BoardTheme.MAGIC_CASTLE,
    showGhostPreview: Boolean = true,
    showGridCoords: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(1.2.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(boardTheme.cellEmpty)
            .border(
                width = if (isPreview && showGhostPreview) 1.5.dp else 1.dp,
                color = if (isPreview && showGhostPreview) boardTheme.accent.copy(alpha = 0.85f) else boardTheme.cellBorder,
                shape = RoundedCornerShape(6.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.35f
                ),
                size = Size(w, h * 0.35f)
            )
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent),
                    startX = 0f,
                    endX = w * 0.35f
                ),
                size = Size(w * 0.35f, h)
            )
            drawLine(
                color = boardTheme.bevelHighlight.copy(alpha = 0.5f),
                start = Offset(0f, h - 1f),
                end = Offset(w, h - 1f),
                strokeWidth = 1.5f
            )
            drawLine(
                color = boardTheme.bevelHighlight.copy(alpha = 0.5f),
                start = Offset(w - 1f, 0f),
                end = Offset(w - 1f, h),
                strokeWidth = 1.5f
            )

            val isHorizontalGrain = (row + col) % 2 == 0
            val fiberOffsets = listOf(0.22f, 0.45f, 0.68f, 0.85f)
            if (isHorizontalGrain) {
                fiberOffsets.forEachIndexed { idx, yFrac ->
                    val y = h * yFrac
                    val path = Path().apply {
                        moveTo(w * 0.08f, y)
                        quadraticTo(
                            w * 0.5f,
                            y + (if (idx % 2 == 0) -h * 0.06f else h * 0.06f),
                            w * 0.92f,
                            y
                        )
                    }
                    drawPath(
                        path = path,
                        color = if (idx % 2 == 0) boardTheme.grainFiber.copy(alpha = 0.38f) else WoodCarveShadow.copy(alpha = 0.4f),
                        style = Stroke(width = 1.4f, cap = StrokeCap.Round)
                    )
                }
            } else {
                fiberOffsets.forEachIndexed { idx, xFrac ->
                    val x = w * xFrac
                    val path = Path().apply {
                        moveTo(x, h * 0.08f)
                        quadraticTo(
                            x + (if (idx % 2 == 0) -w * 0.06f else w * 0.06f),
                            h * 0.5f,
                            x,
                            h * 0.92f
                        )
                    }
                    drawPath(
                        path = path,
                        color = if (idx % 2 == 0) boardTheme.grainFiber.copy(alpha = 0.38f) else WoodCarveShadow.copy(alpha = 0.4f),
                        style = Stroke(width = 1.4f, cap = StrokeCap.Round)
                    )
                }
            }

            if ((row * 7 + col * 13) % 5 == 0) {
                val knotCenterX = w * 0.55f
                val knotCenterY = h * 0.55f
                drawCircle(
                    color = WoodGrainDark.copy(alpha = 0.32f),
                    radius = w * 0.16f,
                    center = Offset(knotCenterX, knotCenterY),
                    style = Stroke(width = 1.2f)
                )
            }
        }

        if (showGridCoords && !cell.occupied && !(isPreview && showGhostPreview)) {
            val colChar = ('A' + col)
            Text(
                text = "$colChar${row + 1}",
                fontSize = 7.sp,
                color = boardTheme.accent.copy(alpha = 0.25f)
            )
        }

        if (cell.occupied && cell.gemType != null) {
            GemBlock(
                gemType = cell.gemType,
                isClearing = cell.isClearing,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
            )
        } else if (isPreview && showGhostPreview && previewGemType != null) {
            GemBlock(
                gemType = previewGemType,
                isGhost = true,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
            )
        }
    }
}
