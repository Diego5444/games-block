package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BlockStyle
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
    blockStyle: BlockStyle = BlockStyle.CARTOON_GEM,
    showGhostPreview: Boolean = true,
    showGridCoords: Boolean = false,
    isTutorialTarget: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(1.2.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(boardTheme.cellEmpty)
            .border(
                width = when {
                    isTutorialTarget -> 2.dp
                    isPreview && showGhostPreview -> 1.5.dp
                    else -> 1.dp
                },
                color = when {
                    isTutorialTarget -> BlixoraGoldBright
                    isPreview && showGhostPreview -> boardTheme.accent.copy(alpha = 0.85f)
                    else -> boardTheme.cellBorder
                },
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

        if (isTutorialTarget && !cell.occupied) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BlixoraGoldBright.copy(alpha = 0.24f))
            )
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
            if (cell.gemType == GemType.FROZEN) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BlixoraIceGemIcon(
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                GemBlock(
                    gemType = cell.gemType,
                    isClearing = cell.isClearing,
                    blockStyle = blockStyle,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(1.dp)
                )
            }

            // Double-layer ice armored frost border + "2" shield badge
            if (cell.gemType == GemType.FROZEN && cell.iceLayers >= 2) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        color = Color(0xFFE6FFFF).copy(alpha = 0.85f),
                        style = Stroke(width = 4.2f)
                    )
                    drawLine(Color.White.copy(alpha = 0.8f), Offset(w * 0.14f, h * 0.18f), Offset(w * 0.42f, h * 0.52f), 2.2f)
                    drawLine(Color.White.copy(alpha = 0.8f), Offset(w * 0.42f, h * 0.52f), Offset(w * 0.30f, h * 0.78f), 2.0f)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF064663))
                        .border(1.dp, Color(0xFFB8F7FF), CircleShape)
                        .padding(horizontal = 3.5.dp, vertical = 0.5.dp)
                ) {
                    Text(
                        text = "${cell.iceLayers}",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE6FFFF)
                    )
                }
            }
        } else if (isPreview && showGhostPreview && previewGemType != null) {
            GemBlock(
                gemType = previewGemType,
                isGhost = true,
                blockStyle = blockStyle,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
            )
        }

        // Custom AI-generated golden Blixora coin collectible embedded in the cell
        if (cell.hasCoin) {
            BlixoraCoinIcon(
                size = 18.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.dp)
            )
        }

        // Countdown bomb indicator backed by custom AI-generated arcane bomb icon
        cell.bombCountdown?.let { turns ->
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                PowerUpArtIcon(
                    type = com.example.model.PowerUpType.BOMB,
                    size = 28.dp
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(if (turns <= 2) Color(0xFFD91E2A) else Color(0xFF28083B))
                        .border(
                            width = 1.2.dp,
                            color = if (turns <= 2) Color(0xFFFFE566) else BlixoraGoldHighlight,
                            shape = CircleShape
                        )
                        .padding(horizontal = 4.dp, vertical = 0.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$turns",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}
